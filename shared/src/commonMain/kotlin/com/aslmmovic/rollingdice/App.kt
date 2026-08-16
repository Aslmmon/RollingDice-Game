package com.aslmmovic.rollingdice

import androidx.compose.runtime.Composable
import com.aerobounce.core.designsystem.NeonTheme
import com.aerobounce.presentation.navigation.AppNavigation

@Composable
fun App() {
    NeonTheme {
        AppNavigation()
    }
}