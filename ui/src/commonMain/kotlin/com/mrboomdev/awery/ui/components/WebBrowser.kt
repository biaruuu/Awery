package com.mrboomdev.awery.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

@Composable
fun rememberWebBrowserState(
    initialUrl: String,
    headers: Map<String, String> = emptyMap()
): WebBrowserState {
    return rememberSaveable(
        saver = WebBrowserState.Saver
    ) { WebBrowserState(initialUrl, headers) }
}

@Composable
expect fun WebBrowser(
    modifier: Modifier,
    state: WebBrowserState
)

expect class WebBrowserState(initialUrl: String, headers: Map<String, String>) {
    val url: String
    val headers: Map<String, String>
    val progress: Float
    fun loadUrl(url: String)
    fun reload()
    companion object
}

val WebBrowserState.Companion.Saver
    get() = mapSaver(
        save = {
            buildMap { 
                put("url", it.url)
                put("headers", it.headers.flatMap { (key, value) -> listOf(key, value) }.toTypedArray())
            }
        },
        
        restore = {
            WebBrowserState(
                initialUrl = it["url"] as String,
                headers = (it["headers"] as Array<*>).toList()
                    .chunked(2)
                    .associate { (key, value) -> key as String to value as String }
            )
        }
    )