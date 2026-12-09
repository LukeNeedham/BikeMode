package com.lukeneedham.bikemode.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Saving the back stack needs every route registered: iOS and the web have no reflection to find them. A new [Route] member is
 * added here too (docs/app-shell.md in LukeNeedham/ci-workflows).
 */
private val backStackConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Route.Settings::class, Route.Settings.serializer())
            subclass(Route.BikeMode::class, Route.BikeMode.serializer())
            subclass(Route.Debug::class, Route.Debug.serializer())
            subclass(Route.Logs::class, Route.Logs.serializer())
            subclass(Route.Crashes::class, Route.Crashes.serializer())
            subclass(Route.Network::class, Route.Network.serializer())
        }
    }
}

/** Owns the back stack and the [NavDisplay]. Called only by [Root]. */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(backStackConfig, Route.Settings)

    NavDisplay(
        backStack = backStack,
        // Back never leaves Bike Mode: only unplugging the headset or the exit gesture does
        onBack = { if (backStack.lastOrNull() != Route.BikeMode) backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = { key -> routeEntryProvider(backStack, key) },
    )
}

private fun routeEntryProvider(backStack: NavBackStack<NavKey>, key: NavKey): NavEntry<NavKey> {
    val route = key as Route
    return NavEntry(route) {
        Router(backStack, route)
    }
}
