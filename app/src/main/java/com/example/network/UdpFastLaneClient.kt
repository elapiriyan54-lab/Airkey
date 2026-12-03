package com.example.network

import android.util.Log
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.math.roundToInt

private const val TAG = "UdpFastLaneClient"

/**
 * Avionics-Grade UDP Fast-Lane Transport (Port 8767).
 * Sends fixed 5-byte binary cursor/scroll frames:
 *   [opcode: 1 byte, dx_high: 1 byte, dx_low: 1 byte, dy_high: 1 byte, dy_low: 1 byte]
 * Zero JSON allocation, zero TCP head-of-line blocking.
 */
class UdpFastLaneClient {

    companion object {
        const val DEFAULT_UDP_PORT = 8767
        const val OPCODE_MOVE: Byte = 0x01
        const val OPCODE_SCROLL: Byte = 0x02

        fun encodeBinaryPacket(
            opcode: Byte,
            dx: Int,
            dy: Int,
            outBuffer: ByteArray = ByteArray(5)
        ): ByteArray {
            val clampedX = dx.coerceIn(-32767, 32767)
            val clampedY = dy.coerceIn(-32767, 32767)
            outBuffer[0] = opcode
            outBuffer[1] = ((clampedX ushr 8) and 0xFF).toByte()
            outBuffer[2] = (clampedX and 0xFF).toByte()
            outBuffer[3] = ((clampedY ushr 8) and 0xFF).toByte()
            outBuffer[4] = (clampedY and 0xFF).toByte()
            return outBuffer
        }
    }

    private val lock = Any()
    private var socket: DatagramSocket? = null
    private var targetAddress: InetAddress? = null
    private var targetPort: Int = DEFAULT_UDP_PORT

    // Pre-allocated 5-byte packet buffer reused inside the 120Hz real-time thread
    private val sendBuffer = ByteArray(5)
    private val sendPacket = DatagramPacket(sendBuffer, 5)

    @Volatile
    var isTargetReady: Boolean = false
        private set

    fun setTarget(ip: String, port: Int = DEFAULT_UDP_PORT) {
        val cleanIp = ip.trim()
        if (cleanIp.isBlank()) {
            clearTarget()
            return
        }
        try {
            val resolved = InetAddress.getByName(cleanIp)
            synchronized(lock) {
                if (socket == null || socket?.isClosed == true) {
                    socket = DatagramSocket().apply {
                        trafficClass = 0x10 // IPTOS_LOWDELAY
                    }
                }
                targetAddress = resolved
                targetPort = port.coerceIn(1, 65535)
                sendPacket.address = resolved
                sendPacket.port = targetPort
                isTargetReady = true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to bind UDP Fast-Lane target $cleanIp:$port", e)
            isTargetReady = false
        }
    }

    fun clearTarget() {
        synchronized(lock) {
            isTargetReady = false
            targetAddress = null
            try {
                socket?.close()
            } catch (_: Exception) {
            } finally {
                socket = null
            }
        }
    }

    fun sendMove(dx: Int, dy: Int): Boolean {
        if (dx == 0 && dy == 0) return true
        return sendBinaryFrame(OPCODE_MOVE, dx, dy)
    }

    fun sendScroll(scaledDx: Float, scaledDy: Float): Boolean {
        val qx = (scaledDx * 10f).roundToInt()
        val qy = (scaledDy * 10f).roundToInt()
        if (qx == 0 && qy == 0) return true
        return sendBinaryFrame(OPCODE_SCROLL, qx, qy)
    }

    private fun sendBinaryFrame(opcode: Byte, dx: Int, dy: Int): Boolean {
        synchronized(lock) {
            val sock = socket ?: return false
            if (!isTargetReady || targetAddress == null) return false
            return try {
                encodeBinaryPacket(opcode, dx, dy, sendBuffer)
                sendPacket.setData(sendBuffer, 0, 5)
                sock.send(sendPacket)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun shutdown() {
        clearTarget()
    }
}
