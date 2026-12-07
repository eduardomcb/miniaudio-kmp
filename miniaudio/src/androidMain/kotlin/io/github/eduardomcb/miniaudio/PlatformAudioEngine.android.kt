package io.github.eduardomcb.miniaudio

internal actual fun createPlatformAudioEngine(): AudioEngine {
    System.loadLibrary("miniaudio_android")
    return AndroidAudioEngine()
}
