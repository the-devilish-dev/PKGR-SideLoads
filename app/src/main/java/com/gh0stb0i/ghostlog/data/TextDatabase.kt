package com.gh0stb0i.ghostlog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Singleton Room database that stores TextSnapshot entities.  Because
 * Room is expensive to initialise, the database uses double-checked
 * locking to ensure only one instance exists.  The database is
 * created lazily when first accessed.
 */
@Database(entities = [TextSnapshot::class], version = 1, exportSchema = false)
abstract class TextDatabase : RoomDatabase() {
    abstract fun textSnapshotDao(): TextSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: TextDatabase? = null

        /**
         * Get the singleton database instance.  If it does not already
         * exist, create a new database using the application context.
         */
        fun getInstance(context: Context): TextDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TextDatabase::class.java,
                    "text_snapshot_db"
                ).build().also { INSTANCE = it }
            }
    }
}