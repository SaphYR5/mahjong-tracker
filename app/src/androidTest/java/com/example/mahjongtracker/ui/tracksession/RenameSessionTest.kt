package com.example.mahjongtracker.ui.tracksession

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.session.Wind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RenameSessionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val renamed = mutableListOf<String>()

    @Before
    fun showSession() {
        composeTestRule.setContent {
            TrackSessionLayout(
                sessionName = "Christmas",
                prevailingWind = Wind.EAST,
                dealerSeat = 0,
                players = List(4) { PlayerScore(seat = it, name = "Player ${it + 1}", score = 0) },
                onRecordClick = {},
                onPlayerClick = {},
                onHistoryClick = {},
                onRenameConfirm = { renamed.add(it) },
                onWindSelect = {},
                onDealerSelect = {},
                onResetConfirm = {}
            )
        }
    }

    @Test
    fun clickingTitle_opensRenameDialog() {
        composeTestRule.onNodeWithText("Christmas").performClick()
        composeTestRule.onNodeWithText("Rename session").assertIsDisplayed()
    }

    @Test
    fun confirmingDialog_passesNewName() {
        composeTestRule.onNodeWithText("Christmas").performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("New Year")
        composeTestRule.onNodeWithText("Rename").performClick()
        assertEquals(listOf("New Year"), renamed)
    }

    @Test
    fun cancellingDialog_doesNotRename() {
        composeTestRule.onNodeWithText("Christmas").performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(renamed.isEmpty())
    }
}
