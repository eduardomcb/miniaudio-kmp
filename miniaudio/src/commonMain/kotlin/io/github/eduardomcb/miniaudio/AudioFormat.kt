package io.github.eduardomcb.miniaudio

public enum class AudioFormat {
    UNKNOWN,
    WAV,
    MP3,
    FLAC,
    VORBIS
}

public data class AudioDeviceInfo(
    val name: String,
    val isDefault: Boolean,
    val sampleRate: Int,
    val channels: Int
)
