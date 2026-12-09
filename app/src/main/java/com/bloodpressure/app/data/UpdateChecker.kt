package com.bloodpressure.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val version: String, val changelog: String, val url: String)

object UpdateChecker {
    private const val API = "https://api.github.com/repos/jerryzwj/blood-pressure-app/releases/latest"

    /**
     * 返回 null 表示已是最新；有新版本返回 UpdateInfo；检查失败抛异常。
     */
    suspend fun check(currentVersion: String): UpdateInfo? = withContext(Dispatchers.IO) {
        val conn = URL(API).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            val code = conn.responseCode
            if (code != 200) throw Exception("检查失败: $code")
            val body = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v")
            if (tag.isBlank() || tag == currentVersion) return@withContext null

            val assets = json.optJSONArray("assets")
            var url = json.optString("html_url")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.optString("name").endsWith(".apk")) {
                        url = a.optString("browser_download_url")
                        break
                    }
                }
            }
            UpdateInfo(tag, json.optString("body", "暂无更新说明"), url)
        } finally {
            conn.disconnect()
        }
    }
}
