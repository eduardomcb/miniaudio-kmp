#include <jni.h>
#include <stdio.h>
#include <stdlib.h>
#include "../kmp_miniaudio.h"

static void throw_audio_exception(JNIEnv *env, int errorCode, const char* contextMessage) {
    char fullMsg[512];
    const char* desc = kmp_get_error_description(errorCode);
    snprintf(fullMsg, sizeof(fullMsg), "%s: %s (code %d)", contextMessage, desc ? desc : "Unknown error", errorCode);

    if (errorCode == -7) { // MA_DOES_NOT_EXIST
        jclass exClass = (*env)->FindClass(env, "io/github/eduardomcb/miniaudio/AudioException$FileNotFoundException");
        if (exClass != NULL) {
            (*env)->ThrowNew(env, exClass, fullMsg);
            return;
        }
    } else if (errorCode == -10 || errorCode == -33) { // MA_INVALID_FILE or MA_INVALID_DATA
        jclass exClass = (*env)->FindClass(env, "io/github/eduardomcb/miniaudio/AudioException$InvalidFormatException");
        if (exClass != NULL) {
            (*env)->ThrowNew(env, exClass, fullMsg);
            return;
        }
    }

    jclass exClass = (*env)->FindClass(env, "io/github/eduardomcb/miniaudio/AudioException$NativeAudioException");
    if (exClass != NULL) {
        jmethodID init = (*env)->GetMethodID(env, exClass, "<init>", "(ILjava/lang/String;)V");
        if (init != NULL) {
            jstring msgStr = (*env)->NewStringUTF(env, fullMsg);
            jthrowable ex = (jthrowable)(*env)->NewObject(env, exClass, init, (jint)errorCode, msgStr);
            if (ex != NULL) {
                (*env)->Throw(env, ex);
                return;
            }
        }
        (*env)->ThrowNew(env, exClass, fullMsg);
    }
}

static void throw_init_exception(JNIEnv *env, int errorCode, const char* message) {
    char fullMsg[512];
    const char* desc = kmp_get_error_description(errorCode);
    snprintf(fullMsg, sizeof(fullMsg), "%s: %s (code %d)", message, desc ? desc : "Unknown error", errorCode);
    jclass exClass = (*env)->FindClass(env, "io/github/eduardomcb/miniaudio/AudioException$InitializationException");
    if (exClass != NULL) {
        (*env)->ThrowNew(env, exClass, fullMsg);
    }
}

