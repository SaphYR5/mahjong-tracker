package com.example.mahjongtracker.scoring

private val suits = mapOf(
    'd' to Suit.DOTS,
    'b' to Suit.BAMBOO,
    'c' to Suit.CHARACTERS,
    'f' to Suit.FLOWERS,
    's' to Suit.SEASONS
)

private val honors = mapOf(
    "east" to Tile(Suit.WINDS, 1),
    "south" to Tile(Suit.WINDS, 2),
    "west" to Tile(Suit.WINDS, 3),
    "north" to Tile(Suit.WINDS, 4),
    "red" to Tile(Suit.DRAGONS, 1),
    "green" to Tile(Suit.DRAGONS, 2),
    "white" to Tile(Suit.DRAGONS, 3)
)

// Turns text like "123d 456b 99c east3 red3 1f" into tiles
fun tilesOf(text: String): List<Tile> = text.split(" ").filter { it.isNotEmpty() }.flatMap { group ->
    if (group.last().isDigit()) {
        List(group.last().digitToInt()) { honors.getValue(group.dropLast(1)) }
    } else {
        group.dropLast(1).map { Tile(suits.getValue(group.last()), it.digitToInt()) }
    }
}
