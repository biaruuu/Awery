package com.mrboomdev.awery.extension.sdk

import kotlinx.serialization.Serializable

@Serializable
data class Video(
    val url: String,
    val title: String? = null,
    val videoTracks: List<Track> = emptyList(),
    val subtitleTracks: List<Track> = emptyList(),
    val audioTracks: List<Track> = emptyList(),
    val headers: Map<String, String> = emptyMap(),
    /**
     * Set it if the type of the video cannot be guessed from the [url].
     */
    val mimeType: String? = null,
    /**
     * The [url] is a web page with a player rather than a media file.
     */
    val isWebPage: Boolean = false
) {
    @Serializable
    data class Track(
        val url: String,
        val title: String? = null,
        val locale: String? = null,
        val mimeType: String? = null
    )
}