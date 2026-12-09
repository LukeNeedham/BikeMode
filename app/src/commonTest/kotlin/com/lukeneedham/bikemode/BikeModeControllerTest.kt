package com.lukeneedham.bikemode

import com.lukeneedham.bikemode.bike.BikeModeState
import com.lukeneedham.bikemode.bike.Phrase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class BikeModeControllerTest {

    @Test
    fun itDoesNotStartWithoutAWiredHeadset() = runTest {
        val rig = BikeModeTestRig(backgroundScope, isHeadsetConnected = false)
        assertFalse(rig.controller.enter())
        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
    }

    @Test
    fun theButtonRecordsThenPausesTheMusic() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)

        rig.controller.onTrigger()
        assertEquals(BikeModeState.Recording, rig.controller.state.value)
        assertTrue(rig.focus.isHeld)

        rig.controller.onTrigger()
        assertTrue(rig.speech.stopRequested)
        rig.speech.result.complete("Pause the music")
        advanceUntilIdle()

        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun aPlayRequestAsksTheMusicApp() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play Daft Punk")
        advanceUntilIdle()
        assertEquals(listOf("play daft punk"), rig.music.calls)
    }

    @Test
    fun aNavigationRequestOpensBicycleDirectionsToTheAddressOfTheAlias() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = rig.settings.value.copy(aliasesText = "judith = Judith Smith | 1 Example Road")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("navigate to Judith's house")
        advanceUntilIdle()
        assertEquals(listOf("1 Example Road"), rig.navigation.destinations)
        assertEquals(listOf(Phrase.Navigating), rig.speaker.said)
    }

    @Test
    fun anythingElseIsAnsweredByTheLanguageModel() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what is the weather like")
        advanceUntilIdle()
        assertEquals(listOf("It is sunny."), rig.speaker.texts)
    }

    @Test
    fun unpluggingTheHeadsetEndsBikeModeFromAnyState() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        assertEquals(BikeModeState.Recording, rig.controller.state.value)

        rig.headset.onUnplugged?.invoke()

        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
        assertFalse(rig.focus.isHeld)
        // A second unplug changes nothing
        rig.controller.exit()
        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
    }
}
