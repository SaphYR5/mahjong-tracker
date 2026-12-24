package com.example.mahjongtracker.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mahjongtracker.data.session.Wind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val dbName = "migration_test"

    @After
    fun deleteDb() {
        context.deleteDatabase(dbName)
    }

    private fun createVersion1() {
        context.deleteDatabase(dbName)
        context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL(
                "CREATE TABLE sessions (sessionId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, lastAccessed INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE players (sessionId INTEGER NOT NULL, seat INTEGER NOT NULL, " +
                    "name TEXT NOT NULL, PRIMARY KEY(sessionId, seat))"
            )
            db.execSQL(
                "CREATE TABLE hands (handId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "sessionId INTEGER NOT NULL, type TEXT NOT NULL, " +
                    "winnerSeat INTEGER, loserSeat INTEGER, faan INTEGER, timestamp INTEGER NOT NULL, " +
                    "change0 INTEGER NOT NULL, change1 INTEGER NOT NULL, " +
                    "change2 INTEGER NOT NULL, change3 INTEGER NOT NULL)"
            )
            db.execSQL("INSERT INTO sessions VALUES (1, 'Christmas', 5)")
            db.version = 1
        }
    }

    @Test
    fun migrate1To3_keepsSessionWithDefaults() = runBlocking {
        createVersion1()
        val db = Room.databaseBuilder(context, SessionDatabase::class.java, dbName)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
        val session = db.sessionDao().getSession(1).first()
        assertEquals("Christmas", session.name)
        assertEquals(Wind.EAST, session.prevailingWind)
        assertEquals(0, session.dealerSeat)
        db.close()
    }
}
