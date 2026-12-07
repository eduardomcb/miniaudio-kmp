# AudioEngine API Reference

The `AudioEngine` is the root controller for audio output and sound resource allocation.

```kotlin
package io.github.eduardomcb.miniaudio

public interface AudioEngine : AutoCloseable
```

---

## Creation

```kotlin
val engine = AudioEngine.create()
```

Creates a new platform-specific `AudioEngine` instance (Desktop Jvm, Android, or iOS).

---

## Properties

### `masterVolume: Float`
Controls the global output volume across all sounds playing through this engine.
- **Range**: `0.0f` (muted) to `1.0f` (100% volume). Values above `1.0f` can be used for extra software gain.
- **Default**: `1.0f`

---

## Methods

### `loadSound(filePath: String): Sound`
Loads and decodes an audio file from a local filesystem path.
- **Throws**:
  - `AudioException.FileNotFoundException` if the file does not exist.
  - `AudioException.InvalidFormatException` if the file is not a supported or valid audio stream (WAV, MP3, FLAC).
  - `AudioException.NativeAudioException` on any native engine error.

### `loadSound(byteArray: ByteArray): Sound`
Loads and decodes an audio file directly from an in-memory byte buffer (e.g., loaded from resources, synthesized in memory, or fetched over the network).
- **Throws**:
  - `AudioException.InvalidFormatException` if the buffer is empty or corrupted.
  - `AudioException.NativeAudioException` on any native engine error.

### `close()`
Gracefully halts audio playback and frees all native engine resources.
