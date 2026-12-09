package com.lukeneedham.bikemode.di

import com.lukeneedham.bikemode.bike.AudioFocus
import com.lukeneedham.bikemode.bike.BikeModeForeground
import com.lukeneedham.bikemode.bike.HeadsetMonitor
import com.lukeneedham.bikemode.bike.MessageRecorder
import com.lukeneedham.bikemode.bike.MusicController
import com.lukeneedham.bikemode.bike.NavigationLauncher
import com.lukeneedham.bikemode.bike.SettingsRepository
import com.lukeneedham.bikemode.bike.SignalSender
import com.lukeneedham.bikemode.bike.Speaker
import com.lukeneedham.bikemode.bike.SpeechToText
import com.lukeneedham.bikemode.bike.VoicePlayer
import com.lukeneedham.bikemode.permission.PermissionsGateway
import com.lukeneedham.bikemode.platform.AndroidAudioFocus
import com.lukeneedham.bikemode.platform.AndroidBikeModeForeground
import com.lukeneedham.bikemode.platform.AndroidHeadsetMonitor
import com.lukeneedham.bikemode.platform.AndroidMessageRecorder
import com.lukeneedham.bikemode.platform.AndroidMusicController
import com.lukeneedham.bikemode.platform.AndroidNavigationLauncher
import com.lukeneedham.bikemode.platform.AndroidPermissionsGateway
import com.lukeneedham.bikemode.platform.AndroidSignalSender
import com.lukeneedham.bikemode.platform.AndroidSpeaker
import com.lukeneedham.bikemode.platform.AndroidSpeechToText
import com.lukeneedham.bikemode.platform.AndroidVoicePlayer
import com.lukeneedham.bikemode.platform.AppScopeFactory
import com.lukeneedham.bikemode.platform.DataStoreSettingsRepository
import com.lukeneedham.bikemode.platform.SignalHandoff
import com.lukeneedham.bikemode.platform.TouchShieldOverlay
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** The Android side of the ports that Bike Mode is written against. */
object AndroidModule {
    val bindings = module {
        single<CoroutineScope> { AppScopeFactory.create() }
        single<SettingsRepository> { DataStoreSettingsRepository(androidContext()) }
        single<SpeechToText> { AndroidSpeechToText(androidContext()) }
        single<MessageRecorder> { AndroidMessageRecorder(androidContext()) }
        single<Speaker> { AndroidSpeaker(androidContext()) }
        single<AudioFocus> { AndroidAudioFocus(androidContext()) }
        single<HeadsetMonitor> { AndroidHeadsetMonitor(androidContext()) }
        single<VoicePlayer> { AndroidVoicePlayer() }
        single<BikeModeForeground> { AndroidBikeModeForeground(androidContext()) }
        single<MusicController> { AndroidMusicController(androidContext(), get()) }
        single<NavigationLauncher> { AndroidNavigationLauncher(androidContext()) }
        single<PermissionsGateway> { AndroidPermissionsGateway(androidContext()) }
        singleOf(::SignalHandoff)
        single { TouchShieldOverlay(androidContext(), get()) }
        single<SignalSender> { AndroidSignalSender(androidContext(), get(), get(), get(), get()) }
    }
}
