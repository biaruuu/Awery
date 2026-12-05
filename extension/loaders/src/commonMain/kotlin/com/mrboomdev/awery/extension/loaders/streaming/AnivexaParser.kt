package com.mrboomdev.awery.extension.loaders.streaming

import com.mrboomdev.awery.extension.sdk.Video
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/*
 * Parsing of the Anivexa API (https://github.com/walterwhite-69/Anivexa-API) responses.
 * This file is intentionally free of any IO and platform stuff.
 *
 * Everything what doesn't exactly match the requested anime, episode
 * or audio type is rejected, so that wrong videos are never being played.
 */

class AnivexaException(message: String): Exception(message)

enum class AnivexaAudio(val key: String) {
	SUB("sub"),
	DUB("dub")
}

data class AnivexaEpisode(
	/** Number as it appears in the [watchPath] */
	val number: String,
	val title: String?,
	val watchPath: String,
	val audio: AnivexaAudio,
	val isFiller: Boolean
)

data class AnivexaEpisodes(
	/** Title of the anime which the provider has matched */
	val matchedTitle: String?,
	val sub: List<AnivexaEpisode>,
	val dub: List<AnivexaEpisode>
)

object AnivexaParser {
	private val providerNameRegex = Regex("[a-z0-9_-]+")

	/**
	 * @return Providers supported by the server.
	 */
	fun parseServerInfo(body: String): List<String> {
		val root = parseObject(body)

		if(root.string("name")?.startsWith("Anivexa") != true) {
			throw AnivexaException("This isn't an Anivexa API server!")
		}

		return (root["providers"] as? JsonArray)
			?.mapNotNull { it.asString() }
			?.filter { providerNameRegex.matches(it) }
			?.takeIf { it.isNotEmpty() }
			?: throw AnivexaException("The server doesn't have any providers!")
	}

	fun parseEpisodes(body: String, provider: String, anilistId: String): AnivexaEpisodes {
		val root = parseObject(body)

		val data = root[provider] as? JsonObject
			?: throw AnivexaException(root.string("error") ?: "No data from $provider!")

		data.string("error")?.also { throw AnivexaException(it) }

		val episodes = data["episodes"] as? JsonObject
			?: throw AnivexaException("$provider returned no episodes!")

		fun parseList(audio: AnivexaAudio): List<AnivexaEpisode> {
			val idRegex = Regex("/?(watch/${Regex.escape(provider)}/${Regex.escape(anilistId)}/" +
					"${audio.key}/${Regex.escape(provider)}-(\\d+(?:\\.\\d+)?))/?")

			return (episodes[audio.key] as? JsonArray).orEmpty().mapNotNull { element ->
				val episode = element as? JsonObject ?: return@mapNotNull null
				val match = episode.string("id")?.let { idRegex.matchEntire(it) } ?: return@mapNotNull null
				val number = match.groupValues[2]
				val declaredNumber = episode.string("number")?.toDoubleOrNull()

				if(declaredNumber != null && declaredNumber != number.toDouble()) {
					return@mapNotNull null
				}

				AnivexaEpisode(
					number = number,
					title = episode.string("title")?.takeUnless { it.isBlank() },
					watchPath = match.groupValues[1],
					audio = audio,
					isFiller = episode.string("filler") == "true"
				)
			}.distinctBy { it.number.toDouble() }.sortedBy { it.number.toDouble() }
		}

		return AnivexaEpisodes(
			matchedTitle = (data["meta"] as? JsonObject)?.string("title"),
			sub = parseList(AnivexaAudio.SUB),
			dub = parseList(AnivexaAudio.DUB)
		).also {
			if(it.sub.isEmpty() && it.dub.isEmpty()) {
				throw AnivexaException("$provider has no episodes of this anime!")
			}
		}
	}

