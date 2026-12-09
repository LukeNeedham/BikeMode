package com.lukeneedham.bikemode.platform

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.KeyEvent
import com.lukeneedham.bikemode.bike.BikeModeForeground
import com.lukeneedham.bikemode.bike.MusicController
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.delay

/** Controls the active media session (Spotify first), which needs notification access. Without a session it sends the media keys. */
class AndroidMusicController(
    private val context: Context,
    private val foreground: BikeModeForeground,
) : MusicController {

    private val audioManager = context.getSystemService(AudioManager::class.java)

    override fun pause() {
        val controller = activeController()
        if (controller != null) controller.transportControls.pause() else sendKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
    }

    override fun resume() {
        val controller = activeController()
        if (controller != null) controller.transportControls.play() else sendKey(KeyEvent.KEYCODE_MEDIA_PLAY)
    }

    override suspend fun playFromSearch(query: String): Boolean {
        val controller = activeController()
        if (controller != null) {
            controller.transportControls.playFromSearch(query, searchExtras())
            return true
        }
        // Spotify is not running: ask it to start, then take the screen back
        val intent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
            .setPackage(spotifyPackage)
            .putExtra(SearchManager.QUERY, query)
            .putExtras(searchExtras())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            delay(spotifyStartMs)
            foreground.bringToFront()
            true
        } catch (e: ActivityNotFoundException) {
            Logger.e("Spotify is not installed", e, tag = "BikeMode")
            false
        }
    }

    private fun activeController(): MediaController? {
        val sessions = context.getSystemService(MediaSessionManager::class.java)
        val listener = ComponentName(context, BikeNotificationListener::class.java)
        val controllers = try {
            sessions.getActiveSessions(listener)
        } catch (e: SecurityException) {
            Logger.w("No notification access: cannot find the media session", e, tag = "BikeMode")
            return null
        }
        return controllers.firstOrNull { it.packageName == spotifyPackage } ?: controllers.firstOrNull()
    }

    private fun searchExtras() = Bundle().apply {
        putString(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
    }

    private fun sendKey(keyCode: Int) {
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private companion object {
        const val spotifyPackage = "com.spotify.music"
        const val spotifyStartMs = 3000L
    }
}
