package com.quickbox.network

import com.intellij.util.io.HttpRequests
import java.net.HttpURLConnection

/**
 * A common network layer leveraging JetBrains' HttpRequests API, 
 * which properly handles IDE proxy settings, timeouts, and redirects.
 */
object NetworkClient {

    fun get(url: String, headers: Map<String, String> = emptyMap(), connectTimeoutMs: Int? = null, readTimeoutMs: Int? = null): String {
        var request = HttpRequests.request(url)
        if (connectTimeoutMs != null) request = request.connectTimeout(connectTimeoutMs)
        if (readTimeoutMs != null) request = request.readTimeout(readTimeoutMs)
        
        return request
            .tuner { connection ->
                headers.forEach { (key, value) ->
                    connection.setRequestProperty(key, value)
                }
            }
            .readString(null)
    }

    fun post(url: String, payload: String, headers: Map<String, String> = emptyMap(), contentType: String = "application/json"): String {
        return HttpRequests.post(url, contentType)
            .tuner { connection ->
                headers.forEach { (key, value) ->
                    connection.setRequestProperty(key, value)
                }
            }
            .connect { request ->
                request.write(payload)
                request.readString(null)
            }
    }

    fun delete(url: String, headers: Map<String, String> = emptyMap()): Int {
        return HttpRequests.request(url)
            .tuner { connection ->
                (connection as? HttpURLConnection)?.requestMethod = "DELETE"
                headers.forEach { (key, value) ->
                    connection.setRequestProperty(key, value)
                }
            }
            .connect { request ->
                (request.connection as? HttpURLConnection)?.responseCode ?: -1
            }
    }
}
