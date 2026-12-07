package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PrelovedItemEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ReziDatabase : RoomDatabase() {
    abstract fun reziDao(): ReziDao

    companion object {
        @Volatile
        private var INSTANCE: ReziDatabase? = null

        fun getInstance(context: Context): ReziDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReziDatabase::class.java,
                    "rezi_preloved.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
