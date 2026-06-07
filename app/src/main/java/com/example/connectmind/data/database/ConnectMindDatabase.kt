package com.example.connectmind.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MatchRecord::class], version = 2, exportSchema = false)
abstract class ConnectMindDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile private var INSTANCE: ConnectMindDatabase? = null

        fun getDatabase(context: Context): ConnectMindDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ConnectMindDatabase::class.java,
                    "connectmind_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
