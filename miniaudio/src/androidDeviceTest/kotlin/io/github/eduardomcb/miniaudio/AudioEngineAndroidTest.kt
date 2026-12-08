package io.github.eduardomcb.miniaudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AudioEngineAndroidTest {
    @Test
    fun engineLoadsAndControlsInMemoryWav() {
        val engine = AudioEngine.create()
        try {
            val sound = engine.loadSound(generateWav())
            try {
                assertTrue(sound.durationMs in 450..550)

                sound.play()
                assertTrue(sound.isPlaying)

                sound.stop()
                assertFalse(sound.isPlaying)
            } finally {
                sound.close()
            }
        } finally {
            engine.close()
        }
    }

    private fun generateWav(
        durationMs: Int = 500,
        sampleRate: Int = 44_100,
    ): ByteArray {
        val sampleCount = durationMs * sampleRate / 1_000
        val dataSize = sampleCount * 2
        val wav = ByteArray(44 + dataSize)

        fun writeAscii(offset: Int, value: String) {
            value.encodeToByteArray().copyInto(wav, offset)
        }

        fun writeLittleEndian(offset: Int, value: Int) {
            wav[offset] = value.toByte()
            wav[offset + 1] = (value shr 8).toByte()
            wav[offset + 2] = (value shr 16).toByte()
            wav[offset + 3] = (value shr 24).toByte()
        }

        writeAscii(0, "RIFF")
        writeLittleEndian(4, 36 + dataSize)
        writeAscii(8, "WAVE")
        writeAscii(12, "fmt ")
        writeLittleEndian(16, 16)
        wav[20] = 1
        wav[22] = 1
        writeLittleEndian(24, sampleRate)
        writeLittleEndian(28, sampleRate * 2)
        wav[32] = 2
        wav[34] = 16
        writeAscii(36, "data")
        writeLittleEndian(40, dataSize)

        return wav
    }
}
