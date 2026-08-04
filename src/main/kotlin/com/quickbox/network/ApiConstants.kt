package com.quickbox.network

object ApiConstants {
    const val GITHUB_API_BASE_URL = "https://api.github.com"
    const val GISTS_ENDPOINT = "$GITHUB_API_BASE_URL/gists"
    
    // Headers
    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_ACCEPT = "Accept"
    const val HEADER_CONTENT_TYPE = "Content-Type"
    const val HEADER_USER_AGENT = "User-Agent"
    
    // Header Values
    const val ACCEPT_GITHUB_V3_JSON = "application/vnd.github.v3+json"
    const val DEFAULT_USER_AGENT = "Mozilla/5.0"
}
