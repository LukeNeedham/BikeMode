package com.lukeneedham.bikemode.ui

sealed interface SettingsEvent {
    data object OpenBikeMode : SettingsEvent
}
