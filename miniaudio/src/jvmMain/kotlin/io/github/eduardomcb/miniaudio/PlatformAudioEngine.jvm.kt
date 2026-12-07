package io.github.eduardomcb.miniaudio

import io.github.eduardomcb.miniaudio.internal.NativeLoader

internal actual fun createPlatformAudioEngine(): AudioEngine {
    NativeLoader.load()
    return DesktopAudioEngine()
}
