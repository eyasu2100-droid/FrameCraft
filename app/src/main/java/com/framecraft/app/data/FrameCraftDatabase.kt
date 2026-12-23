package com.framecraft.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomerEntity::class,
        ProjectEntity::class,
        WindowDesignEntity::class,
        KeyValueEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class FrameCraftDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun projectDao(): ProjectDao
    abstract fun designDao(): DesignDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var instance: FrameCraftDatabase? = null

        fun getInstance(context: Context): FrameCraftDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FrameCraftDatabase::class.java,
                    "framecraft.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
