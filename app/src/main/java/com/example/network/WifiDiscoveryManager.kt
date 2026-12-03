package com.example.network

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import com.example.model.DiscoveredLaptop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketTimeoutException

private const val TAG = "WifiDiscoveryManager"
private const val UDP_DISCOVERY_PORT = 8766
private const val DISCOVERY_MAGIC = "DISCOVER_QUBIT_DECK"

class WifiDiscoveryManager(private val context: Context) {

    private val _discoveredLaptops = MutableStateFlow<List<DiscoveredLaptop>>(emptyList())
    val discoveredLaptops: StateFlow<List<DiscoveredLaptop>> = _discoveredLaptops.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    suspend fun discoverLaptops(timeoutMs: Long = 1400L): List<DiscoveredLaptop> =
        withContext(Dispatchers.IO) {
            _isScanning.value = true
            val foundMap = LinkedHashMap<String, DiscoveredLaptop>()
            val wifiManager =
                context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val multicastLock = try {
                wifiManager?.createMulticastLock("airkey_discovery")?.apply {
                    setReferenceCounted(false)
                    acquire()
                }
            } catch (_: Exception) {
                null
            }

            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket().apply {
                    broadcast = true
                    soTimeout = 350
                }

                val payload = DISCOVERY_MAGIC.toByteArray(Charsets.UTF_8)
                val targets = collectBroadcastTargets()
                val burstStartMs = System.currentTimeMillis()

                // Send 2 rapid bursts for reliable UDP discovery over 5 GHz Wi-Fi / Hotspot
                repeat(2) {
                    targets.forEach { address ->
                        try {
                            socket.send(
                                DatagramPacket(payload, payload.size, address, UDP_DISCOVERY_PORT)
                            )
                        } catch (_: Exception) {
                        }
                    }
                    delay(70L)
                }

                val deadline = System.currentTimeMillis() + timeoutMs
                val buffer = ByteArray(1024)
                while (System.currentTimeMillis() < deadline) {
                    val packet = DatagramPacket(buffer, buffer.size)
                    try {
                        socket.receive(packet)
                        val rtt = (System.currentTimeMillis() - burstStartMs).coerceAtLeast(1L)
                        val text = String(packet.data, 0, packet.length, Charsets.UTF_8).trim()
                        parseDiscoveryReply(text, packet.address?.hostAddress, rtt)?.let { laptop ->
                            foundMap["${laptop.hostname}@${laptop.ip}"] = laptop
                        }
                    } catch (_: SocketTimeoutException) {
                        // Keep listening until deadline
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "UDP discovery error", e)
            } finally {
                try {
                    socket?.close()
                } catch (_: Exception) {
                }
                try {
                    if (multicastLock?.isHeld == true) {
                        multicastLock.release()
                    }
                } catch (_: Exception) {
                }
                _isScanning.value = false
            }

            val results = foundMap.values.toList()
            if (results.isNotEmpty()) {
                _discoveredLaptops.value = results
            }
            results
        }

    private fun parseDiscoveryReply(
        jsonStr: String,
        senderIp: String?,
        discoveryLatencyMs: Long
    ): DiscoveredLaptop? {
        return try {
            val obj = JSONObject(jsonStr)
            if (obj.optString("service") != "AIRKEY_RECEIVER") return null
            val hostname = obj.optString("hostname").ifBlank { "Windows-PC" }
            val ip = obj.optString("ip").ifBlank { senderIp.orEmpty() }
            val port = obj.optInt("port", 8765).coerceIn(1, 65535)
            val udpPort = obj.optInt("udp_port", UdpFastLaneClient.DEFAULT_UDP_PORT).coerceIn(1, 65535)
            if (ip.isBlank()) return null
            DiscoveredLaptop(
                hostname = hostname,
                ip = ip,
                port = port,
                udpPort = udpPort,
                discoveryLatencyMs = discoveryLatencyMs
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun collectBroadcastTargets(): List<InetAddress> {
        val targets = LinkedHashSet<InetAddress>()
        try {
            targets.add(InetAddress.getByName("255.255.255.255"))
        } catch (_: Exception) {
        }

        // Common Android / Windows hotspot subnet broadcasts
        listOf("192.168.43.255", "192.168.137.255", "192.168.1.255", "192.168.0.255", "172.20.10.15").forEach {
            try {
                targets.add(InetAddress.getByName(it))
            } catch (_: Exception) {
            }
        }

        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                iface.interfaceAddresses.forEach { addr ->
                    val bcast = addr.broadcast
                    if (bcast != null) {
                        targets.add(bcast)
                    } else if (addr.address is Inet4Address && addr.networkPrefixLength in 1..30) {
                        computeSubnetBroadcast(addr.address as Inet4Address, addr.networkPrefixLength)
                            ?.let { targets.add(it) }
                    }
                }
            }
        } catch (_: Exception) {
        }

        return targets.toList()
    }

    private fun computeSubnetBroadcast(addr: Inet4Address, prefixLen: Short): InetAddress? {
        return try {
            val bytes = addr.address
            val ipInt = ((bytes[0].toInt() and 0xFF) shl 24) or
                ((bytes[1].toInt() and 0xFF) shl 16) or
                ((bytes[2].toInt() and 0xFF) shl 8) or
                (bytes[3].toInt() and 0xFF)
            val mask = if (prefixLen.toInt() == 0) 0 else -1 shl (32 - prefixLen.toInt())
            val bcastInt = ipInt or mask.inv()
            val out = byteArrayOf(
                ((bcastInt ushr 24) and 0xFF).toByte(),
                ((bcastInt ushr 16) and 0xFF).toByte(),
                ((bcastInt ushr 8) and 0xFF).toByte(),
                (bcastInt and 0xFF).toByte()
            )
            InetAddress.getByAddress(out)
        } catch (_: Exception) {
            null
        }
    }
}
