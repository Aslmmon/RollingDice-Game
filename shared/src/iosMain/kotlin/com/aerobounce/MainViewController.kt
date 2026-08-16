package com.aerobounce

import androidx.compose.ui.window.ComposeUIViewController
import com.aerobounce.di.initKoin

fun MainViewController() = ComposeUIViewController {
    initKoin()
    App()
}
