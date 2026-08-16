package com.aslmmovic.rollingdice

import androidx.compose.runtime.Composable
import com.dungeondice.core.theme.DungeonTheme
import com.dungeondice.presentation.navigation.AppNavigation

@Composable
fun App() {
    DungeonTheme {
        AppNavigation()
    }
}