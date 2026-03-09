package com.cursokotlin.contactapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cursokotlin.contactapp.model.Contact


@Database(entities = [Contact::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "contact_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        @Database(entities = [Contact::class], version = 1, exportSchema = false)
        abstract class AppDatabase : RoomDatabase() {
            // Esta es la función que MainActivity está intentando llamar
            abstract fun contactDao(): ContactDao
        }
    }
}