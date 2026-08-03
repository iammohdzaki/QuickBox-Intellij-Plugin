package com.quickbox.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URI

@Service(Service.Level.APP)
class LinkMetadataService {
    
    private val log = logger<LinkMetadataService>()
    
    fun fetchTitleAsync(url: String, onTitleFetched: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                log.info("Starting OpenGraph fetch for URL: $url")
                val connection = URI(url).toURL().openConnection()
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                
                val html = connection.inputStream.bufferedReader().use { it.readText() }
                
                val titleRegex = "<title>(.*?)</title>".toRegex(RegexOption.IGNORE_CASE)
                val title = titleRegex.find(html)?.groupValues?.get(1)?.trim()
                
                if (!title.isNullOrBlank()) {
                    log.info("Successfully fetched title: $title for URL: $url")
                    onTitleFetched(title)
                } else {
                    log.warn("Regex found no <title> in HTML for URL: $url")
                }
            } catch (e: Exception) {
                log.warn("Failed to fetch metadata for URL: $url", e)
            }
        }
    }
}
