package com.example.network

import android.os.Process
import com.example.model.ConnectionMode
import com.example.model.InputCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.LockSupport
import kotlin.math.truncate

data class DispatchMetrics(
    val totalDispatched: Long = 0L,
    val coalescedMoves: Long = 0L,
    val coalescedScrolls: Long = 0L
)

/**
 * Avionics-Grade Dual-Lane Real-Time Input Dispatch Engine.
 *
 * - High-Frequency Pointer Lane (8ms / 120Hz deterministic cycle on an URGENT_DISPLAY RT thread):
 *   Accumulates raw floating-point move & scroll deltas, preserves fractional sub-pixel
 *   remainders (< 1px) across frames so zero drift occurs, and flushes 5-byte binary frames
 *   over the dedicated UDP Fast-Lane (:8767) with WebSocket/Bluetooth fallback.
 *
 * - Discrete Command Lane (immediate IO coroutine):
 *   Streams clicks, shortcuts, key presses, and Tamil/English Unicode typing over reliable
 *   TCP_NODELAY WebSocket (:8765) or Bluetooth HID with zero frame-boundary wait.
 */
class InputDispatchEngine(
    private val webSocketManager: WebSocketManager,
    private val bluetoothHidManager: BluetoothHidManager,
    private val udpFastLaneClient: UdpFastLaneClient
) {
    companion object {
        const val TICK_INTERVAL_NS: Long = 8_000_000L // 8ms -> 120Hz deterministic cadence
    }

    private val discreteScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val discreteChannel = Channel<InputCommand>(capacity = Channel.UNLIMITED)

    private val accumLock = Any()
    private val flushLock = Any()
    private var pendingMoveX = 0f
    private var pendingMoveY = 0f
    private var hasPendingMove = false

    private var pendingScrollX = 0f
    private var pendingScrollY = 0f
    private var hasPendingScroll = false

    // Fractional sub-pixel carry-over preserved strictly inside the RT loop
    private var subMoveX = 0f
    private var subMoveY = 0f
    private var subScrollX = 0f
    private var subScrollY = 0f

    private val sentCount = AtomicLong(0L)
    private val coalescedMoveCount = AtomicLong(0L)
    private val coalescedScrollCount = AtomicLong(0L)
    private val running = AtomicBoolean(true)

    @Volatile
    private var paused = false

    private val _metrics = MutableStateFlow(DispatchMetrics())
    val metrics: StateFlow<DispatchMetrics> = _metrics.asStateFlow()

    @Volatile
    var activeMode: ConnectionMode = ConnectionMode.WIFI_5GHZ

    private val rtThread: Thread = Thread(::runRealTimeLoop, "AirKey-RT-120Hz").apply {
        isDaemon = true
        start()
    }

    init {
        discreteScope.launch {
            drainDiscreteCommands()
        }
    }

    fun enqueue(command: InputCommand) {
        if (!running.get()) return
        if (paused) paused = false
        when (command) {
            is InputCommand.Move -> {
                if (command.dx == 0f && command.dy == 0f) return
                synchronized(accumLock) {
                    if (hasPendingMove) {
                        coalescedMoveCount.incrementAndGet()
                    }
                    pendingMoveX += command.dx
                    pendingMoveY += command.dy
                    hasPendingMove = true
                }
            }

            is InputCommand.Scroll -> {
                if (command.dx == 0f && command.dy == 0f) return
                synchronized(accumLock) {
                    if (hasPendingScroll) {
                        coalescedScrollCount.incrementAndGet()
                    }
                    pendingScrollX += command.dx
                    pendingScrollY += command.dy
                    hasPendingScroll = true
                }
            }

            else -> {
                discreteChannel.trySend(command)
            }
        }
    }

    private fun runRealTimeLoop() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)
        } catch (_: Throwable) {
            // Safe fallback under Robolectric / JVM test environments
        }

        var nextDeadlineNs = System.nanoTime() + TICK_INTERVAL_NS
        while (running.get()) {
            if (!paused) {
                flushRealTimeTick()
            }

            val remainingNs = nextDeadlineNs - System.nanoTime()
            if (remainingNs > 0L) {
                LockSupport.parkNanos(remainingNs)
                nextDeadlineNs += TICK_INTERVAL_NS
            } else {
                // Prevent catch-up burst after OS scheduling pause
                nextDeadlineNs = System.nanoTime() + TICK_INTERVAL_NS
            }
        }
    }

    internal fun flushRealTimeTick() = synchronized(flushLock) {
        var batchMoveX = 0f
        var batchMoveY = 0f
        var hadMove = false
        var batchScrollX = 0f
        var batchScrollY = 0f
        var hadScroll = false

        synchronized(accumLock) {
            if (hasPendingMove) {
                batchMoveX = pendingMoveX
                batchMoveY = pendingMoveY
                pendingMoveX = 0f
                pendingMoveY = 0f
                hasPendingMove = false
                hadMove = true
            }
            if (hasPendingScroll) {
                batchScrollX = pendingScrollX
                batchScrollY = pendingScrollY
                pendingScrollX = 0f
                pendingScrollY = 0f
                hasPendingScroll = false
                hadScroll = true
            }
        }

        var dispatchedAny = false

        if (hadMove) {
            subMoveX += batchMoveX
            subMoveY += batchMoveY
            val emitX = truncate(subMoveX).toInt()
            val emitY = truncate(subMoveY).toInt()
            subMoveX -= emitX
            subMoveY -= emitY

            if (emitX != 0 || emitY != 0) {
                sentCount.incrementAndGet()
                dispatchedAny = true
                when (activeMode) {
                    ConnectionMode.WIFI_5GHZ -> {
                        val sentViaUdp = udpFastLaneClient.isTargetReady &&
                            udpFastLaneClient.sendMove(emitX, emitY)
                        if (!sentViaUdp) {
                            webSocketManager.sendMove(emitX.toFloat(), emitY.toFloat())
                        }
                    }

                    ConnectionMode.BLUETOOTH_HID -> {
                        bluetoothHidManager.sendMove(emitX.toFloat(), emitY.toFloat())
                    }
                }
            }
        }

        if (hadScroll) {
            subScrollX += batchScrollX
            subScrollY += batchScrollY
            // Preserve 0.1px scroll precision in 5-byte UDP frames without drift
            val qx = truncate(subScrollX * 10f).toInt()
            val qy = truncate(subScrollY * 10f).toInt()
            val emitScrollX = qx / 10f
            val emitScrollY = qy / 10f
            subScrollX -= emitScrollX
            subScrollY -= emitScrollY

            if (qx != 0 || qy != 0) {
                sentCount.incrementAndGet()
                dispatchedAny = true
                when (activeMode) {
                    ConnectionMode.WIFI_5GHZ -> {
                        val sentViaUdp = udpFastLaneClient.isTargetReady &&
                            udpFastLaneClient.sendScroll(emitScrollX, emitScrollY)
                        if (!sentViaUdp) {
                            webSocketManager.sendScroll(emitScrollX, emitScrollY)
                        }
                    }

                    ConnectionMode.BLUETOOTH_HID -> {
                        bluetoothHidManager.sendScroll(emitScrollX, emitScrollY)
                    }
                }
            }
        }

        if (dispatchedAny || hadMove || hadScroll) {
            publishMetrics()
        }
    }

    private suspend fun drainDiscreteCommands() {
        for (cmd in discreteChannel) {
            sentCount.incrementAndGet()
            when (activeMode) {
                ConnectionMode.WIFI_5GHZ -> when (cmd) {
                    is InputCommand.LeftDown -> webSocketManager.sendLeftDown()
                    is InputCommand.LeftUp -> webSocketManager.sendLeftUp()
                    is InputCommand.LeftClick -> webSocketManager.sendLeftClick()
                    is InputCommand.MiddleClick -> webSocketManager.sendMiddleClick()
                    is InputCommand.RightClick -> webSocketManager.sendRightClick()
                    is InputCommand.Shortcut -> webSocketManager.sendShortcut(cmd.keys)
                    is InputCommand.KeyPress -> webSocketManager.sendKeyPress(cmd.key, cmd.modifiers)
                    is InputCommand.TypeText -> webSocketManager.sendTypeText(cmd.text)
                    is InputCommand.MediaControl -> webSocketManager.sendMediaControl(cmd.action)
                    is InputCommand.PresentationControl -> webSocketManager.sendPresentationControl(cmd.action)
                    is InputCommand.Move -> Unit
                    is InputCommand.Scroll -> Unit
                }

                ConnectionMode.BLUETOOTH_HID -> when (cmd) {
                    is InputCommand.LeftDown -> bluetoothHidManager.sendLeftDown()
                    is InputCommand.LeftUp -> bluetoothHidManager.sendLeftUp()
                    is InputCommand.LeftClick -> bluetoothHidManager.sendLeftClick()
                    is InputCommand.MiddleClick -> bluetoothHidManager.sendMiddleClick()
                    is InputCommand.RightClick -> bluetoothHidManager.sendRightClick()
                    is InputCommand.Shortcut -> bluetoothHidManager.sendShortcut(cmd.keys)
                    is InputCommand.KeyPress -> bluetoothHidManager.sendKeyPress(cmd.key, cmd.modifiers)
                    is InputCommand.TypeText -> bluetoothHidManager.sendTypeText(cmd.text)
                    is InputCommand.MediaControl -> bluetoothHidManager.sendMediaControl(cmd.action)
                    is InputCommand.PresentationControl -> bluetoothHidManager.sendPresentationControl(cmd.action)
                    is InputCommand.Move -> Unit
                    is InputCommand.Scroll -> Unit
                }
            }
            publishMetrics()
        }
    }

    private fun publishMetrics() {
        _metrics.value = DispatchMetrics(
            totalDispatched = sentCount.get(),
            coalescedMoves = coalescedMoveCount.get(),
            coalescedScrolls = coalescedScrollCount.get()
        )
    }

    fun clearPendingState(pauseLoop: Boolean = false) {
        if (pauseLoop) {
            paused = true
        }
        synchronized(flushLock) {
            synchronized(accumLock) {
                pendingMoveX = 0f
                pendingMoveY = 0f
                hasPendingMove = false
                pendingScrollX = 0f
                pendingScrollY = 0f
                hasPendingScroll = false
            }
            subMoveX = 0f
            subMoveY = 0f
            subScrollX = 0f
            subScrollY = 0f
        }
    }

    fun resumeLoop() {
        paused = false
        LockSupport.unpark(rtThread)
    }

    internal fun subPixelSnapshot(): FloatArray = synchronized(flushLock) {
        synchronized(accumLock) {
            floatArrayOf(pendingMoveX, pendingMoveY, subMoveX, subMoveY, pendingScrollX, pendingScrollY, subScrollX, subScrollY)
        }
    }

    fun shutdown() {
        clearPendingState(pauseLoop = true)
        running.set(false)
        LockSupport.unpark(rtThread)
        rtThread.interrupt()
        try {
            rtThread.join(120L)
        } catch (_: InterruptedException) {
        }
        discreteChannel.close()
        discreteScope.cancel()
    }
}
