package com.ahmed.mediadownloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val viewModel: DownloadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If launched via "Share" from another app, pre-fill the URL field.
        val sharedText = intent?.takeIf { it.action == android.content.Intent.ACTION_SEND }
            ?.getStringExtra(android.content.Intent.EXTRA_TEXT)

        setContent {
            MaterialTheme {
                val state by viewModel.state.collectAsState()
                LaunchedEffect(sharedText) {
                    if (!sharedText.isNullOrBlank()) viewModel.onUrlChange(sharedText)
                }
                Surface(modifier = Modifier.fillMaxSize()) {
                    GrabScreen(
                        state = state,
                        onUrlChange = viewModel::onUrlChange,
                        onDownloadClick = viewModel::startDownload
                    )
                }
            }
        }
    }
}

@Composable
fun GrabScreen(
    state: DownloadUiState,
    onUrlChange: (String) -> Unit,
    onDownloadClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("MediaGrab", style = MaterialTheme.typography.headlineMedium)
        Text(
            "الصق رابط فيديو / صوت / صورة",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        OutlinedTextField(
            value = state.url,
            onValueChange = onUrlChange,
            label = { Text("الرابط") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onDownloadClick,
            enabled = !state.isRunning,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isRunning) "جاري التحميل..." else "تحميل بأعلى جودة")
        }

        if (state.isRunning) {
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(state.statusLine, style = MaterialTheme.typography.bodySmall)
        }

        state.error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        state.lastFile?.let { file ->
            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("آخر ملف محفوظ:", style = MaterialTheme.typography.labelMedium)
                    Text(file.name, style = MaterialTheme.typography.bodyLarge)
                    Text(file.absolutePath, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
