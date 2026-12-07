package io.github.eduardomcb.miniaudio

import io.github.eduardomcb.miniaudio.internal.JvmAudioEngine

public class AndroidAudioEngine : JvmAudioEngine() {
    init {
        // Ensure library is loaded
    }

    public companion object {
        init {
            System.loadLibrary("miniaudio_android")
        }
    }
}

public typealias AndroidSound = io.github.eduardomcb.miniaudio.internal.JvmSound
