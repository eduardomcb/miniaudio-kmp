package io.github.eduardomcb.miniaudio

import io.github.eduardomcb.miniaudio.cinterop.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
public class IosAudioEngine : AudioEngine {
    private var engineHandle: KmpEngineHandle? = null

    init {
        memScoped {
            val outEngine = alloc<KmpEngineHandleVar>()
            val res = kmp_engine_init(outEngine.ptr)
            if (res != 0) {
                val desc = kmp_get_error_description(res)?.toKString() ?: "Unknown error"
                throw AudioException.InitializationException("Failed to init audio engine: $desc (code $res)")
            }
            engineHandle = outEngine.value
        }
    }

    override var masterVolume: Float
        get() {
            val handle = checkNotClosed()
            return kmp_engine_get_master_volume(handle)
        }
        set(value) {
            val handle = checkNotClosed()
            kmp_engine_set_master_volume(handle, value)
        }

    override fun loadSound(filePath: String): Sound {
        val handle = checkNotClosed()
        memScoped {
            val outSound = alloc<KmpSoundHandleVar>()
            val res = kmp_sound_init_from_file(handle, filePath, outSound.ptr)
            if (res != 0) {
                handleSoundError(res, "Could not load sound from file: $filePath")
            }
            return IosSound(outSound.value)
        }
    }

    override fun loadSound(byteArray: ByteArray): Sound {
        val handle = checkNotClosed()
        if (byteArray.isEmpty()) {
            throw AudioException.InvalidFormatException("Byte array must not be empty")
        }
        memScoped {
            val outSound = alloc<KmpSoundHandleVar>()
            val pinned = byteArray.pin()
            try {
                val res = kmp_sound_init_from_memory(handle, pinned.addressOf(0), byteArray.size.toUInt(), outSound.ptr)
                if (res != 0) {
                    handleSoundError(res, "Could not load sound from memory")
                }
                return IosSound(outSound.value)
            } finally {
                pinned.unpin()
            }
        }
    }

    override fun close() {
        engineHandle?.let {
            kmp_engine_uninit(it)
            engineHandle = null
        }
    }

    private fun checkNotClosed(): KmpEngineHandle {
        return engineHandle ?: throw IllegalStateException("AudioEngine is already closed")
    }

    private fun handleSoundError(errorCode: Int, message: String): Nothing {
        val desc = kmp_get_error_description(errorCode)?.toKString() ?: "Unknown"
        val fullMsg = "$message: $desc (code $errorCode)"
        when (errorCode) {
            -7 -> throw AudioException.FileNotFoundException(fullMsg)
            -10, -33 -> throw AudioException.InvalidFormatException(fullMsg)
            else -> throw AudioException.NativeAudioException(errorCode, fullMsg)
        }
    }
}
