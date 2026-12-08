# Getting Started

This guide walks you through setting up and using **miniaudio-kmp** in your Kotlin Multiplatform project.

---

## 1. Installation

Add the dependency to your shared module's `build.gradle.kts`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.eduardomcb.miniaudio:miniaudio:0.1.0")
        }
    }
}
```

---

## 2. Platform Prerequisites

### Desktop (Linux, macOS, Windows)
- The desktop runtime automatically extracts and loads the embedded pre-compiled C library (`libminiaudio_desktop.so`, `libminiaudio_desktop.dylib`, or `miniaudio_desktop.dll`) on demand at runtime. No external system packages are needed.

### Android
- Minimum SDK: **24** (Android 7.0+)
- Target SDK: **37**
- The Android native artifact currently includes **arm64-v8a** and **x86_64**.
- The library uses AAudio by default on modern devices, falling back to OpenSLES when AAudio is unavailable.
- `AudioEngine.create()` requires the Android native library to be packaged in the consuming APK/AAB; the included Android Gradle setup handles this transitively.

### iOS
- Minimum iOS Version: **13.0+**
- Integrates directly with Apple's `CoreAudio`, `AudioToolbox`, and `AVFoundation` frameworks via Kotlin/Native cinterop.

---

## 3. Basic Usage

### Initializing the Audio Engine

The `AudioEngine` is the root audio device controller. It is recommended to manage it within an `AutoCloseable` lifecycle or application scope:

```kotlin
import io.github.eduardomcb.miniaudio.AudioEngine

val engine = AudioEngine.create()
try {
    engine.masterVolume = 0.85f
    // load and play sounds...
} finally {
    engine.close()
}
```

Or idiomatically with Kotlin's `use`:

```kotlin
AudioEngine.create().use { engine ->
    engine.masterVolume = 0.85f
    // Your audio code here
}
```

---

### Loading and Playing Sound

#### From Local File System
```kotlin
val sound = engine.loadSound("path/to/soundtrack.mp3")
sound.use {
    it.volume = 1.0f
    it.isLooping = true
    it.play()
    
    // Check status
    if (it.isPlaying) {
        println("Duration: ${it.durationMs}ms")
    }
}
```

#### From In-Memory ByteArray (Decoded on the fly)
```kotlin
val audioBytes: ByteArray = fetchAudioOverNetworkOrResource()
val sound = engine.loadSound(audioBytes)

sound.volume = 0.7f
sound.pitch = 1.2f // 1.2x playback speed
sound.play()
```

---

## 4. Error Handling

All runtime engine and decoding errors are mapped into strongly-typed exceptions inheriting from `AudioException`:

```kotlin
import io.github.eduardomcb.miniaudio.AudioException

try {
    val sound = engine.loadSound("corrupt_or_missing.flac")
} catch (e: AudioException.FileNotFoundException) {
    println("File was not found: ${e.message}")
} catch (e: AudioException.InvalidFormatException) {
    println("Corrupt or unsupported audio format: ${e.message}")
} catch (e: AudioException.NativeAudioException) {
    println("Native error code: ${e.errorCode}")
}
```
