package com.quickbox.service

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.credentialStore.generateServiceName
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.components.Service
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.quickbox.network.NetworkClient
import com.quickbox.network.ApiConstants
import com.quickbox.domain.QuickItem
import com.quickbox.domain.ItemScope
import java.time.Instant

@Service(Service.Level.APP)
class GistService {

    private val credentialAttributes = CredentialAttributes(
        generateServiceName("QuickBox", "GitHubGistToken")
    )

    fun getToken(): String? {
        return PasswordSafe.instance.getPassword(credentialAttributes)
    }

    fun setToken(token: String?) {
        if (token.isNullOrBlank()) {
            PasswordSafe.instance.set(credentialAttributes, null)
        } else {
            PasswordSafe.instance.set(credentialAttributes, Credentials("QuickBoxUser", token))
        }
    }

    suspend fun createGist(filename: String, code: String, isPublic: Boolean = false): String? = withContext(Dispatchers.IO) {
        val token = getToken() ?: return@withContext null
        
        try {
            // Build JSON manually using Gson
            val filesJson = JsonObject()
            val fileContentJson = JsonObject()
            fileContentJson.addProperty("content", code)
            
            // Provide a sensible filename based on language
            val safeFilename = if (filename.contains(".")) filename else "$filename.txt"
            filesJson.add(safeFilename, fileContentJson)

            val payload = JsonObject()
            payload.addProperty("description", "Snippet created via QuickBox IntelliJ Plugin")
            payload.addProperty("public", isPublic)
            payload.add("files", filesJson)

            val headers = mapOf(
                ApiConstants.HEADER_AUTHORIZATION to "token $token",
                ApiConstants.HEADER_ACCEPT to ApiConstants.ACCEPT_GITHUB_V3_JSON
            )

            val response = NetworkClient.post(
                url = ApiConstants.GISTS_ENDPOINT,
                payload = payload.toString(),
                headers = headers
            )

            val jsonResponse = JsonParser.parseString(response).asJsonObject
            return@withContext if (jsonResponse.has("html_url")) jsonResponse.get("html_url").asString else null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    suspend fun deleteGist(gistUrl: String) = withContext(Dispatchers.IO) {
        val token = getToken() ?: return@withContext
        val gistId = gistUrl.substringAfterLast("/")
        try {
            val headers = mapOf(
                ApiConstants.HEADER_AUTHORIZATION to "token $token",
                ApiConstants.HEADER_ACCEPT to ApiConstants.ACCEPT_GITHUB_V3_JSON
            )
            NetworkClient.delete(
                url = "${ApiConstants.GISTS_ENDPOINT}/$gistId",
                headers = headers
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun fetchAllGists(): List<QuickItem.Snippet> = withContext(Dispatchers.IO) {
        val token = getToken() ?: return@withContext emptyList()
        val snippets = mutableListOf<QuickItem.Snippet>()
        
        try {
            val headers = mapOf(
                ApiConstants.HEADER_AUTHORIZATION to "token $token",
                ApiConstants.HEADER_ACCEPT to ApiConstants.ACCEPT_GITHUB_V3_JSON
            )
            val response = NetworkClient.get(
                url = ApiConstants.GISTS_ENDPOINT,
                headers = headers
            )
            
            val jsonArray = JsonParser.parseString(response).asJsonArray
            for (element in jsonArray) {
                val gistObj = element.asJsonObject
                val gistId = gistObj.get("id").asString
                val htmlUrl = gistObj.get("html_url").asString
                val updatedAt = gistObj.get("updated_at").asString
                val filesObj = gistObj.getAsJsonObject("files")
                
                val firstFileKey = filesObj.keySet().firstOrNull() ?: continue
                val fileObj = filesObj.getAsJsonObject(firstFileKey)
                val fileName = fileObj.get("filename").asString
                val rawUrl = fileObj.get("raw_url").asString
                
                val code = try {
                    NetworkClient.get(rawUrl, mapOf(ApiConstants.HEADER_AUTHORIZATION to "token $token"))
                } catch (e: Exception) {
                    "// Failed to fetch content"
                }
                
                val timestamp = try {
                    Instant.parse(updatedAt).toEpochMilli()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }
                
                val ext = fileName.substringAfterLast('.', "")
                val tags = mutableListOf("gist")
                if (ext.isNotBlank()) tags.add(ext)

                snippets.add(
                    QuickItem.Snippet(
                        id = "gist-$gistId",
                        timestamp = timestamp,
                        autoTags = tags,
                        scope = ItemScope.GLOBAL,
                        code = code,
                        languageId = ext,
                        gistUrl = htmlUrl
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return@withContext snippets
    }
}
