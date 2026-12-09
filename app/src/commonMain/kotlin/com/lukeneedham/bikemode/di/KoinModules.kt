package com.lukeneedham.bikemode.di

import com.lukeneedham.bikemode.bike.BikeModeController
import com.lukeneedham.bikemode.bike.CommandExecutor
import com.lukeneedham.bikemode.bike.ConfirmationParser
import com.lukeneedham.bikemode.bike.ContactResolver
import com.lukeneedham.bikemode.bike.IntentParser
import com.lukeneedham.bikemode.bike.VoiceMessageFlow
import com.lukeneedham.bikemode.llm.KtorLlmClient
import com.lukeneedham.bikemode.llm.LlmClient
import com.lukeneedham.bikemode.ui.BikeModeViewModel
import com.lukeneedham.bikemode.ui.SettingsViewModel
import com.lukeneedham.common.DebugKit
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * All of the shared Koin modules: `App` starts Koin with [modules] and the Android ones (`AndroidModule`, `NetworkModule`). A feature with many
 * bindings gets an object of its own that this one lists.
 */
object KoinModules {

    private val app = module {
        viewModel { SettingsViewModel(get(), get(), get(), isDebugEnabled = DebugKit.enabled) }
        viewModelOf(::BikeModeViewModel)
    }

    private val bikeMode = module {
        singleOf(::IntentParser)
        singleOf(::ConfirmationParser)
        singleOf(::ContactResolver)
        singleOf(::CommandExecutor)
        singleOf(::VoiceMessageFlow)
        singleOf(::BikeModeController)
        single<LlmClient> { KtorLlmClient(get(), get()) }
    }

    val modules: List<Module> = listOf(app, bikeMode)
}
