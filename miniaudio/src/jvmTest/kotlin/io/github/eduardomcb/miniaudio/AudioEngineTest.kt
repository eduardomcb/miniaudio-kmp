package io.github.eduardomcb.miniaudio

import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sin
import kotlin.test.*

class AudioEngineTest {

    private fun generateSineWaveWav(
        durationSec: Float = 0.5f,
        sampleRate: Int = 44100,
        frequency: Float = 440.0f
    ): ByteArray {
        val numSamples = (durationSec * sampleRate).toInt()
        val dataSize = numSamples * 2 // 16-bit mono = 2 bytes per sample
        val totalSize = 36 + dataSize

        val out = ByteArrayOutputStream()
        val buffer = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF header
        buffer.put("RIFF".toByteArray())
        buffer.putInt(totalSize)
        buffer.put("WAVE".toByteArray())

        // fmt chunk
        buffer.put("fmt ".toByteArray())
        buffer.putInt(16) // Subchunk1Size (16 for PCM)
        buffer.putShort(1) // AudioFormat (1 for PCM)
        buffer.putShort(1) // NumChannels (1 mono)
        buffer.putInt(sampleRate) // SampleRate
        buffer.putInt(sampleRate * 2) // ByteRate
        buffer.putShort(2) // BlockAlign
        buffer.putShort(16) // BitsPerSample

        // data chunk
        buffer.put("data".toByteArray())
        buffer.putInt(dataSize)

        out.write(buffer.array())

        val pcm = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until numSamples) {
            val angle = 2.0 * Math.PI * i * frequency / sampleRate
            val sample = (sin(angle) * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
            pcm.putShort(sample)
        }
        out.write(pcm.array())

        return out.toByteArray()
    }

    @Test
    fun testEngineLifecycleAndVolume() {
        val engine = AudioEngine.create()
        try {
            assertEquals(1.0f, engine.masterVolume, 0.05f)
            engine.masterVolume = 0.5f
            assertEquals(0.5f, engine.masterVolume, 0.05f)
        } finally {
            engine.close()
        }
    }

    @Test
    fun testSoundFromMemoryControls() {
        val wavBytes = generateSineWaveWav(durationSec = 1.0f)
        AudioEngine.create().use { engine ->
            val sound = engine.loadSound(wavBytes)
            try {
                assertTrue(sound.durationMs in 950..1050, "Expected duration ~1000ms, got ${sound.durationMs}")

                sound.volume = 0.8f
                assertEquals(0.8f, sound.volume, 0.05f)

                sound.pitch = 1.5f
                assertEquals(1.5f, sound.pitch, 0.05f)

                assertFalse(sound.isLooping)
                sound.isLooping = true
                assertTrue(sound.isLooping)

                assertFalse(sound.isPlaying)
                sound.play()
                assertTrue(sound.isPlaying)

                sound.pause()
                assertFalse(sound.isPlaying)

                sound.play()
                sound.stop()
                assertFalse(sound.isPlaying)

                sound.seekTo(500)
            } finally {
                sound.close()
            }
        }
    }

    @Test
    fun testSoundFromFile() {
        val wavBytes = generateSineWaveWav(durationSec = 0.5f)
        val tempFile = File.createTempFile("test_audio_", ".wav")
        tempFile.writeBytes(wavBytes)
        tempFile.deleteOnExit()

        AudioEngine.create().use { engine ->
            engine.loadSound(tempFile.absolutePath).use { sound ->
                assertTrue(sound.durationMs in 450..550)
                sound.play()
                assertTrue(sound.isPlaying)
                sound.stop()
            }
        }
    }

    @Test
    fun testFileNotFoundException() {
        AudioEngine.create().use { engine ->
            assertFailsWith<AudioException.FileNotFoundException> {
                engine.loadSound("/non/existent/path/audio.wav")
            }
        }
    }

    @Test
    fun testInvalidFormatException() {
        AudioEngine.create().use { engine ->
            assertFailsWith<AudioException.InvalidFormatException> {
                engine.loadSound(byteArrayOf(1, 2, 3, 4, 5))
            }
        }
    }

    @Test
    fun testRapidAllocDeallocStress() {
        val wavBytes = generateSineWaveWav(durationSec = 0.1f)
        AudioEngine.create().use { engine ->
            repeat(100) {
                val sound = engine.loadSound(wavBytes)
                sound.play()
                sound.stop()
                sound.close()
            }
        }
    }
}
