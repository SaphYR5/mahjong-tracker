package com.example.mahjongtracker.ui.faancalculator

import com.example.mahjongtracker.scoring.tilesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TileInputTest {

    private fun TileInput.type(text: String) = tilesOf(text).fold(this) { input, tile -> input.press(tile) }
    private fun tile(text: String) = tilesOf(text).single()
    private fun handTile(index: Int) = SelectedTile(isFlower = false, index = index)
    private fun flowerTile(index: Int) = SelectedTile(isFlower = true, index = index)

    @Test
    fun startsWith14EmptyTilesAndNoFlowers() {
        val input = TileInput()
        assertEquals(List(14) { null }, input.hand)
        assertTrue(input.flowers.isEmpty())
        assertEquals(handTile(0), input.selected)
    }

    @Test
    fun press_fillsTileAndMovesRight() {
        val input = TileInput().type("1d 2b")
        assertEquals(listOf(tile("1d"), tile("2b"), null), input.hand.take(3))
        assertEquals(handTile(2), input.selected)
    }

    @Test
    fun press_replacesSelectedTileAndMovesRight() {
        val input = TileInput().type("123d").copy(selected = handTile(0)).type("9c")
        assertEquals(tilesOf("9c 23d"), input.hand.take(3))
        assertEquals(handTile(1), input.selected)
    }

    @Test
    fun press_whenHandIsFull_changesNothing() {
        val input = TileInput().type("123d 456d 789d 123b 44b")
        assertNull(input.selected)
        assertEquals(input, input.type("9c"))
    }

    @Test
    fun press_fifthCopy_isNotAllowed() {
        val input = TileInput().type("1111d")
        assertTrue(input.isUsedUp(tile("1d")))
        assertEquals(input, input.type("1d"))
    }

    // Flowers

    @Test
    fun pressFlower_addsToFlowersAndKeepsSelection() {
        val input = TileInput().type("1d 2f 3s")
        assertEquals(tilesOf("2f 3s"), input.flowers)
        assertEquals(handTile(1), input.selected)
        assertTrue(input.isUsedUp(tile("2f")))
    }

    @Test
    fun pressFlower_replacesSelectedFlowerAndMovesRight() {
        val input = TileInput().type("1f 2f").copy(selected = flowerTile(0)).type("4s")
        assertEquals(tilesOf("4s 2f"), input.flowers)
        assertEquals(flowerTile(1), input.selected)
    }

    @Test
    fun pressFlower_alreadyPicked_removesIt() {
        val input = TileInput().type("1d 1f 2f 3f")
        assertEquals(tilesOf("1f 3f"), input.type("2f").flowers)
        assertEquals(handTile(1), input.type("2f").selected)
    }

    @Test
    fun removingAnotherFlower_keepsTheSameFlowerSelected() {
        val input = TileInput().type("1f 2f 3f").copy(selected = flowerTile(1))
        assertEquals(flowerTile(0), input.type("1f").selected)
        assertEquals(flowerTile(1), input.type("3f").selected)
    }

    @Test
    fun pressHandTile_whenFlowerSelected_fillsFirstEmptyTile() {
        val input = TileInput().type("1d 1f").copy(selected = flowerTile(0)).type("2d")
        assertEquals(tilesOf("12d"), input.hand.take(2))
        assertEquals(tilesOf("1f"), input.flowers)
    }

    // Kongs

    @Test
    fun fourOfTheSameTile_addsAnEmptyTile() {
        val input = TileInput().type("1111d")
        assertEquals(15, input.hand.size)
        assertFalse(input.hasKong)
    }

    @Test
    fun fillingTheExtraTile_makesAKong() {
        assertTrue(TileInput().type("1111d 456d 789d 123b 44b").hasKong)
        assertFalse(TileInput().type("1111d 23d 789d 123b 44b").hasKong)
    }

    @Test
    fun fourthCopyInLastTile_selectsTheExtraTile() {
        val input = TileInput().type("111d 456d 789d 1234b 1d")
        assertEquals(handTile(14), input.selected)
    }

    // Delete

    @Test
    fun delete_removesTheLastTypedTile() {
        val input = TileInput().type("123d").delete()
        assertEquals(listOf(tile("1d"), tile("2d"), null), input.hand.take(3))
        assertEquals(handTile(2), input.selected)
        assertEquals(tilesOf("1d"), input.delete().tiles)
    }

    @Test
    fun delete_clearsTheSelectedTile() {
        val input = TileInput().type("123d").copy(selected = handTile(0)).delete()
        assertEquals(listOf(null, tile("2d"), tile("3d")), input.hand.take(3))
        assertEquals(handTile(0), input.selected)
    }

    @Test
    fun delete_whenHandIsFull_clearsTheLastTile() {
        val input = TileInput().type("123d 456d 789d 123b 44b").delete()
        assertNull(input.hand.last())
        assertEquals(handTile(13), input.selected)
    }

    @Test
    fun delete_removesTheExtraTileWhenThereIsNoKong() {
        val input = TileInput().type("1111d").delete()
        assertEquals(14, input.hand.size)
        assertEquals(tilesOf("111d"), input.tiles)
    }

    @Test
    fun delete_movesLeftThroughFlowersThenToTheHand() {
        var input = TileInput().type("12d 1f 2f 3f").copy(selected = flowerTile(1)).delete()
        assertEquals(tilesOf("1f 3f"), input.flowers)
        assertEquals(flowerTile(0), input.selected)

        input = input.delete()
        assertEquals(tilesOf("3f"), input.flowers)
        assertEquals(handTile(2), input.selected)

        input = input.delete()
        assertEquals(tilesOf("1d 3f"), input.tiles)
    }

    @Test
    fun delete_fromFlowersToAFullHand_clearsTheLastTile() {
        val input = TileInput().type("123d 456d 789d 123b 44b 1f").copy(selected = flowerTile(0)).delete()
        assertNull(input.selected)
        assertEquals(tilesOf("123d 456d 789d 123b 4b"), input.delete().tiles)
    }

    @Test
    fun delete_whenEmpty_changesNothing() {
        assertEquals(TileInput(), TileInput().delete())
    }
}
