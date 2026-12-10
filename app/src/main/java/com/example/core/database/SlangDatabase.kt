package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [SlangEntry::class], version = 1, exportSchema = false)
abstract class SlangDatabase : RoomDatabase() {
    abstract fun slangDao(): SlangDao

    companion object {
        @Volatile
        private var INSTANCE: SlangDatabase? = null

        fun getInstance(context: Context): SlangDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SlangDatabase::class.java,
                    "genz_slang_database.db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).slangDao().insertAll(DefaultSlangData.getInitialEntries())
                        }
                    }
                })
                .build()
                INSTANCE = instance

                // Ensure all default dictionary entries exist on startup/update
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        instance.slangDao().insertAll(DefaultSlangData.getInitialEntries())
                    } catch (_: Exception) {}
                }

                instance
            }
        }
    }
}
