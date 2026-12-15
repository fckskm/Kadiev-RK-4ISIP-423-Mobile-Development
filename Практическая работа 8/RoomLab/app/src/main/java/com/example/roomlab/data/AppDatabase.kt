package com.example.roomlab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** База данных. Экземпляр создаётся один раз (singleton) и используется всем приложением. */
@Database(entities = [Master::class, Order::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun masterDao(): MasterDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,   // Application Context: утечки Activity не будет
                    AppDatabase::class.java,
                    "autoservice.db"
                ).build().also { instance = it }
            }
    }
}
