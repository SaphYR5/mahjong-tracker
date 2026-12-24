package com.example.mahjongtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.SessionDao

@Database(entities = [Session::class, Player::class, Hand::class], version = 1, exportSchema = false)
abstract class SessionDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun playerDao(): PlayerDao
    abstract fun handDao(): HandDao

    companion object {
        @Volatile
        private var Instance: SessionDatabase? = null

        fun getDatabase(context: Context): SessionDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, SessionDatabase::class.java, "session_database")
                    .addCallback(SeedSessionCallback)
                    .build()
                    .also { Instance = it }
            }
        }
    }

    // Runs once, when the database file is first created, to add the first session
    internal object SeedSessionCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            db.execSQL(
                "INSERT INTO sessions (sessionId, name, lastAccessed) VALUES (1, 'Session #1', ?)",
                arrayOf(System.currentTimeMillis())
            )
            for (seat in 0..3) {
                db.execSQL(
                    "INSERT INTO players (sessionId, seat, name) VALUES (1, ?, ?)",
                    arrayOf(seat, "Player ${seat + 1}")
                )
            }
        }
    }
}
