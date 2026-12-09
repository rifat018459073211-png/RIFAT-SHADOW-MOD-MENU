package com.rifat.shadowmodmenu

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class BackendHealth(val ok: Boolean, val service: String, val message: String)

object BackendClient {
    fun checkHealth(baseUrl: String): BackendHealth {
        val connection = (URL(baseUrl.trimEnd('/') + "/health").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 5000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) BackendHealth(false, "", "HTTP $code")
            else {
                val json = JSONObject(body)
                BackendHealth(json.optBoolean("ok", false), json.optString("service"), "HTTP $code")
            }
        } finally { connection.disconnect() }
    }

    fun submitCommand(baseUrl: String, apkToken: String, action: String): String {
        require(apkToken.isNotBlank()) { "APK token is required" }
        val connection = (URL(baseUrl.trimEnd('/') + "/api/command").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 5000; readTimeout = 5000; doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apkToken")
        }
        return try {
            val payload = JSONObject().put("action", action).put("payload", JSONObject())
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("HTTP $code: $body")
            body
        } finally { connection.disconnect() }
    }
}
