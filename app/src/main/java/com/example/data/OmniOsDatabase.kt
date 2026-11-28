package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [InstalledProfileEntity::class, WorkspaceNoteEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class OmniOsDatabase : RoomDatabase() {
  abstract fun installedProfileDao(): InstalledProfileDao
  abstract fun workspaceNoteDao(): WorkspaceNoteDao

  companion object {
    @Volatile private var INSTANCE: OmniOsDatabase? = null

    fun getInstance(context: Context): OmniOsDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          OmniOsDatabase::class.java,
          "omnios_launcher.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
