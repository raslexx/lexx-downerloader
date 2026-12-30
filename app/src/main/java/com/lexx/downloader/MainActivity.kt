package com.lexx.downloader

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.net.URL

private val Lime = Color(0xFFB7F34A)
private val Dark = Color(0xFF10130D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LexxApp(this) }
    }
}

@Composable
fun LexxApp(context: Context) {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Ready when you are.") }
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, background = Dark, surface = Color(0xFF1B2117))) {
        Surface(Modifier.fillMaxSize(), color = Dark) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("LEXX", style = MaterialTheme.typography.headlineLarge, color = Lime)
                Text("DOWNLOADER", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text("TALK LESS. LEXX MORE.", color = Lime)
                Text("Paste a direct HTTPS link to a file you have permission to download.", color = Color.LightGray)
                OutlinedTextField(value = url, onValueChange = { url = it },
                    label = { Text("Direct media URL") }, modifier = Modifier.fillMaxWidth(),
                    minLines = 2)
                Button(onClick = {
                    try {
                        val parsed = Uri.parse(url.trim())
                        require(parsed.scheme == "https" && !parsed.host.isNullOrBlank()) { "Use a valid HTTPS link." }
                        val request = DownloadManager.Request(parsed)
                            .setTitle("LEXX Downloader")
                            .setDescription("Downloading to your Downloads folder")
                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, parsed.lastPathSegment ?: "lexx_download")
                            .setAllowedOverMetered(true).setAllowedOverRoaming(false)
                        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        manager.enqueue(request)
                        message = "Download queued. Check your notification shade and Downloads folder."
                    } catch (e: Exception) {
                        message = e.message ?: "Could not start download."
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("DOWNLOAD") }
                Text(message, color = Lime)
                Text("Note: this starter build downloads direct file links only. It does not extract media from streaming sites or bypass DRM.", color = Color.Gray)
            }
        }
    }
}
