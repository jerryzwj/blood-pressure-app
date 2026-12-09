package com.bloodpressure.app.data

import android.util.Base64
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.model.Medicine
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class WdConfig(val url: String, val username: String, val password: String)

object WebdavClient {

    private const val BACKUP_DIR = "blood-pressure"
    private const val BACKUP_FILE = "backup.json"

    /** 归一化地址：补全 https://，保证结尾斜杠 */
    fun normalizeUrl(raw: String): String {
        var u = raw.trim()
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://$u"
        return if (u.endsWith("/")) u else "$u/"
    }

    /** 对路径分段做 URL 编码（保留 / 与 query），避免中文目录导致 400 */
    private fun encodePath(raw: String): String {
        val qIndex = raw.indexOf('?')
        val pathPart = if (qIndex >= 0) raw.substring(0, qIndex) else raw
        val query = if (qIndex >= 0) raw.substring(qIndex) else ""
        val encoded = pathPart.split("/").joinToString("/") { seg ->
            if (seg.isEmpty()) seg else URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
        }
        return encoded + query
    }

    private val trustAll = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    }

    /** 手写 HTTP 请求，返回 (状态码, 响应体)；异常时状态码 -1 */
    fun request(
        method: String,
        urlStr: String,
        username: String,
        password: String,
        body: String = "",
        contentType: String = ""
    ): Pair<Int, String> {
        var socket: Socket? = null
        return try {
            val url = URL(urlStr)
            val host = url.host
            val port = if (url.port == -1) if (url.protocol == "https") 443 else 80 else url.port
            var path = if (url.path.isEmpty()) "/" else url.path
            if (url.query != null) path += "?" + url.query
            path = encodePath(path)

            val auth = Base64.encodeToString("$username:$password".toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

            val req = StringBuilder()
            req.append("$method $path HTTP/1.1\r\n")
            req.append("Host: $host\r\n")
            req.append("Authorization: Basic $auth\r\n")
            if (contentType.isNotEmpty()) req.append("Content-Type: $contentType\r\n")
            if (body.isNotEmpty()) {
                req.append("Content-Length: ${body.toByteArray(Charsets.UTF_8).size}\r\n")
            }
            req.append("Connection: close\r\n\r\n")

            socket = if (url.protocol == "https") {
                val sc = SSLContext.getInstance("TLS")
                sc.init(null, arrayOf<TrustManager>(trustAll), java.security.SecureRandom())
                val factory: SSLSocketFactory = sc.socketFactory
                factory.createSocket().apply { connect(InetSocketAddress(host, port), 10000) }
            } else {
                Socket().apply { connect(InetSocketAddress(host, port), 10000) }
            }
            val sk = socket!!
            sk.soTimeout = 10000

            val os: OutputStream = sk.getOutputStream()
            os.write(req.toString().toByteArray(Charsets.UTF_8))
            if (body.isNotEmpty()) os.write(body.toByteArray(Charsets.UTF_8))
            os.flush()

            val reader = BufferedReader(InputStreamReader(sk.getInputStream()))
            val respBody = StringBuilder()
            var statusCode = -1
            var headersDone = false
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                if (!headersDone) {
                    if (line!!.startsWith("HTTP/")) {
                        val parts = line!!.split(" ")
                        if (parts.size >= 2) runCatching { statusCode = parts[1].toInt() }
                    }
                    if (line!!.isEmpty()) headersDone = true
                } else {
                    respBody.append(line)
                }
            }
            reader.close()
            statusCode to respBody.toString()
        } catch (e: Exception) {
            -1 to (e.javaClass.simpleName + ": " + e.message)
        } finally {
            runCatching { socket?.close() }
        }
    }

    fun test(config: WdConfig) {
        val (code, body) = request("PROPFIND", normalizeUrl(config.url), config.username, config.password)
        when {
            code == 401 || code == 403 -> throw Exception("用户名或密码错误: $code")
            code !in 200..299 -> throw Exception("连接失败: $code")
            else -> return
        }
    }

    fun backup(config: WdConfig, records: List<BpRecord>, medicines: List<Medicine>): String {
        val base = normalizeUrl(config.url)
        val dirUrl = base + "$BACKUP_DIR/"
        val fileUrl = dirUrl + BACKUP_FILE

        // 确保目录存在（MKCOL 失败忽略，可能已存在）
        request("MKCOL", dirUrl, config.username, config.password)

        val data = JSONObject().apply {
            put("version", 1)
            put("exportedAt", Store.nowIso())
            put("records", JSONArray(records.map { r ->
                JSONObject().apply {
                    put("_id", r._id); put("createdAt", r.createdAt)
                    put("systolic", r.systolic); put("diastolic", r.diastolic); put("heartRate", r.heartRate)
                    put("measuredAt", r.measuredAt); put("period", r.period)
                    put("takenMed", r.takenMed); put("medicineName", r.medicineName)
                    put("medicineDose", r.medicineDose); put("note", r.note)
                }
            }))
            put("medicines", JSONArray(medicines.map { m ->
                JSONObject().apply {
                    put("_id", m._id); put("enabled", m.enabled); put("createdAt", m.createdAt)
                    put("name", m.name); put("dose", m.dose); put("unit", m.unit)
                }
            }))
        }

        val (code, _) = request("PUT", fileUrl, config.username, config.password, data.toString(), "application/json")
        if (code !in 200..299) throw Exception("上传失败: $code")
        return data.getString("exportedAt")
    }

    /** 从云端恢复，返回云端记录里的 exportedAt；解析出的记录/药品由调用方写回 */
    fun restore(config: WdConfig): JSONObject {
        val fileUrl = normalizeUrl(config.url) + "$BACKUP_DIR/$BACKUP_FILE"
        val (code, body) = request("GET", fileUrl, config.username, config.password)
        if (code !in 200..299) throw Exception("备份文件不存在: $code")
        return JSONObject(body)
    }
}
