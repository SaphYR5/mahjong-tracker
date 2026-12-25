package com.example.mahjongtracker.scoring

import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.scoring.FaanRule.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FaanCalculatorTest {
    private val details = WinDetails(seatWind = Wind.EAST, prevailingWind = Wind.EAST)
    private val otherWinds = WinDetails(seatWind = Wind.WEST, prevailingWind = Wind.WEST)

    // Adds a flower that scores nothing, so No Flowers does not count
    private fun calculate(tiles: String, details: WinDetails = this.details, flowers: String = "4f") =
        FaanCalculator.calculate(tilesOf("$tiles $flowers"), details)

    private fun assertRules(result: FaanResult?, vararg rules: FaanRule) {
        assertEquals(rules.toList(), result?.rules)
    }

    // Examples from the rulebook

    @Test
    fun commonHand() {
        assertRules(calculate("123d 345d 678b 678c east2"), COMMON_HAND)
    }

    @Test
    fun allPongs() {
        assertRules(calculate("111b north3 555c 333b white2"), ALL_PONGS)
    }

    @Test
    fun halfFlush() {
        assertRules(calculate("111b 678b north3 east3 55b", otherWinds), HALF_FLUSH)
    }

    @Test
    fun littleThreeDragons_doesNotCountDragonMelds() {
        assertRules(calculate("green3 red3 678b 666d white2"), LITTLE_THREE_DRAGONS)
    }

    @Test
    fun littleFourWinds_doesNotCountWindMelds() {
        val result = calculate("east3 north3 south3 678b west2")
        assertRules(result, HALF_FLUSH, LITTLE_FOUR_WINDS)
        assertEquals(9, result?.total)
    }

    @Test
    fun littleFourWinds_withFourthPong_isMaxFaan() {
        val result = calculate("east3 north3 south3 555b west2")
        assertRules(result, ALL_PONGS, HALF_FLUSH, LITTLE_FOUR_WINDS)
        assertEquals(10, result?.total)
    }

    @Test
    fun fullFlush() {
        assertRules(calculate("123d 345d 444d 666d 88d"), FULL_FLUSH)
    }

    @Test
    fun bigThreeDragons_doesNotCountDragonMelds() {
        assertRules(calculate("green3 red3 white3 123d 77c"), BIG_THREE_DRAGONS)
    }

    // Other hands

    @Test
    fun chickenHand_isZeroFaan() {
        val result = calculate("123d 456b 789c 222c 55d")
        assertRules(result)
        assertEquals(0, result?.total)
    }

    @Test
    fun mixedOrphans_countsWithAllPongs() {
        assertRules(calculate("111d 999b 111c north3 99d"), ALL_PONGS, MIXED_ORPHANS)
    }

    @Test
    fun dragonMelds_eachCount() {
        assertRules(calculate("red3 white3 123d 456b 99c"), RED_DRAGON, WHITE_DRAGON)
    }

    @Test
    fun dragonPair_doesNotCount() {
        assertRules(calculate("green2 123d 456b 777c 888c"))
    }

    @Test
    fun windMeld_countsForSeatAndPrevailing() {
        val tiles = "south3 123d 456b 789c 99c"
        assertRules(calculate(tiles, WinDetails(Wind.SOUTH, Wind.EAST)), SEAT_WIND)
        assertRules(calculate(tiles, WinDetails(Wind.EAST, Wind.SOUTH)), PREVAILING_WIND)
        assertRules(calculate(tiles, WinDetails(Wind.SOUTH, Wind.SOUTH)), SEAT_WIND, PREVAILING_WIND)
        assertRules(calculate(tiles, WinDetails(Wind.EAST, Wind.EAST)))
    }

    @Test
    fun kong_countsAsPong() {
        assertRules(calculate("1111d 555b red4 222c 99c"), ALL_PONGS, RED_DRAGON)
    }

    @Test
    fun hand_withTwoReadings_usesHighestScore() {
        assertRules(calculate("111222333d 444d 55d"), ALL_PONGS, FULL_FLUSH)
    }

    @Test
    fun total_isCappedAtMaxFaan() {
        assertEquals(10, calculate("111d 333d 555d 777d 99d", details.copy(selfDraw = true))?.total)
    }

    // Flowers

    private val chickenHand = "123d 456b 789c 222c 55d"

    @Test
    fun noFlowers() {
        assertRules(calculate(chickenHand, flowers = ""), NO_FLOWERS)
    }

    @Test
    fun seatFlower_countsFlowerAndSeason() {
        assertRules(calculate(chickenHand, flowers = "1f 23s"), SEAT_FLOWER)
        assertRules(calculate(chickenHand, flowers = "1f 1s"), SEAT_FLOWER, SEAT_FLOWER)
    }

    @Test
    fun bouquet_alsoCountsSeatFlower() {
        assertRules(calculate(chickenHand, flowers = "1234s"), SEAT_FLOWER, BOUQUET)
    }

    @Test
    fun sevenOrEightFlowers_winWithoutAHand() {
        assertRules(calculate("12d", flowers = "1234f 123s"), SEVEN_FLOWERS)
        assertRules(calculate("12d", flowers = "1234f 1234s"), EIGHT_IMMORTALS)
    }

    // How the hand was won

    @Test
    fun concealedSelfDrawAndFinalTile_eachCount() {
        val win = details.copy(selfDraw = true, concealed = true, finalTile = true)
        assertRules(calculate(chickenHand, win), CONCEALED_HAND, FINAL_TILE_WIN, SELF_DRAW)
    }

    @Test
    fun concealedHand_doesNotCountWithAKong() {
        assertRules(calculate("123d 456b 789c 2222c 55d", details.copy(concealed = true)))
    }

    @Test
    fun kongWins() {
        val kongHand = "123d 456b 789c 2222c 55d"
        assertRules(calculate(chickenHand, details.copy(kongWin = KongWin.ROBBING_KONG)), ROBBING_KONG)
        assertRules(calculate(kongHand, details.copy(kongWin = KongWin.WIN_BY_KONG)), SELF_DRAW, WIN_BY_KONG)
        assertRules(
            calculate(kongHand, details.copy(selfDraw = true, kongWin = KongWin.WIN_BY_DOUBLE_KONG)),
            WIN_BY_DOUBLE_KONG
        )
    }

    // Tiles that are not a win

    @Test
    fun incompleteHand_isNotAWin() {
        assertNull(calculate("123d 456d 789b 234c 5c"))
        assertNull(calculate("123d 456d 789b 235c 55c"))
    }

    @Test
    fun invalidSequences_areNotAWin() {
        assertNull(calculate("east1 south1 west1 123d 456d 789d 55c"))
        assertNull(calculate("89d 1d 123b 456b 789b 55c"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun fiveOfTheSameTile_throws() {
        calculate("11111d 234d 567d 888d")
    }
}
