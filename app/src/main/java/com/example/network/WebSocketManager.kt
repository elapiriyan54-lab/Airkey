package com.example.network

import android.util.Log
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.InetAddress
import java.net.Socket
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory
import kotlin.math.abs
import kotlin.math.roundToLong

private const val TAG = "AirKeyWebSocket"
private const val MAX_RECONNECT_ATTEMPTS = 3
private const val WATCHDOG_TIMEOUT_NS = 8_500_000_000L

class WebSocketManager(
    private val onAutoReconnectExhausted: (() -> Unit)? = null
) {

    private class LowLatencySocketFactory : SocketFactory() {
        private val delegate = getDefault()

        private fun configure(socket: Socket): Socket {
            try {
                socket.tcpNoDelay = true
                socket.trafficClass = 0x10 // IPTOS_LOWDELAY
            } catch (_: Exception) {
            }
            return socket
        }

        override fun createSocket(): Socket = configure(delegate.createSocket())
        override fun createSocket(host: String?, port: Int): Socket =
            configure(delegate.createSocket(host, port))

        override fun createSocket(
            host: String?,
            port: Int,
            localHost: InetAddress?,
            localPort: Int
        ): Socket = configure(delegate.createSocket(host, port, localHost, localPort))

        override fun createSocket(host: InetAddress?, port: Int): Socket =
            configure(delegate.createSocket(host, port))

        override fun createSocket(
            address: InetAddress?,
            port: Int,
            localAddress: InetAddress?,
            localPort: Int
        ): Socket = configure(delegate.createSocket(address, port, localAddress, localPort))
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .socketFactory(LowLatencySocketFactory())
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .writeTimeout(2, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var webSocket: WebSocket? = null

    @Volatile
    private var userInitiatedDisconnect = false

    private var lastIp: String = ""
    private var lastPort: Int = 8765
    private var lastHostname: String? = null
    private var reconnectAttemptCount = 0
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null

    private var smoothedRttMs: Double? = null
    private var lastSampleRttMs: Long? = null

    @Volatile
    private var lastPongElapsedNs: Long = System.nanoTime()

    @Volatile
    private var pendingEjectAck: CompletableDeferred<Boolean>? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _diagnostics = MutableStateFlow(ConnectionDiagnostics())
    val diagnostics: StateFlow<ConnectionDiagnostics> = _diagnostics.asStateFlow()

    fun isConnected(): Boolean = webSocket != null && _connectionState.value is ConnectionState.Connected

    fun connect(ip: String, port: Int, hostname: String? = null) {
        val cleanIp = ip.trim()
        if (cleanIp.isBlank()) {
            _connectionState.value = ConnectionState.Error("Enter a valid laptop IP or run Auto-Discovery.")
            _diagnostics.value = _diagnostics.value.copy(
                pingStatusText = "No IP configured",
                warningHint = "Run UDP Auto-Discovery on your 5 GHz Wi-Fi / Hotspot."
            )
            return
        }

        lastIp = cleanIp
        lastPort = port.coerceIn(1, 65535)
        lastHostname = hostname?.trim()?.takeIf { it.isNotBlank() }
        userInitiatedDisconnect = false
        reconnectAttemptCount = 0
        reconnectJob?.cancel()

        openSocketInternal(isReconnect = false)
    }

    private fun openSocketInternal(isReconnect: Boolean) {
        val current = webSocket
        webSocket = null
        current?.close(1000, "Switching connection")
        heartbeatJob?.cancel()

        val cleanIp = lastIp
        val port = lastPort
        val label = if (!lastHostname.isNullOrBlank()) "$lastHostname ($cleanIp)" else "$cleanIp:$port"
        val url = "ws://$cleanIp:$port"

        _connectionState.value = if (isReconnect) {
            ConnectionState.Reconnecting(attempt = reconnectAttemptCount, targetLabel = label)
        } else {
            ConnectionState.Connecting
        }
        _diagnostics.value = _diagnostics.value.copy(
            activeEndpoint = label,
            reconnectAttempts = reconnectAttemptCount,
            pingStatusText = if (isReconnect) "Reconnecting (#$reconnectAttemptCount)…" else "Handshaking…"
        )

        val request = try {
            Request.Builder().url(url).build()
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error("Invalid URL: $url")
            _diagnostics.value = _diagnostics.value.copy(
                pingStatusText = "Invalid endpoint",
                warningHint = "Check the laptop IP and port (default 8765)."
            )
            return
        }

        val socketRef = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (this@WebSocketManager.webSocket !== webSocket) return
                Log.d(TAG, "Connected to $url")
                reconnectAttemptCount = 0
                smoothedRttMs = null
                lastSampleRttMs = null
                lastPongElapsedNs = System.nanoTime()
                _connectionState.value = ConnectionState.Connected(targetLabel = label)
                _diagnostics.value = _diagnostics.value.copy(
                    activeEndpoint = label,
                    reconnectAttempts = 0,
                    pingStatusText = "Measuring RTT…",
                    healthLabel = "Checking Link",
                    warningHint = null
                )
                startHeartbeatLoop(webSocket, label)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (this@WebSocketManager.webSocket !== webSocket) return
                handleIncomingMessage(text)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code $reason")
                if (this@WebSocketManager.webSocket === webSocket) {
                    this@WebSocketManager.webSocket = null
                    heartbeatJob?.cancel()
                    if (!userInitiatedDisconnect && code != 1000) {
                        scheduleAutoReconnect(label, "Socket closed ($code)")
                    } else {
                        _connectionState.value = ConnectionState.Disconnected
                        _diagnostics.value = _diagnostics.value.copy(
                            latencyMs = null,
                            avgLatencyMs = null,
                            jitterMs = null,
                            pingStatusText = "Disconnected"
                        )
                    }
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure", t)
                if (this@WebSocketManager.webSocket === webSocket) {
                    this@WebSocketManager.webSocket = null
                    heartbeatJob?.cancel()
                    if (userInitiatedDisconnect) {
                        _connectionState.value = ConnectionState.Disconnected
                        return
                    }
                    val reason = t.localizedMessage ?: "Connection failed"
                    scheduleAutoReconnect(label, reason)
                }
            }
        })
        webSocket = socketRef
    }

    private fun scheduleAutoReconnect(label: String, failureReason: String) {
        if (reconnectAttemptCount < MAX_RECONNECT_ATTEMPTS && lastIp.isNotBlank()) {
            reconnectAttemptCount += 1
            val attempt = reconnectAttemptCount
            val backoffMs = when (attempt) {
                1 -> 900L
                2 -> 1800L
                else -> 3000L
            }
            _connectionState.value = ConnectionState.Reconnecting(attempt = attempt, targetLabel = label)
            _diagnostics.value = _diagnostics.value.copy(
                latencyMs = null,
                reconnectAttempts = attempt,
                pingStatusText = "Retry $attempt/$MAX_RECONNECT_ATTEMPTS in ${backoffMs / 1000.0}s",
                healthLabel = "Reconnecting",
                warningHint = "Checking 5 GHz link ($failureReason)"
            )
            reconnectJob?.cancel()
            reconnectJob = scope.launch {
                delay(backoffMs)
                if (!userInitiatedDisconnect) {
                    openSocketInternal(isReconnect = true)
                }
            }
        } else {
            _connectionState.value = ConnectionState.Error(failureReason)
            _diagnostics.value = _diagnostics.value.copy(
                latencyMs = null,
                pingStatusText = "Watchdog recovering…",
                healthLabel = "Recovering Host",
                warningHint = "Check Windows Firewall ports 8765 (WS) / 8766-8767 (UDP) or wait for Auto-Discover."
            )
            onAutoReconnectExhausted?.invoke()
        }
    }

    private fun startHeartbeatLoop(socket: WebSocket, label: String) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            sendPingPacket(socket)
            while (isActive && this@WebSocketManager.webSocket === socket) {
                delay(2500L)
                if (this@WebSocketManager.webSocket !== socket) break

                val sinceLastPongNs = System.nanoTime() - lastPongElapsedNs
                if (sinceLastPongNs > WATCHDOG_TIMEOUT_NS && !userInitiatedDisconnect) {
                    Log.w(TAG, "Watchdog pong timeout after ${sinceLastPongNs / 1_000_000L}ms on $label")
                    if (this@WebSocketManager.webSocket === socket) {
                        this@WebSocketManager.webSocket = null
                        try {
                            socket.cancel()
                        } catch (_: Exception) {
                        }
                        scheduleAutoReconnect(label, "Watchdog heartbeat timeout")
                    }
                    break
                }

                sendPingPacket(socket)
            }
        }
    }

    fun notifyDiscoveringHost(hint: String = "Discovering Host…") {
        val current = _connectionState.value
        if (current is ConnectionState.Connected || current is ConnectionState.Connecting) return
        _connectionState.value = ConnectionState.Discovering(hint)
        _diagnostics.value = _diagnostics.value.copy(
            healthLabel = "Discovering Host",
            pingStatusText = hint
        )
    }

    fun markDiscoveryStandby(reason: String) {
        val current = _connectionState.value
        if (current is ConnectionState.Connected || current is ConnectionState.Connecting) return
        _connectionState.value = ConnectionState.Error(reason)
        _diagnostics.value = _diagnostics.value.copy(
            latencyMs = null,
            healthLabel = "Standby • Retrying",
            pingStatusText = "Host standby",
            warningHint = reason
        )
    }

    fun sendPingNow() {
        val active = webSocket ?: return
        sendPingPacket(active)
    }

    private fun sendPingPacket(socket: WebSocket) {
        val nowNs = System.nanoTime()
        socket.send("{\"type\":\"ping\",\"ts\":$nowNs}")
    }

    private fun handleIncomingMessage(raw: String) {
        if (raw.contains("\"eject_ack\"")) {
            pendingEjectAck?.complete(true)
            return
        }
        if (!raw.contains("\"pong\"")) return
        try {
            val obj = JSONObject(raw)
            if (obj.optString("type") == "pong") {
                lastPongElapsedNs = System.nanoTime()
                val sentNs = obj.optLong("ts", -1L)
                if (sentNs > 0L) {
                    val rttMs = ((System.nanoTime() - sentNs) / 1_000_000L).coerceIn(1L, 9999L)
                    val prevAvg = smoothedRttMs
                    val newAvg = if (prevAvg == null) rttMs.toDouble() else (prevAvg * 0.72 + rttMs * 0.28)
                    smoothedRttMs = newAvg
                    val prevSample = lastSampleRttMs
                    val jitter = if (prevSample == null) 0L else abs(rttMs - prevSample)
                    lastSampleRttMs = rttMs

                    val warning = when {
                        rttMs > 45L -> "High RTT (${rttMs} ms). Switch hotspot to 5 GHz band or plug laptop AC power."
                        jitter > 25L -> "Wi-Fi jitter (${jitter} ms). Move closer or disable Windows Wi-Fi power saving."
                        else -> null
                    }
                    _diagnostics.value = _diagnostics.value.copy(
                        latencyMs = rttMs,
                        avgLatencyMs = newAvg.roundToLong(),
                        jitterMs = jitter,
                        pingStatusText = "Live (${rttMs} ms)",
                        healthLabel = if (rttMs <= 45L) "Healthy" else "High Latency",
                        warningHint = warning
                    )
                }
            }
        } catch (_: Exception) {
        }
    }

    fun disconnect() {
        userInitiatedDisconnect = true
        reconnectJob?.cancel()
        heartbeatJob?.cancel()
        val current = webSocket
        webSocket = null
        current?.close(1000, "Client disconnect")
        smoothedRttMs = null
        lastSampleRttMs = null
        _connectionState.value = ConnectionState.Disconnected
        _diagnostics.value = _diagnostics.value.copy(
            latencyMs = null,
            avgLatencyMs = null,
            jitterMs = null,
            reconnectAttempts = 0,
            pingStatusText = "Disconnected",
            healthLabel = "Disconnected",
            warningHint = null
        )
    }

    /**
     * Zero-JSONObject-allocation 120Hz cursor delta serializer with forced Locale.US dots.
     */
    fun sendMove(dx: Float, dy: Float) {
        if (dx == 0f && dy == 0f) return
        val payload = String.format(Locale.US, "{\"type\":\"move\",\"dx\":%.2f,\"dy\":%.2f}", dx, dy)
        sendRaw(payload)
    }

    fun sendLeftDown() {
        sendRaw("""{"type":"left_down"}""")
    }

    fun sendLeftUp() {
        sendRaw("""{"type":"left_up"}""")
    }

    fun sendLeftClick() {
        sendRaw("""{"type":"left_click"}""")
    }

    fun sendMiddleClick() {
        sendRaw("""{"type":"middle_click"}""")
    }

    fun sendRightClick() {
        sendRaw("""{"type":"right_click"}""")
    }

    fun sendScroll(dx: Float, dy: Float) {
        if (dx == 0f && dy == 0f) return
        val payload = String.format(Locale.US, "{\"type\":\"scroll\",\"dx\":%.2f,\"dy\":%.2f}", dx, dy)
        sendRaw(payload)
    }

    fun sendShortcut(keys: List<String>) {
        val json = JSONObject().apply {
            put("type", "shortcut")
            put("keys", JSONArray(keys))
        }
        sendRaw(json.toString())
    }

    fun sendKeyPress(key: String, modifiers: List<String> = emptyList()) {
        val json = JSONObject().apply {
            put("type", "key_press")
            put("key", key)
            if (modifiers.isNotEmpty()) {
                put("modifiers", JSONArray(modifiers))
            }
        }
        sendRaw(json.toString())
    }

    fun sendTypeText(text: String): Boolean {
        if (text.isEmpty()) return false
        val json = JSONObject().apply {
            put("type", "type_text")
            put("text", text)
        }
        return sendRaw(json.toString())
    }

    fun sendClipboardSync(text: String): Boolean {
        if (text.isEmpty()) return false
        val json = JSONObject().apply {
            put("type", "clipboard_sync")
            put("text", text)
        }
        return sendRaw(json.toString())
    }

    fun sendReleaseAll(): Boolean {
        return sendRaw("""{"type":"release_all"}""")
    }

    suspend fun sendEjectAndAwaitAck(timeoutMs: Long = 350L): Boolean {
        userInitiatedDisconnect = true
        val active = webSocket
        if (active == null) {
            disconnect()
            return false
        }
        val ack = CompletableDeferred<Boolean>()
        pendingEjectAck = ack
        sendReleaseAll()
        val sent = active.send("""{"type":"eject"}""")
        val acked = if (sent) {
            withTimeoutOrNull(timeoutMs) { ack.await() } == true
        } else {
            false
        }
        pendingEjectAck = null
        disconnect()
        return acked
    }

    fun sendMediaControl(action: String) {
        if (action.isBlank()) return
        val json = JSONObject().apply {
            put("type", "media_control")
            put("action", action)
        }
        sendRaw(json.toString())
    }

    fun sendPresentationControl(action: String) {
        if (action.isBlank()) return
        val json = JSONObject().apply {
            put("type", "presentation_control")
            put("action", action)
        }
        sendRaw(json.toString())
    }

    private fun sendRaw(payload: String): Boolean {
        return webSocket?.send(payload) == true
    }

    fun shutdown() {
        disconnect()
        scope.cancel()
        client.dispatcher.executorService.shutdown()
    }
}
