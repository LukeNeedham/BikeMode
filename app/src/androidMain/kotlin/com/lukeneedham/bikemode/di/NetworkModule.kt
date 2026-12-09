package com.lukeneedham.bikemode.di

import com.lukeneedham.bikemode.network.HttpClientFactory
import org.koin.dsl.module

object NetworkModule {
    val bindings = module {
        single { HttpClientFactory.create() }
    }
}
