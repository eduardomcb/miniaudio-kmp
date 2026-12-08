plugins {
    alias(libs.plugins.androidLibrary)
}

android {
    namespace = "io.github.eduardomcb.miniaudio.androidnative"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }

        externalNativeBuild {
            cmake {
                cppFlags += "-std=c99"
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("../miniaudio/native/jni/CMakeLists.txt")
        }
    }
}
