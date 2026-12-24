package com.example.mahjongtracker.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreChangesTest {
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
