package io.github.eduardomcb.miniaudio

internal actual fun createPlatformAudioEngine(): AudioEngine = IosAudioEngine()
