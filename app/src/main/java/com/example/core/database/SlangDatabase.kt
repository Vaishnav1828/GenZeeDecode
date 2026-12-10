package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room database for the local expression dictionary.
 *
 * Seeding is NOT done here any more. It used to happen twice (an onCreate callback plus a
 * REPLACE-insert on every getInstance call), which raced with lookups and overwrote user edits.
 * The single seeding path is now [SlangRepository.ensureSeeded].
 */
@Database(entities = [SlangEntry::class], version = 1, exportSchema = false)
abstract class SlangDatabase : RoomDatabase() {
    abstract fun slangDao(): SlangDao

    companion object {
        @Volatile
        private var INSTANCE: SlangDatabase? = null

        fun getInstance(context: Context): SlangDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlangDatabase::class.java,
                    "genz_slang_database.db"
                )
                    // TODO: replace with real migrations before changing the schema in a release,
                    // otherwise users lose their custom entries on upgrade.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
