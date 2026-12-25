package com.example.mahjongtracker.scoring

enum class FaanRule(val label: String, val faan: Int) {
    COMMON_HAND("Common Hand", 1),
    ALL_PONGS("All Pongs", 3),
    HALF_FLUSH("Half Flush", 3),
    LITTLE_THREE_DRAGONS("Little Three Dragons", 5),
    LITTLE_FOUR_WINDS("Little Four Winds", 6),
    FULL_FLUSH("Full Flush", 7),
    BIG_THREE_DRAGONS("Big Three Dragons", 8),
    MIXED_ORPHANS("Mixed Orphans", 1),
    RED_DRAGON("Red Dragon", 1),
    GREEN_DRAGON("Green Dragon", 1),
    WHITE_DRAGON("White Dragon", 1),
    SEAT_WIND("Seat Wind", 1),
    PREVAILING_WIND("Prevailing Wind", 1),
    NO_FLOWERS("No Flowers", 1),
    SEAT_FLOWER("Seat Flower", 1),
    BOUQUET("Bouquet", 1),
    SEVEN_FLOWERS("Seven Flowers", 3),
    EIGHT_IMMORTALS("Eight Immortals", 8),
    CONCEALED_HAND("Concealed Hand", 1),
    SELF_DRAW("Self-Draw", 1),
    FINAL_TILE_WIN("Final Tile Win", 1),
    ROBBING_KONG("Robbing Kong", 1),
    WIN_BY_KONG("Win by Kong", 1),
    WIN_BY_DOUBLE_KONG("Win by Double-Kong", 8)
}
