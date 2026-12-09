package com.lukeneedham.bikemode.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bikemode.ui.SettingsPageContent
import com.lukeneedham.bikemode.ui.SettingsUiState
import com.lukeneedham.bikemode.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-SettingsPage.png. */
@Preview
@Composable
private fun SettingsPageScreenshot() {
    val state = SettingsUiState(isDebugEnabled = true)
    AppTheme { SettingsPageContent(state = state, onOpenDebug = {}) }
}
