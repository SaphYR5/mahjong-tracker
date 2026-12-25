package com.example.mahjongtracker.scoring

enum class Suit(val size: Int) {
    DOTS(9),
    BAMBOO(9),
    CHARACTERS(9),
    WINDS(4), // east, south, west, north
    DRAGONS(3), // red, green, white
    FLOWERS(4),
    SEASONS(4);

    val isHonor: Boolean get() = this == WINDS || this == DRAGONS
    val isFlower: Boolean get() = this == FLOWERS || this == SEASONS
}

// Number is the position in the suit, starting from 1
data class Tile(val suit: Suit, val number: Int) {
    init {
        require(number in 1..suit.size) { "$suit number must be from 1 to ${suit.size}, was $number" }
    }
}
