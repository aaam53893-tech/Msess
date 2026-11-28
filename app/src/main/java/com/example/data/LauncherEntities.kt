package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "installed_profiles")
data class InstalledProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val displayName: String,
  val fileName: String,
  val uriString: String?,
  val fileSizeBytes: Long,
  val mimeType: String,
  val detectedSignature: String,
  val sha256Short: String,
  val formFactorName: String,
  val osSkinName: String,
  val createdAt: Long = System.currentTimeMillis(),
  val lastBootedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "workspace_notes")
data class WorkspaceNoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val content: String,
  val updatedAt: Long = System.currentTimeMillis(),
)
