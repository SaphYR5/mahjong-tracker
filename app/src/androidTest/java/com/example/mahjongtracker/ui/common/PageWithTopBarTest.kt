package com.example.mahjongtracker.ui.common

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PageWithTopBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val clicked = mutableListOf<String>()

    @Test
    fun backAndHome_callTheirOwnClicks() {
        composeTestRule.setContent {
            PageWithTopBar(
                onBackClick = { clicked.add("back") },
                onHomeClick = { clicked.add("home") }
            ) {}
        }
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText("Home").performClick()
        assertEquals(listOf("back", "home"), clicked)
    }

    @Test
    fun noHomeClick_hidesHomeButton() {
        composeTestRule.setContent {
            PageWithTopBar(onBackClick = {}) {}
        }
        composeTestRule.onNodeWithText("Home").assertDoesNotExist()
    }
}
