# Sound API Reference

The `Sound` interface represents a loaded audio instance ready for playback and manipulation.

```kotlin
package io.github.eduardomcb.miniaudio

public interface Sound : AutoCloseable
```

---

## Properties

### `volume: Float`
Local volume of this sound instance.
- **Range**: `0.0f` to `1.0f` (values above `1.0f` apply digital gain).
- **Default**: `1.0f`

### `pitch: Float`
Pitch and playback rate multiplier.
- **1.0f**: Normal pitch and speed.
- **2.0f**: Double speed (octave up).
- **0.5f**: Half speed (octave down).

### `isLooping: Boolean`
When `true`, the sound will automatically restart from the beginning when it reaches the end.

### `isPlaying: Boolean` *(read-only)*
Returns `true` if the sound is actively playing audio frames through the device.

### `durationMs: Long` *(read-only)*
Total duration of the audio stream in milliseconds.

---

## Methods

### `play()`
Starts or resumes sound playback from the current cursor position.

### `pause()`
Pauses playback, retaining the current cursor position.

### `stop()`
Stops playback and rewinds the cursor to the beginning (0ms).

### `seekTo(positionMs: Long)`
Moves the playback cursor to the specified position in milliseconds. Clamped to `0..durationMs`.

### `close()`
Unloads the sound and releases its allocated native memory.