JNIEXPORT jlong JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_engineInit(
    JNIEnv *env, jclass clazz) {
    KmpEngineHandle engine = NULL;
    int res = kmp_engine_init(&engine);
    if (res != 0) {
        throw_init_exception(env, res, "Failed to initialize miniaudio engine");
        return 0;
    }
    return (jlong)(intptr_t)engine;
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_engineUninit(
    JNIEnv *env, jclass clazz, jlong enginePtr) {
    if (enginePtr == 0) return;
    kmp_engine_uninit((KmpEngineHandle)(intptr_t)enginePtr);
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_engineSetMasterVolume(
    JNIEnv *env, jclass clazz, jlong enginePtr, jfloat volume) {
    if (enginePtr == 0) return;
    kmp_engine_set_master_volume((KmpEngineHandle)(intptr_t)enginePtr, (float)volume);
}

JNIEXPORT jfloat JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_engineGetMasterVolume(
    JNIEnv *env, jclass clazz, jlong enginePtr) {
    if (enginePtr == 0) return 1.0f;
    return (jfloat)kmp_engine_get_master_volume((KmpEngineHandle)(intptr_t)enginePtr);
}

JNIEXPORT jlong JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundInitFromFile(
    JNIEnv *env, jclass clazz, jlong enginePtr, jstring filePath) {
    if (enginePtr == 0 || filePath == NULL) {
        throw_audio_exception(env, -2, "Invalid engine pointer or file path");
        return 0;
    }
    const char *cPath = (*env)->GetStringUTFChars(env, filePath, NULL);
    if (cPath == NULL) {
        throw_audio_exception(env, -2, "Failed to get file path string");
        return 0;
    }

    KmpSoundHandle sound = NULL;
    int res = kmp_sound_init_from_file((KmpEngineHandle)(intptr_t)enginePtr, cPath, &sound);
    (*env)->ReleaseStringUTFChars(env, filePath, cPath);

    if (res != 0) {
        throw_audio_exception(env, res, "Failed to load sound from file");
        return 0;
    }
    return (jlong)(intptr_t)sound;
}

JNIEXPORT jlong JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundInitFromMemory(
    JNIEnv *env, jclass clazz, jlong enginePtr, jbyteArray data, jint length) {
    if (enginePtr == 0 || data == NULL || length <= 0) {
        throw_audio_exception(env, -2, "Invalid engine pointer or byte buffer");
        return 0;
    }

    jbyte *bytes = (*env)->GetByteArrayElements(env, data, NULL);
    if (bytes == NULL) {
        throw_audio_exception(env, -2, "Failed to access byte array");
        return 0;
    }

    KmpSoundHandle sound = NULL;
    int res = kmp_sound_init_from_memory((KmpEngineHandle)(intptr_t)enginePtr, bytes, (uint32_t)length, &sound);
    (*env)->ReleaseByteArrayElements(env, data, bytes, JNI_ABORT);

    if (res != 0) {
        throw_audio_exception(env, res, "Failed to load sound from memory");
        return 0;
    }
    return (jlong)(intptr_t)sound;
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundUninit(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return;
    kmp_sound_uninit((KmpSoundHandle)(intptr_t)soundPtr);
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundPlay(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return;
    int res = kmp_sound_play((KmpSoundHandle)(intptr_t)soundPtr);
    if (res != 0) {
        throw_audio_exception(env, res, "Failed to play sound");
    }
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundPause(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return;
    int res = kmp_sound_pause((KmpSoundHandle)(intptr_t)soundPtr);
    if (res != 0) {
        throw_audio_exception(env, res, "Failed to pause sound");
    }
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundStop(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return;
    int res = kmp_sound_stop((KmpSoundHandle)(intptr_t)soundPtr);
    if (res != 0) {
        throw_audio_exception(env, res, "Failed to stop sound");
    }
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundSeekTo(
    JNIEnv *env, jclass clazz, jlong soundPtr, jlong positionMs) {
    if (soundPtr == 0) return;
    int res = kmp_sound_seek_to((KmpSoundHandle)(intptr_t)soundPtr, (int64_t)positionMs);
    if (res != 0) {
        throw_audio_exception(env, res, "Failed to seek sound");
    }
}

JNIEXPORT jlong JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundGetDurationMs(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return 0;
    return (jlong)kmp_sound_get_duration_ms((KmpSoundHandle)(intptr_t)soundPtr);
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundSetVolume(
    JNIEnv *env, jclass clazz, jlong soundPtr, jfloat vol) {
    if (soundPtr == 0) return;
    kmp_sound_set_volume((KmpSoundHandle)(intptr_t)soundPtr, (float)vol);
}

JNIEXPORT jfloat JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundGetVolume(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return 0.0f;
    return (jfloat)kmp_sound_get_volume((KmpSoundHandle)(intptr_t)soundPtr);
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundSetPitch(
    JNIEnv *env, jclass clazz, jlong soundPtr, jfloat pitch) {
    if (soundPtr == 0) return;
    kmp_sound_set_pitch((KmpSoundHandle)(intptr_t)soundPtr, (float)pitch);
}

JNIEXPORT jfloat JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundGetPitch(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return 1.0f;
    return (jfloat)kmp_sound_get_pitch((KmpSoundHandle)(intptr_t)soundPtr);
}

JNIEXPORT void JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundSetLooping(
    JNIEnv *env, jclass clazz, jlong soundPtr, jboolean isLooping) {
    if (soundPtr == 0) return;
    kmp_sound_set_looping((KmpSoundHandle)(intptr_t)soundPtr, isLooping ? 1 : 0);
}

JNIEXPORT jboolean JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundIsLooping(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return JNI_FALSE;
    return kmp_sound_is_looping((KmpSoundHandle)(intptr_t)soundPtr) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL Java_io_github_eduardomcb_miniaudio_internal_NativeAudioBridge_soundIsPlaying(
    JNIEnv *env, jclass clazz, jlong soundPtr) {
    if (soundPtr == 0) return JNI_FALSE;
    return kmp_sound_is_playing((KmpSoundHandle)(intptr_t)soundPtr) ? JNI_TRUE : JNI_FALSE;
}
