package com.lukeneedham.bikemode.bike

interface VoicePlayer {
    /** Plays the file to the end. */
    suspend fun play(filePath: String)

    fun stop()
}
