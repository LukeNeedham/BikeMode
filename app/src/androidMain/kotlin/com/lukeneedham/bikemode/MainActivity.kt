package com.lukeneedham.bikemode

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.lukeneedham.bikemode.bike.BikeModeController
import com.lukeneedham.bikemode.bike.BikeModeState
import com.lukeneedham.bikemode.platform.ExitGesture
import com.lukeneedham.bikemode.ui.Root
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * The only activity. While Bike Mode runs it keeps the screen on, black and dim, swallows every touch (except the exit gesture) and turns the
 * headset button into [BikeModeController.onTrigger].
 */
class MainActivity : ComponentActivity() {

    private val bikeMode: BikeModeController by inject()
    private val exitGesture = ExitGesture { bikeMode.exit() }
    private val requestMicrophone = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestMicrophone.launch(Manifest.permission.RECORD_AUDIO)
        }
        lifecycleScope.launch {
            bikeMode.state.collect { state ->
                if (state == BikeModeState.Inactive) restoreWindow() else shieldWindow()
            }
        }
        setContent { Root() }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (bikeMode.state.value == BikeModeState.Inactive) return super.dispatchTouchEvent(event)
        exitGesture.onTouch(event)
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (bikeMode.state.value == BikeModeState.Inactive) return super.onKeyDown(keyCode, event)
        // Which keys the earphones send is to be confirmed on the phone: every key is logged
        Logger.d("Key down: ${KeyEvent.keyCodeToString(keyCode)}", tag = "BikeMode")
        if (keyCode in triggerKeys) {
            if (event.repeatCount == 0) bikeMode.onTrigger()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (bikeMode.state.value != BikeModeState.Inactive && keyCode in triggerKeys) return true
        return super.onKeyUp(keyCode, event)
    }

    private fun shieldWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.also { it.screenBrightness = shieldBrightness }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun restoreWindow() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.also { it.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
        WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
    }

    private companion object {
        const val shieldBrightness = 0.01f
        val triggerKeys = setOf(
            KeyEvent.KEYCODE_HEADSETHOOK,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
        )
    }
}
