package com.mrboomdev.awery.ui.screens.player

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mrboomdev.awery.ui.components.AlertDialog
import com.mrboomdev.awery.ui.components.MediaPlayerState

internal interface PlayerDialog {
    @Composable
    operator fun invoke()
}

internal class SubtitlesDialog(
    private val player: MediaPlayerState,
    private val onDismissRequest: (PlayerDialog) -> Unit
): PlayerDialog {
    @Composable
    override fun invoke() {
        val tracks = player.video?.subtitleTracks.orEmpty()

        AlertDialog(
            onDismissRequest = { onDismissRequest(this) }
        ) {
            if(tracks.isEmpty()) {
                Text("This source has no separate subtitles.")
                return@AlertDialog
            }

            Column(Modifier.verticalScroll(rememberScrollState())) {
                @Composable
                fun Option(index: Int, title: String) {
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            player.selectSubtitle(index)
                            onDismissRequest(this@SubtitlesDialog)
                        }
                    ) {
                        Text(if(player.selectedSubtitle == index) "✓ $title" else title)
                    }
                }

                Option(-1, "Off")

                tracks.forEachIndexed { index, track ->
                    Option(index, track.title ?: track.locale ?: "Subtitle ${index + 1}")
                }
            }
        }
    }
}

internal class QualityDialog(
    private val onDismissRequest: (PlayerDialog) -> Unit
): PlayerDialog {
    @Composable
    override fun invoke() {
        AlertDialog(
            onDismissRequest = { onDismissRequest(this) }
        ) {
            Text("Quality dialog isn't finished yet!")
        }
    }
}