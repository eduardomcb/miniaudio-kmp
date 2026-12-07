#include "kmp_miniaudio.h"
#include "miniaudio.h"
#include <stdlib.h>
#include <string.h>

typedef struct {
    ma_sound sound;
    ma_decoder* pDecoder;
    void* pMemoryData;
} KmpSoundInternal;

int kmp_engine_init(KmpEngineHandle* outEngine) {
    if (outEngine == NULL) {
        return MA_INVALID_ARGS;
    }
    ma_engine* engine = (ma_engine*)calloc(1, sizeof(ma_engine));
    if (engine == NULL) {
        return MA_OUT_OF_MEMORY;
    }
    ma_result result = ma_engine_init(NULL, engine);
    if (result != MA_SUCCESS) {
        free(engine);
        *outEngine = NULL;
        return (int)result;
    }
    *outEngine = (KmpEngineHandle)engine;
    return MA_SUCCESS;
}

void kmp_engine_uninit(KmpEngineHandle engine) {
    if (engine == NULL) return;
    ma_engine* pEngine = (ma_engine*)engine;
    ma_engine_uninit(pEngine);
    free(pEngine);
}

void kmp_engine_set_master_volume(KmpEngineHandle engine, float volume) {
    if (engine == NULL) return;
    ma_engine_set_volume((ma_engine*)engine, volume);
}

float kmp_engine_get_master_volume(KmpEngineHandle engine) {
    if (engine == NULL) return 1.0f;
    return ma_engine_get_volume((ma_engine*)engine);
}

int kmp_sound_init_from_file(KmpEngineHandle engine, const char* filePath, KmpSoundHandle* outSound) {
    if (engine == NULL || filePath == NULL || outSound == NULL) {
        return MA_INVALID_ARGS;
    }
    KmpSoundInternal* pSound = (KmpSoundInternal*)calloc(1, sizeof(KmpSoundInternal));
    if (pSound == NULL) {
        return MA_OUT_OF_MEMORY;
    }
    ma_result result = ma_sound_init_from_file((ma_engine*)engine, filePath, 0, NULL, NULL, &pSound->sound);
    if (result != MA_SUCCESS) {
        free(pSound);
        *outSound = NULL;
        return (int)result;
    }
    *outSound = (KmpSoundHandle)pSound;
    return MA_SUCCESS;
}

int kmp_sound_init_from_memory(KmpEngineHandle engine, const void* data, uint32_t size, KmpSoundHandle* outSound) {
    if (engine == NULL || data == NULL || size == 0 || outSound == NULL) {
        return MA_INVALID_ARGS;
    }
    KmpSoundInternal* pSound = (KmpSoundInternal*)calloc(1, sizeof(KmpSoundInternal));
    if (pSound == NULL) {
        return MA_OUT_OF_MEMORY;
    }
    pSound->pMemoryData = malloc(size);
    if (pSound->pMemoryData == NULL) {
        free(pSound);
        return MA_OUT_OF_MEMORY;
    }
    memcpy(pSound->pMemoryData, data, size);

    pSound->pDecoder = (ma_decoder*)malloc(sizeof(ma_decoder));
    if (pSound->pDecoder == NULL) {
        free(pSound->pMemoryData);
        free(pSound);
        return MA_OUT_OF_MEMORY;
    }

    ma_result result = ma_decoder_init_memory(pSound->pMemoryData, size, NULL, pSound->pDecoder);
    if (result != MA_SUCCESS) {
        free(pSound->pDecoder);
        free(pSound->pMemoryData);
        free(pSound);
        *outSound = NULL;
        return (int)result;
    }

    result = ma_sound_init_from_data_source((ma_engine*)engine, pSound->pDecoder, 0, NULL, &pSound->sound);
    if (result != MA_SUCCESS) {
        ma_decoder_uninit(pSound->pDecoder);
        free(pSound->pDecoder);
        free(pSound->pMemoryData);
        free(pSound);
        *outSound = NULL;
        return (int)result;
    }

    *outSound = (KmpSoundHandle)pSound;
    return MA_SUCCESS;
}

void kmp_sound_uninit(KmpSoundHandle sound) {
    if (sound == NULL) return;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    ma_sound_uninit(&pSound->sound);
    if (pSound->pDecoder != NULL) {
        ma_decoder_uninit(pSound->pDecoder);
        free(pSound->pDecoder);
        pSound->pDecoder = NULL;
    }
    if (pSound->pMemoryData != NULL) {
        free(pSound->pMemoryData);
        pSound->pMemoryData = NULL;
    }
    free(pSound);
}

int kmp_sound_play(KmpSoundHandle sound) {
    if (sound == NULL) return MA_INVALID_ARGS;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return (int)ma_sound_start(&pSound->sound);
}

int kmp_sound_pause(KmpSoundHandle sound) {
    if (sound == NULL) return MA_INVALID_ARGS;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return (int)ma_sound_stop(&pSound->sound);
}

int kmp_sound_stop(KmpSoundHandle sound) {
    if (sound == NULL) return MA_INVALID_ARGS;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    ma_result res = ma_sound_stop(&pSound->sound);
    if (res != MA_SUCCESS) return (int)res;
    return (int)ma_sound_seek_to_pcm_frame(&pSound->sound, 0);
}

int kmp_sound_seek_to(KmpSoundHandle sound, int64_t positionMs) {
    if (sound == NULL) return MA_INVALID_ARGS;
    if (positionMs < 0) positionMs = 0;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    float seconds = (float)positionMs / 1000.0f;
    return (int)ma_sound_seek_to_second(&pSound->sound, seconds);
}

int64_t kmp_sound_get_duration_ms(KmpSoundHandle sound) {
    if (sound == NULL) return 0;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    float seconds = 0.0f;
    ma_result res = ma_sound_get_length_in_seconds(&pSound->sound, &seconds);
    if (res != MA_SUCCESS) return 0;
    return (int64_t)(seconds * 1000.0f);
}

void kmp_sound_set_volume(KmpSoundHandle sound, float volume) {
    if (sound == NULL) return;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    ma_sound_set_volume(&pSound->sound, volume);
}

float kmp_sound_get_volume(KmpSoundHandle sound) {
    if (sound == NULL) return 0.0f;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return ma_sound_get_volume(&pSound->sound);
}

void kmp_sound_set_pitch(KmpSoundHandle sound, float pitch) {
    if (sound == NULL) return;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    ma_sound_set_pitch(&pSound->sound, pitch);
}

float kmp_sound_get_pitch(KmpSoundHandle sound) {
    if (sound == NULL) return 1.0f;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return ma_sound_get_pitch(&pSound->sound);
}

void kmp_sound_set_looping(KmpSoundHandle sound, int isLooping) {
    if (sound == NULL) return;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    ma_sound_set_looping(&pSound->sound, isLooping ? MA_TRUE : MA_FALSE);
}

int kmp_sound_is_looping(KmpSoundHandle sound) {
    if (sound == NULL) return 0;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return ma_sound_is_looping(&pSound->sound) ? 1 : 0;
}

int kmp_sound_is_playing(KmpSoundHandle sound) {
    if (sound == NULL) return 0;
    KmpSoundInternal* pSound = (KmpSoundInternal*)sound;
    return ma_sound_is_playing(&pSound->sound) ? 1 : 0;
}

const char* kmp_get_error_description(int errorCode) {
    return ma_result_description((ma_result)errorCode);
}
