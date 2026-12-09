package com.lukeneedham.bikemode.bike

/** The music app (Spotify, or whichever session is active). */
interface MusicController {
    fun pause()
    fun resume()

    /** False when no music app could be asked. */
    suspend fun playFromSearch(query: String): Boolean
}