	/**
	 * @return Playable videos. Direct streams come first, web players are in the end.
	 */
	fun parseWatch(body: String, anilistId: String, episode: AnivexaEpisode): List<Video> {
		val root = parseObject(body)
		val rootStreams = (root["streams"] as? JsonArray).orEmpty()

		if(rootStreams.isEmpty()) {
			throw AnivexaException(root.string("error") ?: "No streams were found!")
		}

		root.string("anilistId")?.also {
			if(it != anilistId) throw AnivexaException("Server returned another anime ($it)!")
		}

		(root.string("episode") ?: root.string("ep"))?.toDoubleOrNull()?.also {
			if(it != episode.number.toDouble()) throw AnivexaException("Server returned another episode ($it)!")
		}

		root.string("audio")?.also {
			if(!matchesAudio(it, episode.audio)) throw AnivexaException("Server returned another audio type ($it)!")
		}

		val rootHeaders = root.headers()
		val rootSubtitles = root["subtitles"] as? JsonArray

		val videos = rootStreams.flatMap { element ->
			val stream = element as? JsonObject ?: return@flatMap emptyList()

			if(stream.string("audio")?.let { matchesAudio(it, episode.audio) } == false) {
				return@flatMap emptyList()
			}

			val url = stream.string("url")?.takeIf { it.isHttpUrl() } ?: return@flatMap emptyList()

			val headers = LinkedHashMap<String, String>().apply {
				putHeaders(rootHeaders)
				putHeaders(stream.headers())

				stream.string("referer")?.takeIf { it.isHttpUrl() }?.also {
					putHeaders(mapOf("Referer" to it))
				}
			}

			val type = stream.string("type")?.lowercase().orEmpty()
			val isWebPage = type == "embed" || type == "iframe"

			val details = listOfNotNull(
				stream.string("quality") ?: stream.string("variant"),
				stream.string("subtitleType")
			).filterNot { it.isBlank() }

			fun title(kind: String) = (listOf(stream.string("server") ?: "Server", kind) + details)
				.joinToString(" · ")

			// Encrypted playlists aren't supported. Only their web player can be opened.
			if(stream.string("playlist_key") != null || stream.string("key") != null) {
				val embed = stream.string("embed")?.takeIf { it.isHttpUrl() } ?: return@flatMap emptyList()
				return@flatMap listOf(Video(url = embed, title = title("Web player"), headers = headers, isWebPage = true))
			}

			if(isWebPage) {
				return@flatMap listOf(Video(url = url, title = title("Web player"), headers = headers, isWebPage = true))
			}

			val mimeType = when {
				"hls" in type || "m3u8" in type -> "application/x-mpegURL"
				"dash" in type || "mpd" in type -> "application/dash+xml"
				"mp4" in type -> "video/mp4"
				else -> null
			}

			val subtitles = ((stream["subtitles"] as? JsonArray) ?: rootSubtitles.takeIf { "subtitles" !in stream })
				.orEmpty()

			listOf(Video(
				url = url,
				title = title(when(mimeType) {
					"application/x-mpegURL" -> "HLS"
					"application/dash+xml" -> "DASH"
					"video/mp4" -> "MP4"
					else -> "Video"
				}),
				headers = headers,
				mimeType = mimeType,
				subtitleTracks = parseSubtitles(subtitles)
			))
		}.distinctBy { it.url to it.isWebPage }.sortedBy { it.isWebPage }

		return videos.ifEmpty {
			throw AnivexaException("No playable streams were found! Try another provider.")
		}
	}

	/**
	 * @return Subtitle tracks, the default one comes first.
	 */
	private fun parseSubtitles(array: List<JsonElement>): List<Video.Track> {
		return array.mapNotNull { element ->
			val subtitle = element as? JsonObject ?: return@mapNotNull null

			if(subtitle.string("kind")?.equals("thumbnails", ignoreCase = true) == true) {
				return@mapNotNull null
			}

			val url = (subtitle.string("url") ?: subtitle.string("file"))
				?.takeIf { it.isHttpUrl() } ?: return@mapNotNull null

			val language = subtitle.string("srclang") ?: subtitle.string("language") ?: subtitle.string("lang")
			val label = subtitle.string("label") ?: subtitle.string("title") ?: language

			val format = subtitle.string("format")?.lowercase()
				?: url.substringBefore('?').substringBefore('#').substringAfterLast('.').lowercase()

			val track = Video.Track(
				url = url,
				title = label?.takeUnless { it.isBlank() },
				locale = language,
				mimeType = when(format) {
					"ass", "ssa" -> "text/x-ssa"
					"srt", "subrip" -> "application/x-subrip"
					"ttml" -> "application/ttml+xml"
					else -> "text/vtt"
				}
			)

			val priority = when {
				subtitle.string("default") == "true" -> 0
				language?.startsWith("en", ignoreCase = true) == true
						|| label?.startsWith("English", ignoreCase = true) == true -> 1
				else -> 2
			}

			priority to track
		}.sortedBy { it.first }.map { it.second }.distinctBy { it.url }
	}

	private fun matchesAudio(value: String, audio: AnivexaAudio): Boolean {
		return when(value.lowercase()) {
			"sub", "s-sub", "subhard" -> audio == AnivexaAudio.SUB
			"dub", "s-dub", "dubhard" -> audio == AnivexaAudio.DUB
			else -> true
		}
	}

	private fun parseObject(body: String): JsonObject {
		return try {
			Json.parseToJsonElement(body) as? JsonObject
		} catch(_: IllegalArgumentException) {
			null
		} ?: throw AnivexaException("The server returned an invalid response!")
	}

	private fun JsonElement.asString() = (this as? JsonPrimitive)?.contentOrNull

	private fun JsonObject.string(key: String) = get(key)?.asString()

	private fun JsonObject.headers(): Map<String, String> {
		return (get("headers") as? JsonObject)?.mapNotNull { (key, value) ->
			value.asString()?.let { key to it }
		}?.toMap().orEmpty()
	}

	/** Header names are case insensitive, so we must not duplicate them. */
	private fun MutableMap<String, String>.putHeaders(headers: Map<String, String>) {
		headers.forEach { (name, value) ->
			keys.removeAll { it.equals(name, ignoreCase = true) }
			put(name, value)
		}
	}

	private fun String.isHttpUrl() = startsWith("https://") || startsWith("http://")

	private fun JsonArray?.orEmpty(): List<JsonElement> = this ?: emptyList()
}
