package com.example.mahjongtracker.ui.sessions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val clicked = mutableListOf<Int>()
    private val created = mutableListOf<String>()
    private val renamed = mutableListOf<Pair<Int, String>>()
    private val deleted = mutableListOf<Int>()

    @Before
    fun showSessions() {
        composeTestRule.setContent {
            SessionsLayout(
                sessions = (30 downTo 1).map { SessionItem(it, "Session #$it", "24 Dec 2026", "A, B, C, D") },
                onSessionClick = { clicked.add(it) },
                onCreateConfirm = { created.add(it) },
                onRenameConfirm = { sessionId, name -> renamed.add(sessionId to name) },
                onDeleteConfirm = { deleted.add(it) }
            )
        }
    }

    @Test
    fun manySessions_canScrollToTheLast() {
        composeTestRule.onNodeWithTag(SESSIONS_LIST_TAG).performScrollToNode(hasText("Session #1"))
        composeTestRule.onNodeWithText("Session #1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create new game").assertIsDisplayed()
    }

    @Test
    fun clickingCard_opensThatSession() {
        composeTestRule.onNodeWithText("Session #30").performClick()
        assertEquals(listOf(30), clicked)
    }

    @Test
    fun createWithName_passesName() {
        composeTestRule.onNodeWithText("Create new game").performClick()
        composeTestRule.onNodeWithText("Name (optional)").performTextInput("Christmas")
        composeTestRule.onNodeWithText("Create").performClick()
        assertEquals(listOf("Christmas"), created)
    }

    @Test
    fun cancellingDialog_createsNothing() {
        composeTestRule.onNodeWithText("Create new game").performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(created.isEmpty())
    }

    @Test
    fun renameButton_renamesThatSession() {
        composeTestRule.onAllNodesWithText("R")[0].performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("Christmas")
        composeTestRule.onNodeWithText("Rename").performClick()
        assertEquals(listOf(30 to "Christmas"), renamed)
        assertTrue(clicked.isEmpty())
    }

    @Test
    fun deleteThenConfirm_deletesThatSession() {
        composeTestRule.onAllNodesWithText("D")[0].performClick()
        composeTestRule.onNodeWithText("Are you sure you want to delete 'Session #30'?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delete").performClick()
        assertEquals(listOf(30), deleted)
    }

    @Test
    fun deleteThenCancel_deletesNothing() {
        composeTestRule.onAllNodesWithText("D")[0].performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(deleted.isEmpty())
    }
}
