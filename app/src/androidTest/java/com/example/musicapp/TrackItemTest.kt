package com.example.musicapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.components.TrackItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TrackItemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleTrack = Track(
        id = 1,
        title = "Sunrise",
        artist = "Demo Artist",
        album = "Demo Album",
        duration = 125
    )

    @Test
    fun displaysTrackTitleAndArtist() {
        composeRule.setContent {
            MaterialTheme {
                TrackItem(track = sampleTrack)
            }
        }
        composeRule.onNodeWithText("Sunrise").assertIsDisplayed()
        composeRule.onNodeWithText("Demo Artist • Demo Album").assertIsDisplayed()
    }

    @Test
    fun clickingRowInvokesCallback() {
        var clickedId = -1L
        composeRule.setContent {
            MaterialTheme {
                TrackItem(track = sampleTrack, onTrackClick = { clickedId = sampleTrack.id })
            }
        }
        composeRule.onNodeWithText("Sunrise").performClick()
        assertEquals(1L, clickedId)
    }

    @Test
    fun clickingFavoriteInvokesCallback() {
        var favoriteClicked = false
        composeRule.setContent {
            MaterialTheme {
                TrackItem(track = sampleTrack, onFavoriteClick = { favoriteClicked = true })
            }
        }
        composeRule.onNodeWithContentDescription("Favorite").performClick()
        assertTrue(favoriteClicked)
    }
}
