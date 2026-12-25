package com.example.mahjongtracker.ui.recordwin

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.scoring.WinType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordWinLayoutTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var form by mutableStateOf(RecordWinForm(type = WinType.THROW))

    private fun showForm() {
        composeTestRule.setContent {
            RecordWinLayout(
                form = form,
                playerNames = listOf("A", "B", "C", "D"),
                onFormChange = { form = it },
                onConfirmClick = {},
                onCalculateFaanClick = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    private fun changeType(type: WinType) {
        form = form.copy(type = type)
        composeTestRule.waitForIdle()
    }

    private fun SemanticsNodeInteraction.top(): Dp = getUnclippedBoundsInRoot().top
    private fun row(tag: String) = composeTestRule.onNodeWithTag(tag)
    private fun text(text: String) = composeTestRule.onNodeWithText(text)

    @Test
    fun selfDraw_hidesLoser() {
        showForm()
        changeType(WinType.SELF_DRAW)
        row("Loser").assertDoesNotExist()
    }

    @Test
    fun penalty_hidesWinnerAndFaan() {
        showForm()
        changeType(WinType.PENALTY)
        row("Winner").assertDoesNotExist()
        row("Faan").assertDoesNotExist()
    }

    @Test
    fun changingType_keepsTitleTypeAndConfirmInPlace() {
        showForm()
        val titleTop = text("Record Win").top()
        val typeTop = row("Type").top()
        val confirmTop = text("Confirm").top()
        val calculateTop = text("Calculate faan").top()

        for (type in WinType.entries) {
            changeType(type)
            assertEquals(titleTop, text("Record Win").top())
            assertEquals(typeTop, row("Type").top())
            assertEquals(confirmTop, text("Confirm").top())
            assertEquals(calculateTop, text("Calculate faan").top())
        }
    }

    @Test
    fun throw_optionsAreEvenlySpaced() {
        showForm()
        val typeTop = row("Type").top()
        val winnerTop = row("Winner").top()
        val loserTop = row("Loser").top()
        val faanTop = row("Faan").top()
        assertEquals(winnerTop - typeTop, loserTop - winnerTop)
        assertEquals(loserTop - winnerTop, faanTop - loserTop)
    }

    @Test
    fun selfDraw_faanMovesUpIntoLoserSpace() {
        showForm()
        val loserTop = row("Loser").top()
        changeType(WinType.SELF_DRAW)
        assertEquals(loserTop, row("Faan").top())
    }

    @Test
    fun penalty_loserMovesUpIntoWinnerSpace() {
        showForm()
        val winnerTop = row("Winner").top()
        changeType(WinType.PENALTY)
        assertEquals(winnerTop, row("Loser").top())
    }
}
