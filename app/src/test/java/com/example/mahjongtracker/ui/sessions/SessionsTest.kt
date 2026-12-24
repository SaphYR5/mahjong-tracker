package com.example.mahjongtracker.ui.sessions

import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.SessionWithPlayers
import java.util.GregorianCalendar
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionsTest {
    private val christmas = GregorianCalendar(2026, 11, 25).timeInMillis

    @Test
    fun toSessionsUiState_showsNameDateAndPlayers() {
        val players = listOf(Player(3, 1, "B"), Player(3, 0, "A"), Player(3, 3, "D"), Player(3, 2, "C"))
        val session = SessionWithPlayers(Session(3, "Christmas", christmas), players)
        val item = toSessionsUiState(listOf(session)).sessions.single()
        assertEquals(SessionItem(3, "Christmas", formatDate(christmas), "A, B, C, D"), item)
    }

    @Test
    fun toSessionsUiState_keepsOrder() {
        val sessions = listOf(2, 1).map { SessionWithPlayers(Session(it, "Session #$it", 0L), emptyList()) }
        assertEquals(listOf(2, 1), toSessionsUiState(sessions).sessions.map { it.sessionId })
    }
}
