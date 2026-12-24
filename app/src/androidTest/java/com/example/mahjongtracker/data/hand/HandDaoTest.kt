package com.example.mahjongtracker.data.hand

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.SessionDatabase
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
class HandDaoTest {
    private lateinit var db: SessionDatabase
    private lateinit var handDao: HandDao

    private val throwHand = Hand.record(1, WinType.THROW, winner = 0, loser = 1, faan = 3, timestamp = 1L)
    private val selfDrawHand = Hand.record(1, WinType.SELF_DRAW, winner = 2, loser = null, faan = 10, timestamp = 2L)

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SessionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        handDao = db.handDao()
        runBlocking { db.sessionDao().createSession("", 1L) }
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun totals_areZeroWithNoHands() = runBlocking {
        assertEquals(listOf(0, 0, 0, 0), handDao.getTotals(1).first().asList())
    }

    @Test
    fun totals_sumAllHands() = runBlocking {
        handDao.insert(throwHand)
        handDao.insert(selfDrawHand)
        assertEquals(listOf(-112, -144, 384, -128), handDao.getTotals(1).first().asList())
    }

    @Test
    fun getHands_newestFirst() = runBlocking {
        handDao.insert(throwHand)
        handDao.insert(selfDrawHand)
        val types = handDao.getHands(1).first().map { it.type }
        assertEquals(listOf(WinType.SELF_DRAW, WinType.THROW), types)
    }

    @Test
    fun deleteHand_removesOnlyThatHand() = runBlocking {
        val throwId = handDao.insert(throwHand).toInt()
        handDao.insert(selfDrawHand)
        handDao.deleteHand(throwId)
        val hands = handDao.getHands(1).first()
        assertEquals(1, hands.size)
        assertEquals(WinType.SELF_DRAW, hands[0].type)
    }

    @Test
    fun deleteHand_updatesTotals() = runBlocking {
        val throwId = handDao.insert(throwHand).toInt()
        handDao.insert(selfDrawHand)
        handDao.deleteHand(throwId)
        assertEquals(listOf(-128, -128, 384, -128), handDao.getTotals(1).first().asList())
    }

    @Test
    fun deleteAll_resetsTotalsToZero() = runBlocking {
        handDao.insert(throwHand)
        handDao.insert(selfDrawHand)
        handDao.deleteAll(1)
        assertTrue(handDao.getHands(1).first().isEmpty())
        assertEquals(listOf(0, 0, 0, 0), handDao.getTotals(1).first().asList())
    }

    @Test
    fun deleteAll_keepsPlayers() = runBlocking {
        db.playerDao().updateName(1, 0, "Sam")
        handDao.insert(throwHand)
        handDao.deleteAll(1)
        val names = db.playerDao().getPlayers(1).first().map { it.name }
        assertEquals(listOf("Sam", "Player 2", "Player 3", "Player 4"), names)
    }

    @Test
    fun hands_areKeptSeparateBetweenSessions() = runBlocking {
        handDao.insert(throwHand)
        handDao.insert(selfDrawHand.copy(sessionId = 2))
        assertEquals(listOf(16, -16, 0, 0), handDao.getTotals(1).first().asList())
        assertEquals(listOf(-128, -128, 384, -128), handDao.getTotals(2).first().asList())
        handDao.deleteAll(1)
        assertEquals(1, handDao.getHands(2).first().size)
    }
}
