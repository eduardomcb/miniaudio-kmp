import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    `maven-publish`
}

group = "io.github.eduardomcb.miniaudio"
version = "0.1.0"

val osName = System.getProperty("os.name").lowercase()
val osArch = System.getProperty("os.arch").lowercase()

val (platformDir, libName) = when {
    osName.contains("linux") -> "linux-x64" to "libminiaudio_desktop.so"
    osName.contains("mac") || osName.contains("darwin") -> {
        val arch = if (osArch.contains("aarch64") || osArch.contains("arm")) "macos-arm64" else "macos-x64"
        arch to "libminiaudio_desktop.dylib"
    }
    osName.contains("win") -> "windows-x64" to "miniaudio_desktop.dll"
    else -> "linux-x64" to "libminiaudio_desktop.so"
}

val nativeBuildDir = layout.buildDirectory.dir("cmake_desktop")
val generatedNativesDir = layout.buildDirectory.dir("generated/natives/resources")

kotlin {
    jvm()

    android {
        namespace = "io.github.eduardomcb.miniaudio"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.compilations.getByName("main") {
            cinterops {
                val miniaudio by creating {
                    definitionFile.set(file("src/iosMain/cinterop/miniaudio.def"))
                    includeDirs(file("native"))
                }
            }
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        val jvmCommon by creating {
            dependsOn(commonMain)
        }

        val jvmMain by getting {
            dependsOn(jvmCommon)
            resources.srcDir(generatedNativesDir)
        }

        val androidMain by getting {
            dependsOn(jvmCommon)
            dependencies {
                implementation(project(":miniaudioAndroidNative"))
            }
        }

        val androidDeviceTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.androidx.testRunner)
                implementation(libs.androidx.testExt.junit)
            }
        }

        val jvmTest by getting {
            dependencies {
                implementation(libs.kotlin.testJunit)
            }
        }
    }
}

val cmakeConfigure by tasks.registering(Exec::class) {
    val buildDir = nativeBuildDir.get().asFile
    val cmakeSource = projectDir.resolve("native/jni")

    inputs.file(cmakeSource.resolve("CMakeLists.txt"))
    outputs.file(buildDir.resolve("CMakeCache.txt"))

    doFirst {
        buildDir.mkdirs()
    }

    commandLine("cmake", "-B", buildDir.absolutePath, "-S", cmakeSource.absolutePath, "-DCMAKE_BUILD_TYPE=Release")
}

val cmakeBuild by tasks.registering(Exec::class) {
    dependsOn(cmakeConfigure)
    val buildDir = nativeBuildDir.get().asFile

    inputs.dir(projectDir.resolve("native"))
    outputs.file(buildDir.resolve(libName))

    commandLine("cmake", "--build", buildDir.absolutePath, "--config", "Release")
}

val packageNativeDesktop by tasks.registering(Copy::class) {
    dependsOn(cmakeBuild)
    val outDir = generatedNativesDir.map { it.dir("natives/$platformDir") }

    from(nativeBuildDir) {
        include(libName)
        include("Release/$libName")
        eachFile {
            path = name
        }
    }
    into(outDir)
}

tasks.named("jvmProcessResources").configure {
    dependsOn(packageNativeDesktop)
}

publishing {
    publications.withType<MavenPublication> {
        pom {
            name.set("miniaudio-kmp")
            description.set("Kotlin Multiplatform audio playback library powered by miniaudio")
            url.set("https://github.com/eduardomcb/miniaudio-kmp")
            licenses {
                license {
                    name.set("MIT-0")
                    url.set("https://opensource.org/licenses/MIT-0")
                }
            }
            developers {
                developer {
                    id.set("eduardomcb")
                    name.set("Eduardo Mateus Costa Barros")
                }
            }
            scm {
                connection.set("scm:git:git://github.com/eduardomcb/miniaudio-kmp.git")
                developerConnection.set("scm:git:ssh://github.com:eduardomcb/miniaudio-kmp.git")
                url.set("https://github.com/eduardomcb/miniaudio-kmp")
            }
        }
    }
}
