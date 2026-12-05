package com.leandrorosa.espelho

import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object Sender {
    private val executor = Executors.newSingleThreadScheduledExecutor()

    fun send(config: Config, app: String, title: String, text: String) {
        val json = JSONObject()
            .put("app", app.take(60))
            .put("title", title.take(120))
            .put("text", text.take(600))
            .put("time", System.currentTimeMillis())
            .toString()
        val topic = config.topic
        val body = Crypto.encrypt(json, config.key)
        executor.execute { post(topic, body, 1) }
    }

    private fun post(topic: String, body: String, attempt: Int) {
        var connection: HttpURLConnection? = null
        val ok = try {
            connection = URL("https://ntfy.sh/$topic").openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.outputStream.use { it.write(body.toByteArray()) }
            val status = connection.responseCode
            if (status !in 200..299) Log.w("Espelho", "ntfy respondeu $status")
            status in 200..299
        } catch (e: Exception) {
            Log.w("Espelho", "falha no envio", e)
            false
        } finally {
            connection?.disconnect()
        }
        if (!ok && attempt < 4) {
            executor.schedule({ post(topic, body, attempt + 1) }, attempt * 15L, TimeUnit.SECONDS)
        }
    }
}
