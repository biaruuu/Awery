package com.mrboomdev.awery.ui.screens.settings.pages

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mrboomdev.awery.data.settings.AwerySettings
import com.mrboomdev.awery.data.settings.collectAsState
import com.mrboomdev.awery.data.settings.update
import com.mrboomdev.awery.extension.loaders.streaming.AnivexaClient
import com.mrboomdev.awery.extension.loaders.streaming.normalizeServerUrl
import com.mrboomdev.awery.extension.loaders.streaming.serverDisplayName
import com.mrboomdev.awery.resources.Res
import com.mrboomdev.awery.resources.cancel
import com.mrboomdev.awery.resources.ic_add
import com.mrboomdev.awery.resources.ic_delete_outlined
import com.mrboomdev.awery.resources.ic_link
import com.mrboomdev.awery.ui.components.AlertDialog
import com.mrboomdev.awery.ui.components.IconButton
import com.mrboomdev.awery.ui.screens.settings.SettingsDefaults
import com.mrboomdev.awery.ui.screens.settings.itemClickable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsStreamingPage(
	modifier: Modifier,
	windowInsets: WindowInsets,
	onBack: (() -> Unit)?
) {
	val servers by AwerySettings.streamingServers.collectAsState()
	val coroutineScope = rememberCoroutineScope()
	var showAddDialog by rememberSaveable { mutableStateOf(false) }

	if(showAddDialog) {
		AddServerDialog(onDismissRequest = { showAddDialog = false })
	}

	SettingsDefaults.page(
		modifier = modifier,
		windowInsets = windowInsets,
		onBack = onBack,
		title = { Text("Streaming sources") }
	) { contentPadding ->
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = contentPadding
		) {
			item("info") {
				Text(
					modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					text = "Add the address of an Anivexa API server which you run or are allowed to use. " +
							"Its providers will appear in the Watch tab of anime from the AniList catalog. " +
							"No extensions are required."
				)
			}

			items(
				items = servers,
				key = { "server:$it" }
			) { server ->
				SettingsDefaults.itemCustom(
					icon = {
						androidx.compose.material3.Icon(
							modifier = Modifier.size(24.dp),
							tint = MaterialTheme.colorScheme.primary,
							painter = painterResource(Res.drawable.ic_link),
							contentDescription = null
						)
					},
					title = { Text(serverDisplayName(server)) },
					description = { Text(server) }
				) {
					IconButton(
						modifier = Modifier.size(40.dp),
						padding = 8.dp,
						painter = painterResource(Res.drawable.ic_delete_outlined),
						contentDescription = "Remove server",
						onClick = {
							coroutineScope.launch {
								AwerySettings.streamingServers.update { it - server }
							}
						}
					)
				}
			}

			item("add") {
				SettingsDefaults.itemClickable(
					title = "Add server",
					icon = painterResource(Res.drawable.ic_add),
					onClick = { showAddDialog = true }
				)
			}
		}
	}
}

@Composable
private fun AddServerDialog(
	onDismissRequest: () -> Unit
) {
	val coroutineScope = rememberCoroutineScope()
	var input by rememberSaveable { mutableStateOf("") }
	var error by remember { mutableStateOf<String?>(null) }
	var isChecking by remember { mutableStateOf(false) }

	fun add() {
		if(isChecking) return
		val url = normalizeServerUrl(input)

		if(url == null) {
			error = "Invalid server address!"
			return
		}

		isChecking = true
		error = null

		coroutineScope.launch {
			try {
				withContext(Dispatchers.Default) {
					AnivexaClient(url).getProviders()
				}

				AwerySettings.streamingServers.update { (it + url).distinct() }
				onDismissRequest()
			} catch(e: CancellationException) {
				throw e
			} catch(t: Throwable) {
				error = "Failed to connect: ${t.message}"
			} finally {
				isChecking = false
			}
		}
	}

	AlertDialog(
		onDismissRequest = onDismissRequest,
		title = { Text("Add server") },
		confirmButton = {
			TextButton(
				enabled = !isChecking,
				onClick = ::add
			) {
				Text(if(isChecking) "Checking…" else "Add")
			}
		},
		cancelButton = {
			TextButton(onClick = onDismissRequest) {
				Text(stringResource(Res.string.cancel))
			}
		}
	) {
		OutlinedTextField(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 16.dp),
			value = input,
			enabled = !isChecking,
			isError = error != null,
			singleLine = true,
			placeholder = { Text("https://my-server.example.com") },
			supportingText = error?.let {{
				Text(
					color = MaterialTheme.colorScheme.error,
					text = it
				)
			}},
			onValueChange = {
				input = it
				error = null
			},
			keyboardOptions = KeyboardOptions(
				keyboardType = KeyboardType.Uri,
				imeAction = ImeAction.Done
			),
			keyboardActions = KeyboardActions(
				onDone = { add() }
			)
		)
	}
}
