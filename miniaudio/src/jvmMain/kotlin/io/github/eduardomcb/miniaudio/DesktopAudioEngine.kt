package io.github.eduardomcb.miniaudio

import io.github.eduardomcb.miniaudio.internal.JvmAudioEngine
import io.github.eduardomcb.miniaudio.internal.NativeLoader

public class DesktopAudioEngine : JvmAudioEngine() {
    init {
        // Ensure native library is loaded
    }

    public companion object {
        init {
            NativeLoader.load()
        }
    }
}

public typealias DesktopSound = io.github.eduardomcb.miniaudio.internal.JvmSound
