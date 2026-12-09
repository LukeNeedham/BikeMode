package com.lukeneedham.bikemode.platform

import android.os.Handler
import android.os.Looper
import android.view.MotionEvent

/** Two fingers held on the screen for [holdMs]: a deliberate gesture that a pocket does not make. */
class ExitGesture(private val onExit: () -> Unit) {

    private val handler = Handler(Looper.getMainLooper())
    private val exit = Runnable { onExit() }

    fun onTouch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> if (event.pointerCount >= 2) {
                handler.removeCallbacks(exit)
                handler.postDelayed(exit, holdMs)
            }

            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> handler.removeCallbacks(exit)
        }
    }

    private companion object {
        const val holdMs = 3000L
    }
}
