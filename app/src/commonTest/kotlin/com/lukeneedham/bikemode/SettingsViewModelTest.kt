package com.lukeneedham.bikemode

import com.lukeneedham.bikemode.permission.Permission
import com.lukeneedham.bikemode.permission.PermissionsGateway
import com.lukeneedham.bikemode.ui.SettingsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val scope = TestScope(UnconfinedTestDispatcher())

    private class FakePermissions(private val granted: Set<Permission>) : PermissionsGateway {
        override fun isGranted(permission: Permission) = permission in granted
        override fun openSettings(permission: Permission) = Unit
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(isDebugEnabled: Boolean = true, isHeadsetConnected: Boolean = true): Pair<SettingsViewModel, BikeModeTestRig> {
        val rig = BikeModeTestRig(scope, isHeadsetConnected)
        val permissions = FakePermissions(setOf(Permission.Microphone))
        return SettingsViewModel(rig.settings, permissions, rig.controller, isDebugEnabled) to rig
    }

    @Test
    fun theStateSaysWhetherDebuggingIsOn() {
        assertEquals(true, viewModel(isDebugEnabled = true).first.uiState.value.isDebugEnabled)
        assertEquals(false, viewModel(isDebugEnabled = false).first.uiState.value.isDebugEnabled)
    }

    @Test
    fun theStateListsEveryPermissionWithItsStatus() {
        val items = viewModel().first.uiState.value.permissions
        assertEquals(Permission.entries, items.map { it.permission })
        assertTrue(items.first { it.permission == Permission.Microphone }.isGranted)
        assertFalse(items.first { it.permission == Permission.Overlay }.isGranted)
    }

    @Test
    fun startingWithoutAHeadsetSaysSo() {
        val (viewModel, _) = viewModel(isHeadsetConnected = false)
        viewModel.onStartBikeMode()
        assertTrue(viewModel.uiState.value.isHeadsetMissing)
    }

    @Test
    fun changedSettingsAreSaved() {
        val (viewModel, rig) = viewModel()
        val changed = viewModel.uiState.value.settings.copy(llmModel = "a-model")
        viewModel.onSettingsChange(changed)
        assertEquals("a-model", rig.settings.value.llmModel)
    }
}
