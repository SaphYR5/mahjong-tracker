package com.example.mahjongtracker.ui.faancalculator

import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.scoring.FaanCalculator
import com.example.mahjongtracker.scoring.FaanResult
import com.example.mahjongtracker.scoring.KongWin
import com.example.mahjongtracker.scoring.WinDetails

// What has been picked so far on the Faan Calculator screen
data class FaanForm(
    val tileInput: TileInput = TileInput(),
    val winner: Int? = null,
    val selfDraw: Boolean = false,
    val concealed: Boolean = false,
    val finalTile: Boolean = false,
    val kongWin: KongWin? = null
) {
    val canBeConcealed: Boolean get() = !tileInput.hasKong

    val possibleKongWins: List<KongWin>
        get() = when {
            !selfDraw -> listOf(KongWin.ROBBING_KONG)
            tileInput.hasKong -> listOf(KongWin.WIN_BY_KONG, KongWin.WIN_BY_DOUBLE_KONG)
            else -> emptyList()
        }

    // Ignores a kong win that is no longer possible
    val currentKongWin: KongWin? get() = kongWin.takeIf { it in possibleKongWins }

    fun result(dealerSeat: Int, prevailingWind: Wind): FaanResult? {
        if (winner == null) return null
        val details = WinDetails(
            seatWind = seatWind(winner, dealerSeat),
            prevailingWind = prevailingWind,
            selfDraw = selfDraw,
            concealed = concealed && canBeConcealed,
            finalTile = finalTile,
            kongWin = currentKongWin
        )
        return FaanCalculator.calculate(tileInput.tiles, details)
    }
}

// The dealer is east, then the winds follow the order of play
fun seatWind(seat: Int, dealerSeat: Int): Wind =
    Wind.entries[(seat - dealerSeat).mod(Wind.entries.size)]
