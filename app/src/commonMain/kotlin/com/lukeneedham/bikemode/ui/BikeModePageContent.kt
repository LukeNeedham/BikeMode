package com.lukeneedham.bikemode.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.lukeneedham.bikemode.bike.BikeModeState
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Pure black, to keep an OLED screen dark in a pocket. Everything else is the headset button and the voice. */
@Composable
internal fun BikeModePageContent(state: BikeModeUiState) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black))
}

@Preview
@Composable
private fun Preview() {
    BikeModePageContent(state = BikeModeUiState(mode = BikeModeState.IdleMusic))
}
