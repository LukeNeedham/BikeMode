package com.lukeneedham.bikemode.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bikemode.bike.BikeSettings
import com.lukeneedham.bikemode.permission.Permission
import com.lukeneedham.bikemode.ui.PermissionItem
import com.lukeneedham.bikemode.ui.SettingsPageContent
import com.lukeneedham.bikemode.ui.SettingsUiState
import com.lukeneedham.bikemode.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-SettingsPage.png. */
@Preview
@Composable
private fun SettingsPageScreenshot() {
    val state = SettingsUiState(
        isDebugEnabled = true,
        permissions = listOf(
            PermissionItem(Permission.Microphone, isGranted = true),
            PermissionItem(Permission.NotificationAccess, isGranted = true),
            PermissionItem(Permission.Accessibility, isGranted = false),
            PermissionItem(Permission.Overlay, isGranted = false),
            PermissionItem(Permission.Battery, isGranted = true),
        ),
        settings = BikeSettings(aliasesText = "judith, judy = Judith Smith | 1 Example Road, Town"),
    )
    AppTheme {
        SettingsPageContent(
            state = state,
            onOpenDebug = {},
            onStartBikeMode = {},
            onGrant = {},
            onSettingsChange = {},
        )
    }
}
