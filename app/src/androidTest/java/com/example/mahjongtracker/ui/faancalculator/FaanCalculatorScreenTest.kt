package com.example.mahjongtracker.ui.faancalculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.scoring.Suit
import com.example.mahjongtracker.scoring.Tile
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FaanCalculatorScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var form by mutableStateOf(FaanForm(winner = 0))

    @Before
    fun showScreen() {
        composeTestRule.setContent {
            FaanCalculatorLayout(
                form = form,
                playerNames = listOf("A", "B", "C", "D"),
                result = form.result(dealerSeat = 0, prevailingWind = Wind.EAST),
                onFormChange = { form = it }
            )
        }
    }

    private fun openPicker() = composeTestRule.onNodeWithTag(TILE_PANEL_TAG).performClick()

    private fun pressKey(label: String) =
        composeTestRule.onNode(hasText(label) and hasAnyAncestor(hasTestTag(TILE_KEYBOARD_TAG))).performClick()

    private fun dots(vararg numbers: Int) = numbers.map { Tile(Suit.DOTS, it) }

    private fun setTiles(tiles: List<Tile>) {
        form = form.copy(tileInput = tiles.fold(TileInput()) { input, tile -> input.press(tile) })
        composeTestRule.waitForIdle()
    }

    @Test
    fun pressingKeys_fillsTheHandInOrder() {
        openPicker()
        pressKey("1\n筒")
        pressKey("東")
        composeTestRule.onNodeWithText("Done").performClick()
        composeTestRule.onNodeWithTag(TILE_KEYBOARD_TAG).assertDoesNotExist()
        assertEquals(listOf(Tile(Suit.DOTS, 1), Tile(Suit.WINDS, 1)), form.tileInput.tiles)
    }

    @Test
    fun winningHand_listsRulesAndTotal() {
        setTiles(dots(1, 2, 3, 3, 4, 5, 7, 7, 7, 9, 9, 9, 5, 5))
        composeTestRule.onNodeWithText("Full Flush").assertIsDisplayed()
        composeTestRule.onNodeWithText("No Flowers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total: 8 faan").assertIsDisplayed()
    }

    @Test
    fun kong_disablesConcealed() {
        composeTestRule.onNodeWithText("Concealed").assertIsEnabled()
        setTiles(dots(1, 1, 1, 1, 3, 4, 5, 7, 7, 7, 9, 9, 9, 5, 5))
        composeTestRule.onNodeWithText("Concealed").assertIsNotEnabled()
    }

    @Test
    fun handThatIsNotAWin_showsInvalidHand() {
        composeTestRule.onNodeWithText("Invalid hand").assertDoesNotExist()
        setTiles(dots(1, 1, 3, 3, 5, 5, 7, 7, 9, 9, 2, 4, 6, 8))
        composeTestRule.onNodeWithText("Invalid hand").assertIsDisplayed()
    }

    @Test
    fun pressingAFlowerTwice_removesIt() {
        openPicker()
        pressKey("1\n梅")
        assertEquals(listOf(Tile(Suit.FLOWERS, 1)), form.tileInput.flowers)
        pressKey("1\n梅")
        assertEquals(emptyList<Tile>(), form.tileInput.flowers)
    }
}
