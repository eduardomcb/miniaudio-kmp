#ifndef KMP_MINIAUDIO_H
#define KMP_MINIAUDIO_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef void* KmpEngineHandle;
typedef void* KmpSoundHandle;

int kmp_engine_init(KmpEngineHandle* outEngine);
void kmp_engine_uninit(KmpEngineHandle engine);
void kmp_engine_set_master_volume(KmpEngineHandle engine, float volume);
float kmp_engine_get_master_volume(KmpEngineHandle engine);

int kmp_sound_init_from_file(KmpEngineHandle engine, const char* filePath, KmpSoundHandle* outSound);
int kmp_sound_init_from_memory(KmpEngineHandle engine, const void* data, uint32_t size, KmpSoundHandle* outSound);
void kmp_sound_uninit(KmpSoundHandle sound);

int kmp_sound_play(KmpSoundHandle sound);
int kmp_sound_pause(KmpSoundHandle sound);
int kmp_sound_stop(KmpSoundHandle sound);
int kmp_sound_seek_to(KmpSoundHandle sound, int64_t positionMs);
int64_t kmp_sound_get_duration_ms(KmpSoundHandle sound);

void kmp_sound_set_volume(KmpSoundHandle sound, float volume);
float kmp_sound_get_volume(KmpSoundHandle sound);
void kmp_sound_set_pitch(KmpSoundHandle sound, float pitch);
float kmp_sound_get_pitch(KmpSoundHandle sound);
void kmp_sound_set_looping(KmpSoundHandle sound, int isLooping);
int kmp_sound_is_looping(KmpSoundHandle sound);
int kmp_sound_is_playing(KmpSoundHandle sound);

const char* kmp_get_error_description(int errorCode);

#ifdef __cplusplus
}
#endif

#endif // KMP_MINIAUDIO_H
