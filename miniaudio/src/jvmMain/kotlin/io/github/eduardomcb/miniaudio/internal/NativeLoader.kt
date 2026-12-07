package io.github.eduardomcb.miniaudio.internal

import java.io.File
import java.io.FileOutputStream

internal object NativeLoader {
    private var isLoaded = false

    @Synchronized
    fun load() {
        if (isLoaded) return

        val osName = System.getProperty("os.name").lowercase()
        val osArch = System.getProperty("os.arch").lowercase()

        val (platformPath, libPrefix, libSuffix) = when {
            osName.contains("linux") -> Triple("linux-x64", "lib", ".so")
            osName.contains("mac") || osName.contains("darwin") -> {
                val arch = if (osArch.contains("aarch64") || osArch.contains("arm")) "macos-arm64" else "macos-x64"
                Triple(arch, "lib", ".dylib")
            }
            osName.contains("win") -> Triple("windows-x64", "", ".dll")
            else -> Triple("linux-x64", "lib", ".so")
        }

        val resourcePath = "/natives/$platformPath/${libPrefix}miniaudio_desktop$libSuffix"
        val resourceStream = NativeLoader::class.java.getResourceAsStream(resourcePath)

        if (resourceStream != null) {
            val tempFile = File.createTempFile("miniaudio_desktop_", libSuffix)
            tempFile.deleteOnExit()
            resourceStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            System.load(tempFile.absolutePath)
        } else {
            // Fallback to library in java.library.path or working directory
            try {
                System.loadLibrary("miniaudio_desktop")
            } catch (e: UnsatisfiedLinkError) {
                val localLib = File("build/cmake_desktop/libminiaudio_desktop.so")
                if (localLib.exists()) {
                    System.load(localLib.absolutePath)
                } else {
                    throw e
                }
            }
        }

        isLoaded = true
    }
}
