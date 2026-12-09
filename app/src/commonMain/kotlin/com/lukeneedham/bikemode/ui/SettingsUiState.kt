package com.lukeneedham.bikemode.ui

import com.lukeneedham.bikemode.bike.BikeSettings

data class SettingsUiState(
    /** Whether the debug pages are on (debug builds): the page shows the way to them only then. */
    val isDebugEnabled: Boolean,
    val permissions: List<PermissionItem> = emptyList(),
    val settings: BikeSettings = BikeSettings(),
    /** Bike Mode did not start because no wired headset is plugged in. */
    val isHeadsetMissing: Boolean = false,
)
