package com.quickbox.util

import java.net.URI
import java.net.URL

/**
 * Extension function to safely create a URL from a String,
 * resolving the Java 20 deprecation of the URL(String) constructor.
 */
fun String.toUrl(): URL = URI.create(this).toURL()
