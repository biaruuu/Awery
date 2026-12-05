package com.mrboomdev.awery.extension.loaders.streaming

private val localHostRegex = Regex(
	"(localhost|127\\.\\d+\\.\\d+\\.\\d+|10\\.\\d+\\.\\d+\\.\\d+|192\\.168\\.\\d+\\.\\d+|" +
			"172\\.(1[6-9]|2\\d|3[01])\\.\\d+\\.\\d+)(:\\d+)?(/.*)?")

private val validUrlRegex = Regex("https?://[^\\s/?#@]+(/[^\\s?#]*)?")

/**
 * @return A normalized base url of a streaming server or null if the input is invalid.
 */
fun normalizeServerUrl(input: String): String? {
	var url = input.trim()

	if("://" !in url) {
		// Servers in the local network usually don't have certificates
		url = if(localHostRegex.matches(url)) "http://$url" else "https://$url"
	}

	url = url.trimEnd('/')
	return url.takeIf { validUrlRegex.matches(it) }
}

fun serverDisplayName(url: String) = url.substringAfter("://")
