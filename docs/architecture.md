# Architecture & Internals

**miniaudio-kmp** follows a layered architectural approach to provide zero-cost native audio performance while offering a clean, idiomatic Kotlin API.

---

## High-Level Architecture

```mermaid
graph TD
    subgraph Kotlin Layer
        CommonAPI["AudioEngine / Sound (commonMain)"]
        JvmBridge["JvmAudioEngine (jvmCommon)"]
        IosBridge["IosAudioEngine (iosMain)"]
    end

    subgraph Native Interop Layer
        JNI["miniaudio_jni.c (JNI Bindings)"]
        CInterop["miniaudio.def (cinterop)"]
    end

    subgraph C Core Layer
        KmpFacade["kmp_miniaudio.c / .h (C Facade)"]
        MiniAudio["miniaudio.h (David Reid's C Engine)"]
    end

    CommonAPI -->|JVM / Android| JvmBridge
    CommonAPI -->|iOS / macOS| IosBridge
    JvmBridge --> JNI
    IosBridge --> CInterop
    JNI --> KmpFacade
    CInterop --> KmpFacade
    KmpFacade --> MiniAudio
```

---

## 1. Layer Breakdown

### Layer 0: The Core Engine (`miniaudio.h`)
- Single-header C audio library that directly interfaces with OS-level audio servers:
  - **Linux**: ALSA, PulseAudio, JACK
  - **macOS / iOS**: CoreAudio, AudioToolbox
  - **Windows**: WASAPI, DirectSound
  - **Android**: AAudio, OpenSLES

### Layer 1: The Opaque C Facade (`kmp_miniaudio.h` & `.c`)
- Instead of exposing the entire complex `miniaudio.h` header with thousands of macros, custom structs, and types to JNI or `cinterop`, we define an opaque C bridge:
  ```c
  typedef void* KmpEngineHandle;
  typedef void* KmpSoundHandle;

  int kmp_engine_init(KmpEngineHandle* outEngine);
  void kmp_engine_uninit(KmpEngineHandle engine);
  int kmp_sound_init_from_file(KmpEngineHandle engine, const char* filePath, KmpSoundHandle* outSound);
  ```
- This ensures ABI stability, fast compilation times, and clean boundary separation.

### Layer 2: Platform Bindings (`internal`)
- **JVM / Android**: Uses `miniaudio_jni.c` to bind `NativeAudioBridge` to the C functions.
- **iOS / macOS**: Uses Kotlin/Native `cinterop` with `miniaudio.def` to generate type-safe Kotlin stubs.

### Layer 3: Common Kotlin API (`commonMain`)
- Exposes `AudioEngine` and `Sound` interfaces.
- Implements `AutoCloseable` to prevent native memory leaks.
- Translates native error codes into idiomatic `AudioException` hierarchies.

---

## 2. Memory Safety & Lifecycles

Because audio buffers and decoder state are allocated in native heap memory outside the garbage collector, deterministic destruction is required:

- Every `AudioEngine` and `Sound` instance implements `AutoCloseable`.
- Calling `.close()` immediately triggers `kmp_sound_uninit` or `kmp_engine_uninit`.
- Calling operations on an already-closed engine or sound throws `IllegalStateException`.
