package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      DonorEntity::class,
      CampEntity::class,
      CampRegistrationEntity::class,
      EmergencyRequestEntity::class,
      ContactMessageEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class LifeDropDatabase : RoomDatabase() {
  abstract fun lifeDropDao(): LifeDropDao

  companion object {
    @Volatile private var INSTANCE: LifeDropDatabase? = null

    fun getInstance(context: Context): LifeDropDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                LifeDropDatabase::class.java,
                "lifedrop_local.db",
              )
              .fallbackToDestructiveMigration(true)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
