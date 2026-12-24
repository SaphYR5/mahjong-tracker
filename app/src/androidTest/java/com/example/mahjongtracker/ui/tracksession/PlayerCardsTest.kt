package com.example.mahjongtracker.ui.tracksession

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.session.Wind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerCardsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val dealers = mutableListOf<Int>()
    private val clicked = mutableListOf<Int>()

    @Before
    fun showCards() {
        composeTestRule.setContent {
            PlayerCards(
                players = List(4) { PlayerScore(seat = it, name = "Player ${it + 1}", score = 0) },
                prevailingWind = Wind.EAST,
                dealerSeat = 0,
                onPlayerClick = { clicked.add(it) },
                onWindSelect = {},
                onDealerSelect = { dealers.add(it) }
            )
        }
    }

    private fun boundsOf(player: Int) =
        composeTestRule.onNodeWithText("Player $player").getUnclippedBoundsInRoot()

    @Test
    fun players_goAnticlockwiseFromTheTop() {
        assertTrue(boundsOf(1).top < boundsOf(2).top)
        assertTrue(boundsOf(2).left < boundsOf(3).left)
        assertTrue(boundsOf(3).top > boundsOf(2).top)
        assertTrue(boundsOf(4).left > boundsOf(3).left)
    }

    @Test
    fun onlyTheDealer_isSelected() {
        val buttons = composeTestRule.onAllNodesWithText("Dealer")
        buttons[0].assertIsSelected()
        (1..3).forEach { buttons[it].assertIsNotSelected() }
    }

    @Test
    fun pressingDealer_selectsThatPlayer() {
        composeTestRule.onAllNodesWithText("Dealer")[1].performClick()
        assertEquals(listOf(1), dealers)
        assertTrue(clicked.isEmpty())
    }
}
