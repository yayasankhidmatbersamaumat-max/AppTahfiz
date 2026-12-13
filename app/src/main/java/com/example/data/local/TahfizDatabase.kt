package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [AyatProgressEntity::class, SetoranRecordingEntity::class, ParentSettingsEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class TahfizDatabase : RoomDatabase() {
  abstract fun tahfizDao(): TahfizDao

  companion object {
    @Volatile private var instance: TahfizDatabase? = null

    fun getInstance(context: Context): TahfizDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                TahfizDatabase::class.java,
                "tahfiz_cilik_db",
              )
              .build()
              .also { instance = it }
        }
  }
}
