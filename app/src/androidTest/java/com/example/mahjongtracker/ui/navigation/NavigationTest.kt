package com.example.mahjongtracker.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val homeTitle = "Mahjong\nTracker"

    @Before
    fun openApp() {
        composeTestRule.setContent {
            MahjongNavHost(navController = rememberNavController())
        }
    }

    @Test
    fun app_startsOnHome() {
        composeTestRule.onNodeWithText(homeTitle).assertIsDisplayed()
    }

    @Test
    fun settings_backReturnsHome() {
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.onNodeWithText(homeTitle).assertDoesNotExist()
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText(homeTitle).assertIsDisplayed()
    }

    @Test
    fun sessions_backReturnsHome() {
        composeTestRule.onNodeWithText("Sessions").performClick()
        composeTestRule.onNodeWithText("Create new game").assertIsDisplayed()
        composeTestRule.onNodeWithText("Back").performClick()
        composeTestRule.onNodeWithText(homeTitle).assertIsDisplayed()
    }
}
