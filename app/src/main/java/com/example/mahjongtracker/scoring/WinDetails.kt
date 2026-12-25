package com.example.mahjongtracker.scoring

import com.example.mahjongtracker.data.session.Wind

enum class KongWin {
    ROBBING_KONG,
    WIN_BY_KONG,
    WIN_BY_DOUBLE_KONG
}

// Everything about a win that the tiles do not show
data class WinDetails(
    val seatWind: Wind,
    val prevailingWind: Wind,
    val selfDraw: Boolean = false,
    val concealed: Boolean = false,
    val finalTile: Boolean = false,
    val kongWin: KongWin? = null
)
