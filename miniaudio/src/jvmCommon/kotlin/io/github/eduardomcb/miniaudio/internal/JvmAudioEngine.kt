package io.github.eduardomcb.miniaudio.internal

import io.github.eduardomcb.miniaudio.AudioEngine
import io.github.eduardomcb.miniaudio.AudioException
import io.github.eduardomcb.miniaudio.Sound

public open class JvmAudioEngine(
    private var enginePtr: Long = 0L
) : AudioEngine {

    init {
        if (enginePtr == 0L) {
            enginePtr = NativeAudioBridge.engineInit()
            if (enginePtr == 0L) {
                throw AudioException.InitializationException("Failed to initialize native audio engine")
            }
        }
    }

    override var masterVolume: Float
        get() {
            checkNotClosed()
            return NativeAudioBridge.engineGetMasterVolume(enginePtr)
        }
        set(value) {
            checkNotClosed()
            NativeAudioBridge.engineSetMasterVolume(enginePtr, value)
        }

    override fun loadSound(filePath: String): Sound {
        checkNotClosed()
        val soundPtr = NativeAudioBridge.soundInitFromFile(enginePtr, filePath)
        if (soundPtr == 0L) {
            throw AudioException.FileNotFoundException("Could not load sound from file: $filePath")
        }
        return JvmSound(soundPtr)
    }

    override fun loadSound(byteArray: ByteArray): Sound {
        checkNotClosed()
        if (byteArray.isEmpty()) {
            throw AudioException.InvalidFormatException("Byte array must not be empty")
        }
        val soundPtr = NativeAudioBridge.soundInitFromMemory(enginePtr, byteArray, byteArray.size)
        if (soundPtr == 0L) {
            throw AudioException.InvalidFormatException("Could not load sound from memory buffer")
        }
        return JvmSound(soundPtr)
    }

    override fun close() {
        if (enginePtr != 0L) {
            NativeAudioBridge.engineUninit(enginePtr)
            enginePtr = 0L
        }
    }

    private fun checkNotClosed() {
        if (enginePtr == 0L) {
            throw IllegalStateException("AudioEngine is already closed")
        }
    }
}

public open class JvmSound(
    private var soundPtr: Long
) : Sound {

    override var volume: Float
        get() {
            checkNotClosed()
            return NativeAudioBridge.soundGetVolume(soundPtr)
        }
        set(value) {
            checkNotClosed()
            NativeAudioBridge.soundSetVolume(soundPtr, value)
        }

    override var pitch: Float
        get() {
            checkNotClosed()
            return NativeAudioBridge.soundGetPitch(soundPtr)
        }
        set(value) {
            checkNotClosed()
            NativeAudioBridge.soundSetPitch(soundPtr, value)
        }

    override var isLooping: Boolean
        get() {
            checkNotClosed()
            return NativeAudioBridge.soundIsLooping(soundPtr)
        }
        set(value) {
            checkNotClosed()
            NativeAudioBridge.soundSetLooping(soundPtr, value)
        }

    override val isPlaying: Boolean
        get() {
            if (soundPtr == 0L) return false
            return NativeAudioBridge.soundIsPlaying(soundPtr)
        }

    override fun play() {
        checkNotClosed()
        NativeAudioBridge.soundPlay(soundPtr)
    }

    override fun pause() {
        checkNotClosed()
        NativeAudioBridge.soundPause(soundPtr)
    }

    override fun stop() {
        checkNotClosed()
        NativeAudioBridge.soundStop(soundPtr)
    }

    override fun seekTo(positionMs: Long) {
        checkNotClosed()
        NativeAudioBridge.soundSeekTo(soundPtr, positionMs)
    }

    override val durationMs: Long
        get() {
            checkNotClosed()
            return NativeAudioBridge.soundGetDurationMs(soundPtr)
        }

    override fun close() {
        if (soundPtr != 0L) {
            NativeAudioBridge.soundUninit(soundPtr)
            soundPtr = 0L
        }
    }

    private fun checkNotClosed() {
        if (soundPtr == 0L) {
            throw IllegalStateException("Sound is already closed")
        }
    }
}
