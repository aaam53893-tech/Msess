package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalledProfileDao {
  @Query("SELECT * FROM installed_profiles ORDER BY lastBootedAt DESC")
  fun observeProfiles(): Flow<List<InstalledProfileEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: InstalledProfileEntity): Long

  @Query("UPDATE installed_profiles SET lastBootedAt = :timestamp, sha256Short = :sha256Short, detectedSignature = :signature, formFactorName = :formFactorName, osSkinName = :osSkinName WHERE id = :id")
  suspend fun updateBootStats(
    id: Long,
    timestamp: Long,
    sha256Short: String,
    signature: String,
    formFactorName: String,
    osSkinName: String,
  )

  @Query("DELETE FROM installed_profiles WHERE id = :id")
  suspend fun deleteProfile(id: Long)
}

@Dao
interface WorkspaceNoteDao {
  @Query("SELECT * FROM workspace_notes ORDER BY updatedAt DESC")
  fun observeNotes(): Flow<List<WorkspaceNoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNote(note: WorkspaceNoteEntity): Long

  @Query("DELETE FROM workspace_notes WHERE id = :id")
  suspend fun deleteNote(id: Long)
}
