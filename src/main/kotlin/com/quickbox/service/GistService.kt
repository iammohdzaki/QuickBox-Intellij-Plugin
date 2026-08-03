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
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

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
            val url = URL("https://api.github.com/gists")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "token $token")
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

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

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(payload.toString())
            }

            if (connection.responseCode in 200..299) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonResponse = JsonParser.parseString(response).asJsonObject
                return@withContext if (jsonResponse.has("html_url")) jsonResponse.get("html_url").asString else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    suspend fun deleteGist(gistUrl: String) = withContext(Dispatchers.IO) {
        val token = getToken() ?: return@withContext
        val gistId = gistUrl.substringAfterLast("/")
        try {
            val url = URL("https://api.github.com/gists/$gistId")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "DELETE"
            connection.setRequestProperty("Authorization", "token $token")
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
            connection.responseCode
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
