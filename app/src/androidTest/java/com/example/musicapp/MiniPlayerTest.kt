package com.example.musicapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.MiniPlayer
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MiniPlayerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleTrack = Track(id = 1, title = "Sunrise", artist = "Demo Artist")

    @Test
    fun showsCurrentTrackAndTogglesPlayback() {
        var playPauseClicked = false
        composeRule.setContent {
            MaterialTheme {
                MiniPlayer(
                    track = sampleTrack,
                    isPlaying = false,
                    onPlayPause = { playPauseClicked = true },
                    onNext = {},
                    onClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Sunrise").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").performClick()
        assertTrue(playPauseClicked)
    }
}
