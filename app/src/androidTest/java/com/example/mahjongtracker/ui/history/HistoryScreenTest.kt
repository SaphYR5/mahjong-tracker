package com.example.mahjongtracker.ui.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val deleted = mutableListOf<Int>()

    private fun hands(count: Int) = (count downTo 1).map {
        HandItem(handId = it, number = it, description = "Hand $it", changes = "")
    }

    private fun show(hands: List<HandItem>) {
        composeTestRule.setContent {
            HistoryLayout(hands = hands, onDeleteConfirm = { deleted.add(it) })
        }
    }

    @Test
    fun noHands_showsEmptyMessage() {
        show(emptyList())
        composeTestRule.onNodeWithText("No hands recorded yet.").assertIsDisplayed()
    }

    @Test
    fun manyHands_canScrollToTheOldest() {
        show(hands(50))
        composeTestRule.onNodeWithTag(HISTORY_LIST_TAG).performScrollToNode(hasText("#1 Hand 1"))
        composeTestRule.onNodeWithText("#1 Hand 1").assertIsDisplayed()
    }

    @Test
    fun deleteThenConfirm_deletesThatHand() {
        show(hands(3))
        // Rows are newest first, so the second Delete button belongs to hand #2
        composeTestRule.onAllNodesWithText("Delete")[1].performClick()
        composeTestRule.onNodeWithText("Delete hand #2?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirm Delete").performClick()
        assertEquals(listOf(2), deleted)
    }

    @Test
    fun deleteThenCancel_deletesNothing() {
        show(hands(3))
        composeTestRule.onAllNodesWithText("Delete")[0].performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(deleted.isEmpty())
        composeTestRule.onNodeWithText("Delete hand #3?").assertDoesNotExist()
    }
}
