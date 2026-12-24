package com.example.mahjongtracker.data.session

import org.junit.Assert.assertEquals
import org.junit.Test

class WindTest {

    @Test
    fun winds_areInMahjongOrder() {
        assertEquals(listOf("East", "South", "West", "North"), Wind.entries.map { it.label })
        assertEquals(listOf("東", "南", "西", "北"), Wind.entries.map { it.symbol })
    }
}
