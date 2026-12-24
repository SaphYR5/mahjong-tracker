package com.example.mahjongtracker.ui.editplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerNameTest {

    @Test
    fun isValidName_acceptsNormalName() {
        assertTrue(isValidName("Sam"))
    }

    @Test
    fun isValidName_rejectsEmptyAndBlank() {
        assertFalse(isValidName(""))
        assertFalse(isValidName("   "))
    }

    @Test
    fun limitName_keepsShortNames() {
        assertEquals("Sam", limitName("Sam"))
    }

    @Test
    fun limitName_cutsToMaxLength() {
        assertEquals("abcdefghijkl", limitName("abcdefghijklmnop"))
        assertEquals(MAX_NAME_LENGTH, limitName("x".repeat(50)).length)
    }
}
