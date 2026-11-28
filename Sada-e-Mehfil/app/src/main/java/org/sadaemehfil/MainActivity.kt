package org.sadaemehfil

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

private val Ink = Color(0xFF111820)
private val Panel = Color(0xFF1D2933)
private val Gold = Color(0xFFD8B36A)
private val Cream = Color(0xFFF4F0E6)

class MainActivity : ComponentActivity() {
    private var permissionGranted by mutableStateOf(false)
    private val requestMic = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
        if (!it) statusMessage = "Microphone permission is required for live processing."
    }
    private var statusMessage by mutableStateOf("Ready — connect headphones before starting.")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold, background = Ink, surface = Panel,
                onPrimary = Ink, onBackground = Cream, onSurface = Cream
            )) {
                SadaScreen(
                    permissionGranted = permissionGranted,
                    status = statusMessage,
                    onRequestPermission = { requestMic.launch(Manifest.permission.RECORD_AUDIO) },
                    onStatus = { statusMessage = it }
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching { AudioEngine.stop() }
        super.onDestroy()
    }
}

@Composable
private fun SadaScreen(
    permissionGranted: Boolean,
    status: String,
    onRequestPermission: () -> Unit,
    onStatus: (String) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var delay by remember { mutableFloatStateOf(800f) }
    var feedback by remember { mutableFloatStateOf(0.32f) }
    var wet by remember { mutableFloatStateOf(0.35f) }
    var pingPong by remember { mutableStateOf(false) }

    fun updateEngine() {
        AudioEngine.setParameters(delay, feedback, wet, pingPong)
    }

    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("SADA-E-MEHFIL", color = Gold, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("A free sound companion for Naatkhwaans", color = Cream, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("LIVE DELAY • OFFLINE • NO SUBSCRIPTION", color = Gold, style = MaterialTheme.typography.labelSmall)
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("LIVE PROCESSOR", color = Gold, fontWeight = FontWeight.Bold)
                Text(if (running) "● AUDIO ENGINE RUNNING" else "○ AUDIO ENGINE STOPPED",
                    color = if (running) Color(0xFF8BE0A4) else Cream)
                Button(
                    onClick = {
                        if (running) {
                            AudioEngine.stop()
                            running = false
                            onStatus("Stopped.")
                        } else if (!permissionGranted) {
                            onRequestPermission()
                        } else {
                            val result = AudioEngine.start()
                            if (result == 0) {
                                running = true
                                updateEngine()
                                onStatus("Live engine started. Use headphones to reduce feedback.")
                            } else onStatus("Could not start audio (code $result). Check microphone access and audio routing.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
                ) { Text(if (running) "STOP AUDIO" else "START LIVE AUDIO", fontWeight = FontWeight.Bold) }
                Text(status, color = Cream.copy(alpha = 0.72f), style = MaterialTheme.typography.bodySmall)
                Text("Use headphones. Loudspeaker-to-microphone feedback can become loud.", color = Gold, style = MaterialTheme.typography.bodySmall)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("DELAY CONTROLS", color = Gold, fontWeight = FontWeight.Bold)
                Text("Delay time: ${delay.roundToInt()} ms")
                Slider(value = delay, onValueChange = { delay = it; if (running) updateEngine() },
                    valueRange = 50f..3200f)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(50f, 200f, 800f, 3200f).forEach { ms ->
                        OutlinedButton(onClick = { delay = ms; if (running) updateEngine() }) {
                            Text("${ms.toInt()} ms")
                        }
                    }
                }
                Text("Feedback: ${(feedback * 100).roundToInt()}%")
                Slider(value = feedback, onValueChange = { feedback = it; if (running) updateEngine() }, valueRange = 0f..0.85f)
                Text("Echo level: ${(wet * 100).roundToInt()}%")
                Slider(value = wet, onValueChange = { wet = it; if (running) updateEngine() }, valueRange = 0f..1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Stereo ping-pong", modifier = Modifier.weight(1f))
                    Switch(checked = pingPong, onCheckedChange = { pingPong = it; if (running) updateEngine() })
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("COMING IN THE NEXT BUILD", color = Gold, fontWeight = FontWeight.Bold)
                Text("5-band EQ • compressor • reverb • modulation/analog modes • presets • WAV/MP3 recording and export • audio-file processing",
                    color = Cream.copy(alpha = 0.82f))
            }
        }
        Text("Sada-e-Mehfil is an independent community project. Built to keep essential audio tools accessible.",
            color = Cream.copy(alpha = 0.55f), style = MaterialTheme.typography.labelSmall)
    }
}
