package com.example.mahjongtracker.data.player

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.SessionDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerDaoTest {
    private lateinit var db: SessionDatabase
    private lateinit var playerDao: PlayerDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SessionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        playerDao = db.playerDao()
        runBlocking { db.sessionDao().createSession("", 1L) }
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun newSession_hasFourDefaultPlayers() = runBlocking {
        val names = playerDao.getPlayers(1).first().map { it.name }
        assertEquals(listOf("Player 1", "Player 2", "Player 3", "Player 4"), names)
    }

    @Test
    fun getPlayer_returnsPlayerInThatSeat() = runBlocking {
        assertEquals("Player 3", playerDao.getPlayer(1, 2)?.name)
    }

    @Test
    fun getPlayer_unknownSeat_returnsNull() = runBlocking {
        assertNull(playerDao.getPlayer(1, 7))
    }

    @Test
    fun updateName_changesOnlyThatPlayer() = runBlocking {
        playerDao.updateName(1, 1, "Sam")
        val names = playerDao.getPlayers(1).first().map { it.name }
        assertEquals(listOf("Player 1", "Sam", "Player 3", "Player 4"), names)
    }
}
