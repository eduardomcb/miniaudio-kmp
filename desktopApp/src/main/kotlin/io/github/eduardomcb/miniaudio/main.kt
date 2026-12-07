package io.github.eduardomcb.miniaudio

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "miniaudio-kmp",
    ) {
        App()
    }
}