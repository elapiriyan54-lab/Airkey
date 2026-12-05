package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

private const val TAG = "PcServerExporter"
private const val HTTP_SHARE_PORT = 8770

/**
 * Exports bundled PC companion scripts (pc_receiver.py & run_pc_server.bat) to
 * Downloads/AirKey via MediaStore, prepares FileProvider share intents, and runs
 * an optional zero-internet 5 GHz Wi-Fi HTTP download server on port 8770.
 */
class PcServerExporter(private val context: Context) {

    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null

    private val _httpServerUrl = MutableStateFlow<String?>(null)
    val httpServerUrl: StateFlow<String?> = _httpServerUrl.asStateFlow()

    suspend fun saveAssetToDownloads(
        assetName: String,
        mimeType: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bytes = context.assets.open(assetName).use { it.readBytes() }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, assetName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(
                        MediaStore.Downloads.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/AirKey"
                    )
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(IllegalStateException("MediaStore insert failed"))

                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: return@withContext Result.failure(IllegalStateException("Could not open output stream"))

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success("Saved to Downloads/AirKey/$assetName")
            } else {
                val outDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "AirKey")
                outDir.mkdirs()
                val outFile = File(outDir, assetName)
                FileOutputStream(outFile).use { it.write(bytes) }
                Result.success("Saved to ${outFile.absolutePath}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed saving $assetName to Downloads", e)
            Result.failure(e)
        }
    }

    suspend fun writeAssetToUserUri(assetName: String, targetUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val bytes = context.assets.open(assetName).use { it.readBytes() }
                context.contentResolver.openOutputStream(targetUri)?.use { out ->
                    out.write(bytes)
                } ?: return@withContext Result.failure(IllegalStateException("Cannot write to selected file"))
                Result.success("Saved $assetName successfully")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun buildSharePcServerIntent(): Intent? {
        return try {
            val dir = File(context.cacheDir, "pc_server").apply { mkdirs() }
            val pyFile = File(dir, "pc_receiver.py")
            val batFile = File(dir, "run_pc_server.bat")

            context.assets.open("pc_receiver.py").use { input ->
                FileOutputStream(pyFile).use { output -> input.copyTo(output) }
            }
            context.assets.open("run_pc_server.bat").use { input ->
                FileOutputStream(batFile).use { output -> input.copyTo(output) }
            }

            val pyUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pyFile
            )
            val batUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                batFile
            )

            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "text/plain"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(pyUri, batUri))
                putExtra(Intent.EXTRA_SUBJECT, "AirKey Windows Server (pc_receiver.py)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed building share intent", e)
            null
        }
    }

    fun toggleWifiHttpServer(scope: CoroutineScope) {
        if (serverSocket != null) {
            stopWifiHttpServer()
            return
        }
        serverJob = scope.launch(Dispatchers.IO) {
            try {
                val ss = ServerSocket(HTTP_SHARE_PORT)
                serverSocket = ss
                val phoneIp = detectPhoneLocalIp() ?: "192.168.43.1"
                _httpServerUrl.value = "http://$phoneIp:$HTTP_SHARE_PORT"

                while (isActive && !ss.isClosed) {
                    val client = ss.accept()
                    launch { handleHttpClient(client) }
                }
            } catch (e: Exception) {
                if (serverSocket != null) {
                    Log.e(TAG, "HTTP transfer server error", e)
                }
            } finally {
                _httpServerUrl.value = null
            }
        }
    }

    fun stopWifiHttpServer() {
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        } finally {
            serverSocket = null
            serverJob?.cancel()
            serverJob = null
            _httpServerUrl.value = null
        }
    }

    private fun handleHttpClient(socket: Socket) {
        try {
            socket.use { client ->
                client.soTimeout = 5_000
                val reader = BufferedReader(InputStreamReader(client.getInputStream()))
                val requestLine = reader.readLine() ?: return
                val path = requestLine.split(" ").getOrNull(1) ?: "/"
                val out = client.getOutputStream()

                when {
                    path.startsWith("/pc_receiver.py") -> {
                        val bytes = context.assets.open("pc_receiver.py").use { it.readBytes() }
                        writeHttpResponse(
                            out = out,
                            contentType = "text/x-python; charset=utf-8",
                            fileName = "pc_receiver.py",
                            body = bytes
                        )
                    }

                    path.startsWith("/run_pc_server.bat") -> {
                        val bytes = context.assets.open("run_pc_server.bat").use { it.readBytes() }
                        writeHttpResponse(
                            out = out,
                            contentType = "application/octet-stream",
                            fileName = "run_pc_server.bat",
                            body = bytes
                        )
                    }

                    else -> {
                        val html = """
                            <!doctype html>
                            <html>
                            <head>
                              <meta charset="utf-8" />
                              <title>AirKey PC Server Download</title>
                              <style>
                                body{font-family:Segoe UI,Arial,sans-serif;background:#0a0c12;color:#f4f4f6;display:flex;justify-content:center;align-items:center;min-height:100vh;margin:0}
                                .card{background:#151924;border:1px solid #f3c86b66;border-radius:18px;padding:28px;max-width:460px;box-shadow:0 16px 48px #0008}
                                h1{color:#f3c86b;margin-top:0;font-size:22px}
                                a.btn{display:block;background:#f3c86b;color:#111;text-decoration:none;font-weight:700;padding:12px 16px;border-radius:10px;margin:10px 0;text-align:center}
                                a.sec{background:#23293a;color:#fff;border:1px solid #ffffff33}
                                p{color:#b7bece;font-size:14px;line-height:1.5}
                              </style>
                            </head>
                            <body>
                              <div class="card">
                                <h1>AirKey Windows Server</h1>
                                <p>Download both files into the same folder on your Windows laptop, then double-click <b>run_pc_server.bat</b> (or run <code>python pc_receiver.py</code>).</p>
                                <a class="btn" href="/pc_receiver.py" download>Download pc_receiver.py</a>
                                <a class="btn sec" href="/run_pc_server.bat" download>Download run_pc_server.bat</a>
                              </div>
                            </body>
                            </html>
                        """.trimIndent().toByteArray(Charsets.UTF_8)
                        writeHttpResponse(
                            out = out,
                            contentType = "text/html; charset=utf-8",
                            fileName = null,
                            body = html
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "HTTP client error", e)
        }
    }

    private fun writeHttpResponse(
        out: java.io.OutputStream,
        contentType: String,
        fileName: String?,
        body: ByteArray
    ) {
        val disp = if (fileName != null) "Content-Disposition: attachment; filename=\"$fileName\"\r\n" else ""
        val header = buildString {
            append("HTTP/1.1 200 OK\r\n")
            append("Content-Type: $contentType\r\n")
            append(disp)
            append("Content-Length: ${body.size}\r\n")
            append("Connection: close\r\n\r\n")
        }.toByteArray(Charsets.US_ASCII)
        out.write(header)
        out.write(body)
        out.flush()
    }

    private fun detectPhoneLocalIp(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            val candidates = mutableListOf<String>()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        if (ip.startsWith("192.168.")) return ip
                        candidates.add(ip)
                    }
                }
            }
            return candidates.firstOrNull()
        } catch (_: Exception) {
            return null
        }
    }
}
