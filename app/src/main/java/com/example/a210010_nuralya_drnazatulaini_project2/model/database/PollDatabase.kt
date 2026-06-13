package com.example.a210010_nuralya_drnazatulaini_project2.model.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PollEntity::class], version = 2, exportSchema = false)
abstract class PollDatabase : RoomDatabase() {

    abstract fun pollDao(): PollDao

    companion object {

        @Volatile
        private var INSTANCE: PollDatabase? = null

        fun getDatabase(context: Context): PollDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PollDatabase::class.java,
                    "poll_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
