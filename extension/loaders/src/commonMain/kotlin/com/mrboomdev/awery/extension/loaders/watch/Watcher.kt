package com.mrboomdev.awery.extension.loaders.watch

sealed interface WatcherNode {
	val title: String
	val id: String
	
	val isLoading: Boolean
		get() = false
	
	val error: Throwable?
		get() = null

	interface Variants: WatcherNode {
		val children: List<WatcherNode>
		
		/** Children are already in the right order and none of them should be picked automatically */
		val keepOrder: Boolean
			get() = false
		
		suspend fun load()
		
		/** Called when the user opens this node */
		fun loadIfNeeded() {}
	}
	
	/**
	 * A node whose videos belong to a single episode.
	 * Not a [WatcherNode] subtype to keep `when` over nodes exhaustive.
	 */
	interface Episode {
		val playerTitle: String
	}

	interface Video: WatcherNode {
		val video: com.mrboomdev.awery.extension.sdk.Video
		
		override val title: String
			get() = video.title ?: video.url
		
		override val id: String
			get() = video.url
	}
}