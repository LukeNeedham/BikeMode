package com.lukeneedham.bikemode.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bikemode.bike.BikeModeController
import com.lukeneedham.bikemode.bike.BikeSettings
import com.lukeneedham.bikemode.bike.SettingsRepository
import com.lukeneedham.bikemode.permission.Permission
import com.lukeneedham.bikemode.permission.PermissionsGateway
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val permissions: PermissionsGateway,
    private val bikeMode: BikeModeController,
    isDebugEnabled: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState(isDebugEnabled = isDebugEnabled, permissions = permissionItems()))
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val saved = settingsRepository.load()
            _uiState.update { it.copy(settings = saved) }
        }
    }

    /** The user may have granted something in the system screen: look again. */
    fun refreshPermissions() {
        _uiState.update { it.copy(permissions = permissionItems()) }
    }

    fun onGrant(permission: Permission) {
        permissions.openSettings(permission)
    }

    fun onSettingsChange(settings: BikeSettings) {
        _uiState.update { it.copy(settings = settings) }
        viewModelScope.launch { settingsRepository.save(settings) }
    }

    fun onStartBikeMode() {
        val started = bikeMode.enter()
        _uiState.update { it.copy(isHeadsetMissing = !started) }
        if (started) _events.trySend(SettingsEvent.OpenBikeMode)
    }

    private fun permissionItems() = Permission.entries.map { PermissionItem(it, permissions.isGranted(it)) }
}
