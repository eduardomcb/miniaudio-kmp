package io.github.eduardomcb.miniaudio

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform