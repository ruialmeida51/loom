package com.eyther.lumbridge.core.presentation.theme

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun ApplySystemTheme(dark: Boolean) {
    val view = LocalView.current
    SideEffect {
        val context = view.context
        if (context is Activity) {
            WindowCompat.getInsetsController(context.window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
}
