package io.github.eduardomcb.miniaudio

import io.github.eduardomcb.miniaudio.cinterop.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
public class IosSound internal constructor(
    private var soundHandle: KmpSoundHandle?
) : Sound {

    override var volume: Float
        get() {
            val handle = checkNotClosed()
            return kmp_sound_get_volume(handle)
        }
        set(value) {
            val handle = checkNotClosed()
            kmp_sound_set_volume(handle, value)
        }

    override var pitch: Float
        get() {
            val handle = checkNotClosed()
            return kmp_sound_get_pitch(handle)
        }
        set(value) {
            val handle = checkNotClosed()
            kmp_sound_set_pitch(handle, value)
        }

    override var isLooping: Boolean
        get() {
            val handle = checkNotClosed()
            return kmp_sound_is_looping(handle) != 0
        }
        set(value) {
            val handle = checkNotClosed()
            kmp_sound_set_looping(handle, if (value) 1 else 0)
        }

    override val isPlaying: Boolean
        get() {
            val handle = soundHandle ?: return false
            return kmp_sound_is_playing(handle) != 0
        }

    override fun play() {
        val handle = checkNotClosed()
        val res = kmp_sound_play(handle)
        if (res != 0) checkError(res, "Failed to play sound")
    }

    override fun pause() {
        val handle = checkNotClosed()
        val res = kmp_sound_pause(handle)
        if (res != 0) checkError(res, "Failed to pause sound")
    }

    override fun stop() {
        val handle = checkNotClosed()
        val res = kmp_sound_stop(handle)
        if (res != 0) checkError(res, "Failed to stop sound")
    }

    override fun seekTo(positionMs: Long) {
        val handle = checkNotClosed()
        val res = kmp_sound_seek_to(handle, positionMs)
        if (res != 0) checkError(res, "Failed to seek sound")
    }

    override val durationMs: Long
        get() {
            val handle = checkNotClosed()
            return kmp_sound_get_duration_ms(handle)
        }

    override fun close() {
        soundHandle?.let {
            kmp_sound_uninit(it)
            soundHandle = null
        }
    }

    private fun checkNotClosed(): KmpSoundHandle {
        return soundHandle ?: throw IllegalStateException("Sound is already closed")
    }

    private fun checkError(errorCode: Int, message: String) {
        val desc = kmp_get_error_description(errorCode)?.toKString() ?: "Unknown"
        throw AudioException.NativeAudioException(errorCode, "$message: $desc (code $errorCode)")
    }
}
