package com.mrboomdev.awery.extension.loaders.streaming

import com.mrboomdev.awery.core.Awery
import com.mrboomdev.awery.core.http
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Client of a single Anivexa API server.
 */
class AnivexaClient(val baseUrl: String) {
	// "/" of a self-hosted server is a landing page, while any unknown route returns the server info
	suspend fun getProviders() = AnivexaParser.parseServerInfo(request("info"))

	suspend fun getEpisodes(provider: String, anilistId: String) = AnivexaParser.parseEpisodes(
		request("episodes/$provider/$anilistId?map=false"), provider, anilistId)

	suspend fun getVideos(anilistId: String, episode: AnivexaEpisode) = AnivexaParser.parseWatch(
		request(episode.watchPath), anilistId, episode)

	private suspend fun request(path: String): String {
		val response = Awery.http.get("$baseUrl/$path") {
			expectSuccess = false

			// Servers scrape providers on demand, which may be really slow
			timeout {
				requestTimeoutMillis = 90_000
				socketTimeoutMillis = 90_000
			}
		}

		val body = response.bodyAsText()

		if(!response.status.isSuccess()) {
			val message = try {
				((Json.parseToJsonElement(body) as? JsonObject)?.get("error") as? JsonPrimitive)?.contentOrNull
			} catch(_: IllegalArgumentException) {
				null
			}

			throw AnivexaException(message ?: "Server responded with ${response.status}")
		}

		return body
	}
}
