package com.example.mahjongtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Player::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao

    companion object {
        @Volatile
        private var Instance: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, GameDatabase::class.java, "game_database")
                    .addCallback(SeedPlayersCallback)
                    .build()
                    .also { Instance = it }
            }
        }
    }

    // Runs once, when the database file is first created, to add the 4 players
    private object SeedPlayersCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            for (seat in 0..3) {
                db.execSQL(
                    "INSERT INTO players (seat, name, score) VALUES (?, ?, 0)",
                    arrayOf(seat, "Player ${seat + 1}")
                )
            }
        }
    }
}
