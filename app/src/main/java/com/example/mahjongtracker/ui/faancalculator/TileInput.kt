package com.example.mahjongtracker.ui.faancalculator

import com.example.mahjongtracker.scoring.Tile

const val HAND_SIZE = 14

data class SelectedTile(val isFlower: Boolean, val index: Int)

// The tiles picked so far, where null is an empty tile
data class TileInput(
    val hand: List<Tile?> = List(HAND_SIZE) { null },
    val flowers: List<Tile> = emptyList(),
    val selected: SelectedTile? = SelectedTile(isFlower = false, index = 0)
) {
    val tiles: List<Tile> get() = hand.filterNotNull() + flowers
    val hasKong: Boolean get() = hand.filterNotNull().size > HAND_SIZE

    // The next empty tile after the hand, or null if the hand is full
    private val endOfHand: SelectedTile?
        get() = SelectedTile(isFlower = false, index = hand.indexOfLast { it != null } + 1)
            .takeIf { it.index < hand.size }

    fun isUsedUp(tile: Tile): Boolean =
        if (tile.suit.isFlower) tile in flowers else hand.count { it == tile } == 4

    // Pressing a flower that is already picked removes it
    fun press(tile: Tile): TileInput = when {
        tile in flowers -> removeFlower(flowers.indexOf(tile))
        isUsedUp(tile) -> this
        tile.suit.isFlower -> pressFlower(tile)
        else -> pressHandTile(tile)
    }

    private fun pressFlower(tile: Tile): TileInput {
        if (selected == null || !selected.isFlower) return copy(flowers = flowers + tile)
        return copy(
            flowers = flowers.replaceAt(selected.index, tile),
            selected = SelectedTile(isFlower = true, index = selected.index + 1).takeIf { it.index < flowers.size }
        )
    }

    private fun pressHandTile(tile: Tile): TileInput {
        val index = if (selected == null || selected.isFlower) hand.indexOf(null) else selected.index
        if (index == -1) return this
        val newHand = resizeForKongs(hand.replaceAt(index, tile))
        return copy(
            hand = newHand,
            selected = SelectedTile(isFlower = false, index = index + 1).takeIf { it.index < newHand.size }
        )
    }

    // Selects the flower to the left if the selected one is removed, then the hand
    private fun removeFlower(index: Int): TileInput {
        val newSelected = when {
            selected == null || !selected.isFlower || selected.index < index -> selected
            selected.index > index || index > 0 -> selected.copy(index = selected.index - 1)
            else -> endOfHand
        }
        return copy(flowers = flowers - flowers[index], selected = newSelected)
    }

    // Clears the selected tile, or the one before it if that is already empty
    fun delete(): TileInput {
        if (selected != null && selected.isFlower) return removeFlower(selected.index)
        val start = (selected ?: endOfHand)?.index ?: hand.size
        val index = if (hand.getOrNull(start) != null) start else start - 1
        if (index < 0) return this
        val newHand = resizeForKongs(hand.replaceAt(index, null))
        return copy(
            hand = newHand,
            selected = SelectedTile(isFlower = false, index = index).takeIf { newHand.getOrNull(index) == null }
        )
    }

    // Four of the same tile could be a kong, which needs one more tile
    private fun resizeForKongs(tiles: List<Tile?>): List<Tile?> {
        val size = HAND_SIZE + tiles.filterNotNull().groupBy { it }.count { it.value.size == 4 }
        val resized = tiles.toMutableList()
        while (resized.size < size) resized.add(null)
        while (resized.size > size && null in resized) resized.removeAt(resized.lastIndexOf(null))
        return resized
    }

    private fun <T> List<T>.replaceAt(index: Int, value: T): List<T> =
        mapIndexed { i, old -> if (i == index) value else old }
}
