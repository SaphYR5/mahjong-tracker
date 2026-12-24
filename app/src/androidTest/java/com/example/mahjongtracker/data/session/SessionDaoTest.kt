package com.example.mahjongtracker.data.session

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.SessionDatabase
import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.scoring.WinType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDaoTest {
    private lateinit var db: SessionDatabase
    private lateinit var sessionDao: SessionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SessionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        sessionDao = db.sessionDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    private suspend fun names() = sessionDao.getSessions().first().map { it.session.name }

    @Test
    fun createSession_blankName_usesSessionNumber() = runBlocking {
        sessionDao.createSession("Christmas", 1L)
        sessionDao.createSession("", 2L)
        assertEquals(listOf("Session #2", "Christmas"), names())
    }

    @Test
    fun createSession_addsFourPlayers() = runBlocking {
        sessionDao.createSession("Christmas", 1L)
        val players = sessionDao.getSessions().first().single().players
        assertEquals(listOf(0, 1, 2, 3), players.map { it.seat }.sorted())
    }

    @Test
    fun updateLastAccessed_movesSessionToTop() = runBlocking {
        val first = sessionDao.createSession("First", 1L)
        sessionDao.createSession("Second", 2L)
        assertEquals(listOf("Second", "First"), names())
        sessionDao.updateLastAccessed(first, 3L)
        assertEquals(listOf("First", "Second"), names())
    }

    @Test
    fun renameSession_changesName() = runBlocking {
        val sessionId = sessionDao.createSession("Christmas", 1L)
        sessionDao.renameSession(sessionId, "New Year")
        assertEquals("New Year", sessionDao.getSession(sessionId).first().name)
    }

    @Test
    fun renameSession_blankName_usesSessionNumber() = runBlocking {
        val sessionId = sessionDao.createSession("Christmas", 1L)
        sessionDao.renameSession(sessionId, "")
        assertEquals("Session #1", sessionDao.getSession(sessionId).first().name)
    }

    @Test
    fun deleteSession_removesOnlyThatSession() = runBlocking {
        val first = sessionDao.createSession("First", 1L)
        val second = sessionDao.createSession("Second", 2L)
        listOf(first, second).forEach { db.handDao().insert(Hand.record(it, WinType.THROW, 0, 1, 3, 1L)) }
        sessionDao.deleteSession(first)
        assertEquals(listOf("Second"), names())
        assertTrue(db.playerDao().getPlayers(first).first().isEmpty())
        assertTrue(db.handDao().getHands(first).first().isEmpty())
        assertEquals(4, db.playerDao().getPlayers(second).first().size)
        assertEquals(1, db.handDao().getHands(second).first().size)
    }

    @Test
    fun createSession_startsWithEastWind() = runBlocking {
        val sessionId = sessionDao.createSession("Christmas", 1L)
        assertEquals(Wind.EAST, sessionDao.getSession(sessionId).first().prevailingWind)
    }

    @Test
    fun updatePrevailingWind_changesOnlyThatSession() = runBlocking {
        val first = sessionDao.createSession("First", 1L)
        val second = sessionDao.createSession("Second", 2L)
        sessionDao.updatePrevailingWind(first, Wind.WEST)
        assertEquals(Wind.WEST, sessionDao.getSession(first).first().prevailingWind)
        assertEquals(Wind.EAST, sessionDao.getSession(second).first().prevailingWind)
    }

    @Test
    fun createSession_startsWithPlayer1AsDealer() = runBlocking {
        val sessionId = sessionDao.createSession("Christmas", 1L)
        assertEquals(0, sessionDao.getSession(sessionId).first().dealerSeat)
    }

    @Test
    fun updateDealer_changesOnlyThatSession() = runBlocking {
        val first = sessionDao.createSession("First", 1L)
        val second = sessionDao.createSession("Second", 2L)
        sessionDao.updateDealer(first, 3)
        assertEquals(3, sessionDao.getSession(first).first().dealerSeat)
        assertEquals(0, sessionDao.getSession(second).first().dealerSeat)
    }
}
