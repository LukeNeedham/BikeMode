package com.lukeneedham.bikemode.bike

interface SettingsRepository {
    suspend fun load(): BikeSettings
    suspend fun save(settings: BikeSettings)
}
