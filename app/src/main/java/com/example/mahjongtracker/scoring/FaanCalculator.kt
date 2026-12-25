package com.example.mahjongtracker.scoring

import com.example.mahjongtracker.data.session.Wind

data class FaanResult(val rules: List<FaanRule>) {
    val total: Int = rules.sumOf { it.faan }.coerceAtMost(ScoreCalculator.MAX_FAAN)
}

object FaanCalculator {
    private const val MELD_COUNT = 4

    // Returns the highest scoring way to read the tiles, or null if they are not a win
    fun calculate(tiles: List<Tile>, details: WinDetails): FaanResult? {
        requireValidTiles(tiles)
        val (flowers, hand) = tiles.partition { it.suit.isFlower }

        val handWins = findWinningHands(hand).map { winningHand ->
            handRules(hand, winningHand, details) + flowerRules(flowers, details.seatWind) +
                winRules(winningHand, details)
        }
        return (handWins + flowerWins(flowers))
            .maxByOrNull { rules -> rules.sumOf { it.faan } }
            ?.let { FaanResult(it) }
    }

    private fun handRules(tiles: List<Tile>, hand: WinningHand, details: WinDetails): List<FaanRule> = buildList {
        val pongs = hand.melds.filter { it.distinct().size == 1 }.map { it.first() }
        val suits = tiles.map { it.suit }.toSet()

        if (pongs.isEmpty()) add(FaanRule.COMMON_HAND)
        if (pongs.size == MELD_COUNT) add(FaanRule.ALL_PONGS)
        if (suits.count { !it.isHonor } == 1) {
            add(if (suits.size == 1) FaanRule.FULL_FLUSH else FaanRule.HALF_FLUSH)
        }
        if (tiles.all { it.suit.isHonor || it.number == 1 || it.number == 9 }) add(FaanRule.MIXED_ORPHANS)

        addAll(dragonRules(pongs, hand.pair))
        addAll(windRules(pongs, hand.pair, details))
    }

    private fun dragonRules(pongs: List<Tile>, pair: Tile): List<FaanRule> {
        val dragons = pongs.filter { it.suit == Suit.DRAGONS }
        return when {
            dragons.size == 3 -> listOf(FaanRule.BIG_THREE_DRAGONS)
            dragons.size == 2 && pair.suit == Suit.DRAGONS -> listOf(FaanRule.LITTLE_THREE_DRAGONS)
            else -> dragons.map {
                when (it.number) {
                    1 -> FaanRule.RED_DRAGON
                    2 -> FaanRule.GREEN_DRAGON
                    else -> FaanRule.WHITE_DRAGON
                }
            }
        }
    }

    private fun windRules(pongs: List<Tile>, pair: Tile, details: WinDetails): List<FaanRule> {
        val winds = pongs.filter { it.suit == Suit.WINDS }.map { it.number }
        if (winds.size == 3 && pair.suit == Suit.WINDS) return listOf(FaanRule.LITTLE_FOUR_WINDS)
        return buildList {
            if (details.seatWind.number in winds) add(FaanRule.SEAT_WIND)
            if (details.prevailingWind.number in winds) add(FaanRule.PREVAILING_WIND)
        }
    }

    private fun flowerRules(flowers: List<Tile>, seatWind: Wind): List<FaanRule> = buildList {
        if (flowers.isEmpty()) add(FaanRule.NO_FLOWERS)
        flowers.filter { it.number == seatWind.number }.forEach { _ -> add(FaanRule.SEAT_FLOWER) }
        flowers.groupBy { it.suit }.filter { (suit, tiles) -> tiles.size == suit.size }
            .forEach { _ -> add(FaanRule.BOUQUET) }
    }

    // Seven or eight flowers win without looking at the hand
    private fun flowerWins(flowers: List<Tile>): List<List<FaanRule>> = when (flowers.size) {
        7 -> listOf(listOf(FaanRule.SEVEN_FLOWERS))
        8 -> listOf(listOf(FaanRule.EIGHT_IMMORTALS))
        else -> emptyList()
    }

    private fun winRules(hand: WinningHand, details: WinDetails): List<FaanRule> = buildList {
        val hasKong = hand.melds.any { it.size == 4 } // kongs are always open

        if (details.concealed && !hasKong) add(FaanRule.CONCEALED_HAND)
        if (details.finalTile) add(FaanRule.FINAL_TILE_WIN)
        when (details.kongWin) {
            null -> if (details.selfDraw) add(FaanRule.SELF_DRAW)
            KongWin.ROBBING_KONG -> add(FaanRule.ROBBING_KONG)
            KongWin.WIN_BY_KONG -> {
                add(FaanRule.SELF_DRAW)
                add(FaanRule.WIN_BY_KONG)
            }
            KongWin.WIN_BY_DOUBLE_KONG -> add(FaanRule.WIN_BY_DOUBLE_KONG)
        }
    }

    private data class WinningHand(val pair: Tile, val melds: List<List<Tile>>)

    // Tries every pair, then every way to split the rest into 4 melds
    private fun findWinningHands(tiles: List<Tile>): List<WinningHand> {
        val sorted = tiles.sortedWith(compareBy({ it.suit }, { it.number }))
        return sorted.distinct()
            .filter { tile -> sorted.count { it == tile } >= 2 }
            .flatMap { pair -> splitIntoMelds(sorted - pair - pair, MELD_COUNT).map { WinningHand(pair, it) } }
    }

    private fun splitIntoMelds(tiles: List<Tile>, meldsLeft: Int): List<List<List<Tile>>> {
        if (meldsLeft == 0) return if (tiles.isEmpty()) listOf(emptyList()) else emptyList()
        if (tiles.isEmpty()) return emptyList()

        return possibleMelds(tiles).flatMap { meld ->
            val rest = meld.fold(tiles) { left, tile -> left - tile }
            splitIntoMelds(rest, meldsLeft - 1).map { listOf(meld) + it }
        }
    }

    // Every pong, kong or sequence that uses the first tile
    private fun possibleMelds(tiles: List<Tile>): List<List<Tile>> = buildList {
        val first = tiles.first()
        val copies = tiles.count { it == first }
        if (copies >= 3) add(List(3) { first })
        if (copies == 4) add(List(4) { first })

        if (!first.suit.isHonor && first.number <= first.suit.size - 2) {
            val sequence = List(3) { Tile(first.suit, first.number + it) }
            if (tiles.containsAll(sequence)) add(sequence)
        }
    }

    private fun requireValidTiles(tiles: List<Tile>) {
        tiles.groupBy { it }.forEach { (tile, copies) ->
            val limit = if (tile.suit.isFlower) 1 else 4
            require(copies.size <= limit) { "there can only be $limit of $tile, was ${copies.size}" }
        }
    }

    // Matches the numbers of wind tiles and flowers
    private val Wind.number: Int get() = ordinal + 1
}
