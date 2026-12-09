package com.lukeneedham.bikemode.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun SettingsPage(onOpenDebug: () -> Unit, onOpenBikeMode: () -> Unit) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SettingsEvent.OpenBikeMode -> onOpenBikeMode()
            }
        }
    }
    // The permissions are granted in other screens: look again while this page is open
    LaunchedEffect(viewModel) {
        while (true) {
            viewModel.refreshPermissions()
            delay(1000)
        }
    }

    SettingsPageContent(
        state = state,
        onOpenDebug = onOpenDebug,
        onStartBikeMode = viewModel::onStartBikeMode,
        onGrant = viewModel::onGrant,
        onSettingsChange = viewModel::onSettingsChange,
    )
}
