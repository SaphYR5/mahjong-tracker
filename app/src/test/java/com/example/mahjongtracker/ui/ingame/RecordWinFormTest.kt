package com.example.mahjongtracker.ui.ingame

import com.example.mahjongtracker.scoring.WinType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordWinFormTest {

    @Test
    fun emptyForm_isNotValid() {
        assertFalse(RecordWinForm().isValid())
    }

    @Test
    fun throw_needsWinnerLoserAndFaan() {
        assertTrue(RecordWinForm(WinType.THROW, winner = 0, loser = 1, faan = 3).isValid())
        assertFalse(RecordWinForm(WinType.THROW, winner = 0, loser = null, faan = 3).isValid())
        assertFalse(RecordWinForm(WinType.THROW, winner = 0, loser = 1, faan = null).isValid())
    }

    @Test
    fun throw_sameWinnerAndLoser_isNotValid() {
        assertFalse(RecordWinForm(WinType.THROW, winner = 2, loser = 2, faan = 3).isValid())
    }

    @Test
    fun selfDraw_doesNotNeedLoser() {
        assertTrue(RecordWinForm(WinType.SELF_DRAW, winner = 0, loser = null, faan = 3).isValid())
    }

    @Test
    fun selfDraw_leftoverLoserSameAsWinner_isStillValid() {
        // Loser picked earlier for a throw is hidden and ignored for a self-draw
        assertTrue(RecordWinForm(WinType.SELF_DRAW, winner = 1, loser = 1, faan = 3).isValid())
    }

    @Test
    fun paidSelfDraw_needsWinnerLoserAndFaan() {
        assertTrue(RecordWinForm(WinType.PAID_SELF_DRAW, winner = 0, loser = 3, faan = 8).isValid())
        assertFalse(RecordWinForm(WinType.PAID_SELF_DRAW, winner = 0, loser = null, faan = 8).isValid())
    }

    @Test
    fun penalty_onlyNeedsLoser() {
        assertTrue(RecordWinForm(WinType.PENALTY, winner = null, loser = 2, faan = null).isValid())
        assertFalse(RecordWinForm(WinType.PENALTY).isValid())
    }

    // preview and toHand

    @Test
    fun preview_isNullUntilValid() {
        assertNull(RecordWinForm(WinType.THROW, winner = 0).preview())
    }

    @Test
    fun preview_showsScoreChanges() {
        val form = RecordWinForm(WinType.THROW, winner = 0, loser = 2, faan = 5)
        assertEquals(listOf(48, 0, -48, 0), form.preview())
    }

    @Test
    fun toHand_dropsFieldsTheTypeDoesNotUse() {
        val hand = RecordWinForm(WinType.PENALTY, winner = 0, loser = 2, faan = 9).toHand(timestamp = 5L)
        assertNull(hand.winnerSeat)
        assertNull(hand.faan)
        assertEquals(2, hand.loserSeat)
        assertEquals(5L, hand.timestamp)
    }

    @Test(expected = IllegalStateException::class)
    fun toHand_invalidForm_throws() {
        RecordWinForm().toHand(timestamp = 0L)
    }

    // formatPreview

    @Test
    fun formatPreview_skipsPlayersWithNoChange() {
        val names = listOf("A", "B", "C", "D")
        assertEquals("A +48, C -48", formatPreview(listOf(48, 0, -48, 0), names))
    }

    @Test
    fun formatPreview_selfDraw_listsAllFour() {
        val names = listOf("A", "B", "C", "D")
        assertEquals(
            "A -128, B +384, C -128, D -128",
            formatPreview(listOf(-128, 384, -128, -128), names)
        )
    }
}
