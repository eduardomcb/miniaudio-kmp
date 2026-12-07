package io.github.eduardomcb.miniaudio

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
import androidx.compose.ui.unit.sp
import kotlin.math.sin

private fun generateMelodyWav(sampleRate: Int = 44100): ByteArray {
    // 6-note arpeggio: C4, E4, G4, C5, G4, C5
    val notes = doubleArrayOf(261.63, 329.63, 392.00, 523.25, 392.00, 523.25)
    val noteDuration = 0.30
    val totalDuration = notes.size * noteDuration
    val totalSamples = (totalDuration * sampleRate).toInt()
    val dataSize = totalSamples * 2

    val wav = ByteArray(44 + dataSize)

    // RIFF header
    "RIFF".encodeToByteArray().copyInto(wav, 0)
    val fileSizeMinus8 = 36 + dataSize
    wav[4] = (fileSizeMinus8 and 0xFF).toByte()
    wav[5] = ((fileSizeMinus8 shr 8) and 0xFF).toByte()
    wav[6] = ((fileSizeMinus8 shr 16) and 0xFF).toByte()
    wav[7] = ((fileSizeMinus8 shr 24) and 0xFF).toByte()
    "WAVE".encodeToByteArray().copyInto(wav, 8)

    // fmt subchunk
    "fmt ".encodeToByteArray().copyInto(wav, 12)
    wav[16] = 16; wav[17] = 0; wav[18] = 0; wav[19] = 0 // PCM
    wav[20] = 1; wav[21] = 0 // format 1 (PCM)
    wav[22] = 1; wav[23] = 0 // mono
    wav[24] = (sampleRate and 0xFF).toByte()
    wav[25] = ((sampleRate shr 8) and 0xFF).toByte()
    wav[26] = ((sampleRate shr 16) and 0xFF).toByte()
    wav[27] = ((sampleRate shr 24) and 0xFF).toByte()

    val byteRate = sampleRate * 2
    wav[28] = (byteRate and 0xFF).toByte()
    wav[29] = ((byteRate shr 8) and 0xFF).toByte()
    wav[30] = ((byteRate shr 16) and 0xFF).toByte()
    wav[31] = ((byteRate shr 24) and 0xFF).toByte()

    wav[32] = 2; wav[33] = 0 // block align = 2
    wav[34] = 16; wav[35] = 0 // bits per sample = 16

    // data subchunk
    "data".encodeToByteArray().copyInto(wav, 36)
    wav[40] = (dataSize and 0xFF).toByte()
    wav[41] = ((dataSize shr 8) and 0xFF).toByte()
    wav[42] = ((dataSize shr 16) and 0xFF).toByte()
    wav[43] = ((dataSize shr 24) and 0xFF).toByte()

    val samplesPerNote = (noteDuration * sampleRate).toInt()
    var offset = 44

    for (sampleIdx in 0 until totalSamples) {
        val noteIdx = (sampleIdx / samplesPerNote).coerceIn(0, notes.lastIndex)
        val freq = notes[noteIdx]
        val noteSampleIdx = sampleIdx % samplesPerNote
        val progress = noteSampleIdx.toDouble() / samplesPerNote.toDouble()
        val envelope = 1.0 - (progress * 0.65)

        val angle = 2.0 * Math.PI * sampleIdx * freq / sampleRate
        val sampleVal = (sin(angle) * 30000.0 * envelope).toInt().coerceIn(-32768, 32767)

        wav[offset] = (sampleVal and 0xFF).toByte()
        wav[offset + 1] = ((sampleVal shr 8) and 0xFF).toByte()
        offset += 2
    }

    return wav
}

@Composable
fun App() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            var engine by remember { mutableStateOf<AudioEngine?>(null) }
            var sound by remember { mutableStateOf<Sound?>(null) }

            var masterVolume by remember { mutableStateOf(1.0f) }
            var soundVolume by remember { mutableStateOf(1.0f) }
            var pitch by remember { mutableStateOf(1.0f) }
            var isLooping by remember { mutableStateOf(false) }
            var statusText by remember { mutableStateOf("Ready") }

            DisposableEffect(Unit) {
                try {
                    val createdEngine = AudioEngine.create()
                    val wavData = generateMelodyWav()
                    val createdSound = createdEngine.loadSound(wavData)
                    engine = createdEngine
                    sound = createdSound
                    statusText = "Engine Initialized (${createdSound.durationMs}ms buffer)"
                } catch (e: Exception) {
                    statusText = "Error: ${e.message}"
                }

                onDispose {
                    sound?.close()
                    engine?.close()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "miniaudio-kmp",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Kotlin Multiplatform Audio Engine",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Status: $statusText",
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Button(
                                onClick = {
                                    sound?.let {
                                        it.play()
                                        statusText = "Playing"
                                    }
                                }
                            ) {
                                Text("Play")
                            }

                            FilledTonalButton(
                                onClick = {
                                    sound?.let {
                                        it.pause()
                                        statusText = "Paused"
                                    }
                                }
                            ) {
                                Text("Pause")
                            }

                            OutlinedButton(
                                onClick = {
                                    sound?.let {
                                        it.stop()
                                        statusText = "Stopped"
                                    }
                                }
                            ) {
                                Text("Stop")
                            }
                        }
                    }
                }

                // Volume & Pitch Controls
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Master Volume")
                                Text("${(masterVolume * 100).toInt()}%")
                            }
                            Slider(
                                value = masterVolume,
                                onValueChange = {
                                    masterVolume = it
                                    engine?.masterVolume = it
                                },
                                valueRange = 0.0f..1.0f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sound Volume")
                                Text("${(soundVolume * 100).toInt()}%")
                            }
                            Slider(
                                value = soundVolume,
                                onValueChange = {
                                    soundVolume = it
                                    sound?.volume = it
                                },
                                valueRange = 0.0f..1.0f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Pitch / Speed")
                                Text("${(pitch * 100).toInt() / 100.0}x")
                            }
                            Slider(
                                value = pitch,
                                onValueChange = {
                                    pitch = it
                                    sound?.pitch = it
                                },
                                valueRange = 0.5f..2.0f
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Loop Playback")
                            Switch(
                                checked = isLooping,
                                onCheckedChange = {
                                    isLooping = it
                                    sound?.isLooping = it
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
