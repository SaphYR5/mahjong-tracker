package com.example.mahjongtracker.ui.tracksession

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.session.Wind
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResetSessionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var resetCount = 0

    @Before
    fun showSession() {
        composeTestRule.setContent {
            TrackSessionLayout(
                sessionName = "Session #1",
                prevailingWind = Wind.EAST,
                dealerSeat = 0,
                players = List(4) { PlayerScore(seat = it, name = "Player ${it + 1}", score = 0) },
                onRecordClick = {},
                onPlayerClick = {},
                onHistoryClick = {},
                onRenameConfirm = {},
                onWindSelect = {},
                onDealerSelect = {},
                onResetConfirm = { resetCount++ }
            )
        }
    }

    @Test
    fun resetButton_opensConfirmDialog() {
        composeTestRule.onNodeWithText("Reset Session").performClick()
        composeTestRule.onNodeWithText("Reset session?").assertIsDisplayed()
    }

    @Test
    fun confirmingDialog_resetsOnce() {
        composeTestRule.onNodeWithText("Reset Session").performClick()
        composeTestRule.onNodeWithText("Reset").performClick()
        assertEquals(1, resetCount)
        composeTestRule.onNodeWithText("Reset session?").assertDoesNotExist()
    }

    @Test
    fun cancellingDialog_doesNotReset() {
        composeTestRule.onNodeWithText("Reset Session").performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertEquals(0, resetCount)
        composeTestRule.onNodeWithText("Reset session?").assertDoesNotExist()
    }
}
