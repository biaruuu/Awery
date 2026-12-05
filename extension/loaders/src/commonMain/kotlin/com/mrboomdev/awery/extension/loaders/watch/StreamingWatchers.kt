package com.mrboomdev.awery.extension.loaders.watch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mrboomdev.awery.extension.loaders.streaming.AnivexaAudio
import com.mrboomdev.awery.extension.loaders.streaming.AnivexaClient
import com.mrboomdev.awery.extension.loaders.streaming.AnivexaEpisode
import com.mrboomdev.awery.extension.loaders.streaming.serverDisplayName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val providerNames = mapOf(
	"anihq" to "AniHQ",
	"reanime" to "ReAnime",
	"anikoto" to "AniKoto",
	"animegg" to "AnimeGG",
	"animenosub" to "AnimeNoSub",
	"anizone" to "AniZone",
	"aniwaves" to "AniWaves",
	"pahenime" to "Pahenime",
	"kaa" to "Kickassanime",
	"animedunya" to "AnimeDunya",
	"animeonsen" to "AnimeOnsen",
	"anipm" to "Ani.pm",
	"animeheaven" to "AnimeHeaven",
	"mmani" to "MMani"
)

/**
 * A node which loads its children only when asked to,
 * so that we don't request every single episode of every provider.
 */
abstract class LazyWatcher(
	private val coroutineScope: CoroutineScope
): WatcherNode.Variants {
	private val _children = mutableStateListOf<WatcherNode>()
	override val children: List<WatcherNode> = _children

	private var _isLoading by mutableStateOf(false)
	override val isLoading get() = _isLoading

	private var _error by mutableStateOf<Throwable?>(null)
	override val error get() = _error

	var didLoad by mutableStateOf(false)
		private set

	override val keepOrder = true

	protected abstract suspend fun loadChildren(): List<WatcherNode>

	override fun loadIfNeeded() {
		if(didLoad || isLoading || error != null) return
		_isLoading = true

		coroutineScope.launch(Dispatchers.Default) {
			load()
		}
	}

	override suspend fun load() {
		_error = null
		_isLoading = true

		try {
			val result = loadChildren()
			_children.clear()
			_children.addAll(result)
			didLoad = true
		} catch(e: CancellationException) {
			throw e
		} catch(t: Throwable) {
			_error = t
		} finally {
			_isLoading = false
		}
	}
}

class StreamingServerWatcher(
	private val serverUrl: String,
	private val anilistId: String,
	private val coroutineScope: CoroutineScope
): LazyWatcher(coroutineScope) {
	override val id = "server:$serverUrl"
	override val title = serverDisplayName(serverUrl)

	override suspend fun loadChildren(): List<WatcherNode> {
		val client = AnivexaClient(serverUrl)

		return client.getProviders().map { provider ->
			ProviderWatcher(client, provider, anilistId, coroutineScope)
		}
	}
}

private class ProviderWatcher(
	private val client: AnivexaClient,
	private val provider: String,
	private val anilistId: String,
	private val coroutineScope: CoroutineScope
): LazyWatcher(coroutineScope) {
	private val name = providerNames[provider] ?: provider
	private var matchedTitle by mutableStateOf<String?>(null)

	override val id = "provider:${client.baseUrl}:$provider"
	override val title get() = matchedTitle?.let { "$name — $it" } ?: name

	override suspend fun loadChildren(): List<WatcherNode> {
		val episodes = client.getEpisodes(provider, anilistId)
		matchedTitle = episodes.matchedTitle

		return listOf(
			AnivexaAudio.SUB to episodes.sub,
			AnivexaAudio.DUB to episodes.dub
		).filter { it.second.isNotEmpty() }.map { (audio, list) ->
			AudioWatcher(
				id = "$id:${audio.key}",
				title = if(audio == AnivexaAudio.SUB) "Subbed" else "Dubbed",
				children = list.map { EpisodeWatcher(client, name, anilistId, it, coroutineScope) }
			)
		}
	}
}

private class AudioWatcher(
	override val id: String,
	override val title: String,
	override val children: List<WatcherNode>
): WatcherNode.Variants {
	override val isLoading = false
	override val keepOrder = true
	override suspend fun load() {}
}

private class EpisodeWatcher(
	private val client: AnivexaClient,
	providerName: String,
	private val anilistId: String,
	private val episode: AnivexaEpisode,
	coroutineScope: CoroutineScope
): LazyWatcher(coroutineScope), WatcherNode.Episode {
	override val id = episode.watchPath

	override val title = buildString {
		append("Episode ${episode.number}")

		episode.title?.takeUnless { it.equals("Episode ${episode.number}", ignoreCase = true) }?.also {
			append(" · $it")
		}

		if(episode.isFiller) append(" (filler)")
	}

	override val playerTitle = "$title · $providerName"

	override suspend fun loadChildren(): List<WatcherNode> {
		return client.getVideos(anilistId, episode).map { result ->
			object : WatcherNode.Video {
				override val video = result
				override val id = "${result.isWebPage}:${result.url}"
			}
		}
	}
}
