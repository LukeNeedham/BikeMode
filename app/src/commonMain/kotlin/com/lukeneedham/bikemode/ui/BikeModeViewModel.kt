package com.lukeneedham.bikemode.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bikemode.bike.BikeModeController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class BikeModeViewModel(bikeMode: BikeModeController) : ViewModel() {

    val uiState: StateFlow<BikeModeUiState> = bikeMode.state
        .map { BikeModeUiState(mode = it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, BikeModeUiState(mode = bikeMode.state.value))
}
