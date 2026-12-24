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
class PrevailingWindTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<Wind>()

    @Before
    fun showWind() {
        composeTestRule.setContent {
            PrevailingWind(wind = Wind.EAST, onWindSelect = { selected.add(it) })
        }
    }

    @Test
    fun wind_showsSymbolAndLabel() {
        composeTestRule.onNodeWithText("東").assertIsDisplayed()
        composeTestRule.onNodeWithText("East").assertIsDisplayed()
    }

    @Test
    fun choosingWind_selectsItAndClosesDropdown() {
        composeTestRule.onNodeWithText("東").performClick()
        composeTestRule.onNodeWithText("南 South").performClick()
        assertEquals(listOf(Wind.SOUTH), selected)
        composeTestRule.onNodeWithText("南 South").assertDoesNotExist()
    }
}
