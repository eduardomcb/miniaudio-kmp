package io.github.eduardomcb.miniaudio.internal

internal object NativeAudioBridge {
    @JvmStatic
    external fun engineInit(): Long

    @JvmStatic
    external fun engineUninit(enginePtr: Long)

    @JvmStatic
    external fun engineSetMasterVolume(enginePtr: Long, volume: Float)

    @JvmStatic
    external fun engineGetMasterVolume(enginePtr: Long): Float

    @JvmStatic
    external fun soundInitFromFile(enginePtr: Long, filePath: String): Long

    @JvmStatic
    external fun soundInitFromMemory(enginePtr: Long, data: ByteArray, length: Int): Long

    @JvmStatic
    external fun soundUninit(soundPtr: Long)

    @JvmStatic
    external fun soundPlay(soundPtr: Long)

    @JvmStatic
    external fun soundPause(soundPtr: Long)

    @JvmStatic
    external fun soundStop(soundPtr: Long)

    @JvmStatic
    external fun soundSeekTo(soundPtr: Long, positionMs: Long)

    @JvmStatic
    external fun soundGetDurationMs(soundPtr: Long): Long

    @JvmStatic
    external fun soundSetVolume(soundPtr: Long, volume: Float)

    @JvmStatic
    external fun soundGetVolume(soundPtr: Long): Float

    @JvmStatic
    external fun soundSetPitch(soundPtr: Long, pitch: Float)

    @JvmStatic
    external fun soundGetPitch(soundPtr: Long): Float

    @JvmStatic
    external fun soundSetLooping(soundPtr: Long, looping: Boolean)

    @JvmStatic
    external fun soundIsLooping(soundPtr: Long): Boolean

    @JvmStatic
    external fun soundIsPlaying(soundPtr: Long): Boolean
}
