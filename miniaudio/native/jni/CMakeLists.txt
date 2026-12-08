cmake_minimum_required(VERSION 3.16)
project(miniaudio C)

set(CMAKE_C_STANDARD 99)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

if (ANDROID)
    add_library(miniaudio_android SHARED
        ../miniaudio.c
        ../kmp_miniaudio.c
        miniaudio_jni.c
    )

    find_library(log-lib log)
    find_library(aaudio-lib aaudio)
    find_library(opensles-lib OpenSLES)

    target_link_libraries(miniaudio_android
        ${log-lib}
    )

    if (aaudio-lib)
        target_link_libraries(miniaudio_android ${aaudio-lib})
    endif()

    if (opensles-lib)
        target_link_libraries(miniaudio_android ${opensles-lib})
    endif()

    target_include_directories(miniaudio_android PRIVATE
        ..
        .
    )
else()
    find_package(JNI REQUIRED)

    add_library(miniaudio_desktop SHARED
        ../miniaudio.c
        ../kmp_miniaudio.c
        miniaudio_jni.c
    )

    target_include_directories(miniaudio_desktop PRIVATE
        ..
        .
        ${JNI_INCLUDE_DIRS}
    )

    if (APPLE)
        find_library(COREAUDIO_LIB CoreAudio)
        find_library(AUDIOTOOLBOX_LIB AudioToolbox)
        find_library(AVFOUNDATION_LIB AVFoundation)
        target_link_libraries(miniaudio_desktop PRIVATE
            ${COREAUDIO_LIB}
            ${AUDIOTOOLBOX_LIB}
            ${AVFOUNDATION_LIB}
            pthread
        )
    elseif (UNIX)
        target_link_libraries(miniaudio_desktop PRIVATE
            m
            pthread
            dl
        )
    elseif (WIN32)
        # Windows default linking
    endif()
endif()
