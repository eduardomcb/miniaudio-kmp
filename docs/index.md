# miniaudio-kmp

> High-performance Kotlin Multiplatform audio playback and processing engine powered by [miniaudio](https://miniaud.io).

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20iOS%20%7C%20Desktop%20(JVM)-green.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![License](https://img.shields.io/badge/License-MIT--0-blue.svg)](https://opensource.org/licenses/MIT-0)

**miniaudio-kmp** brings low-latency, cross-platform audio capabilities to Kotlin Multiplatform. Under the hood, it harnesses the battle-tested C engine **miniaudio**, wrapping it in an idiomatic, memory-safe Kotlin API.

---

## Key Features

- **Multiplatform by Design**: First-class support for Desktop (Linux, macOS, Windows via JVM/JNI), Android (via NDK/AAudio/OpenSLES), and Apple platforms (iOS/macOS via Kotlin/Native cinterop).
- **Built-in Decoders**: Decode MP3, WAV, and FLAC without any third-party external runtime dependencies.
- **In-Memory & File Loading**: Seamlessly load audio from file system paths or direct memory byte buffers (`ByteArray`).
- **Deterministic Lifecycles**: Clean RAII resource management via Kotlin's `AutoCloseable` and `use { ... }`.
- **Zero UI Dependencies**: The core module is strictly decoupled from UI frameworks, making it ideal for games, CLI tools, server applications, or Compose Multiplatform apps.

---

## Quick Example

```kotlin
import io.github.eduardomcb.miniaudio.AudioEngine

fun main() {
    AudioEngine.create().use { engine ->
        val sound = engine.loadSound("audio/effect.wav")
        sound.use {
            it.volume = 0.8f
            it.pitch = 1.0f
            it.play()
            
            Thread.sleep(it.durationMs)
        }
    }
}
```

---

## Target Platforms

```mermaid
graph TD
    API["miniaudio-kmp (commonMain)"] --> JvmBridge["JNI Bridge (jvmCommon)"]
    API --> NativeBridge["cinterop Bridge (iosMain)"]
    
    JvmBridge --> Desktop["Desktop JVM (Linux / macOS / Windows)"]
    JvmBridge --> Android["Android (AAudio / OpenSLES via NDK)"]
    NativeBridge --> Apple["iOS / macOS (CoreAudio / AudioToolbox)"]
```
