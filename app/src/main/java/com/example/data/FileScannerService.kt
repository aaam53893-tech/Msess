package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.FileScanReport
import com.example.model.OsFormFactor
import com.example.model.OsSkin
import com.example.model.PendingImageSelection
import com.example.model.PresetSystemPackage
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PresetPackages {
  val items: List<PresetSystemPackage> = listOf(
    PresetSystemPackage(
      id = "preset_aerodesk_11",
      fileName = "AeroDesk_11_Pro_x64.iso",
      titleRu = "AeroDesk 11 Pro (ПК)",
      sizeLabel = "4.2 ГБ образ",
      virtualSizeBytes = 4_294_967_296L,
      formFactor = OsFormFactor.COMPUTER,
      osSkin = OsSkin.AERO_11,
      signature = "ISO-9660 Bootable Desktop Image",
      descriptionRu = "Полноценный рабочий стол с окнами, панелью задач, меню Пуск и ПК-кнопками",
    ),
    PresetSystemPackage(
      id = "preset_macos_studio",
      fileName = "AquaOS_15_Studio.dmg",
      titleRu = "AquaOS Studio (ПК)",
      sizeLabel = "3.8 ГБ образ",
      virtualSizeBytes = 3_865_470_566L,
      formFactor = OsFormFactor.COMPUTER,
      osSkin = OsSkin.MAC_GLASS,
      signature = "APFS / DMG System Container",
      descriptionRu = "Элегантный стеклянный рабочий стол с удобной навигацией и доком",
    ),
    PresetSystemPackage(
      id = "preset_ubuntu_24",
      fileName = "Ubuntu_24_04_Desktop.img",
      titleRu = "Ubuntu Shell 24.04 (ПК)",
      sizeLabel = "2.9 ГБ образ",
      virtualSizeBytes = 2_912_345_600L,
      formFactor = OsFormFactor.COMPUTER,
      osSkin = OsSkin.UBUNTU_SHELL,
      signature = "EXT4 / SquashFS Linux Image",
      descriptionRu = "Система с терминалом, инспектором файлов и панелью разработчика",
    ),
    PresetSystemPackage(
      id = "preset_retro_98",
      fileName = "Classic_PC_98_SE.bin",
      titleRu = "Classic PC 98 (ПК)",
      sizeLabel = "640 МБ образ",
      virtualSizeBytes = 671_088_640L,
      formFactor = OsFormFactor.COMPUTER,
      osSkin = OsSkin.RETRO_98,
      signature = "FAT32 Classic Boot Sector",
      descriptionRu = "Классическая компьютерная среда с крупными и интуитивными кнопками",
    ),
    PresetSystemPackage(
      id = "preset_phone_pure",
      fileName = "PhoneOS_16_Pure.rom",
      titleRu = "PhoneOS 16 Pure (Телефон)",
      sizeLabel = "1.8 ГБ ROM",
      virtualSizeBytes = 1_845_493_760L,
      formFactor = OsFormFactor.PHONE,
      osSkin = OsSkin.PHONE_PURE,
      signature = "Android / Mobile System ROM",
      descriptionRu = "Быстрый мобильный лаунчер с сеткой приложений и удобными ПК-кнопками",
    ),
  )
}

class FileScannerService(private val context: Context) {

  suspend fun inspectUriMetadata(uri: Uri): PendingImageSelection = withContext(Dispatchers.IO) {
    runCatching {
      context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }

    var fileName = "unknown_file.bin"
    var fileSize = 0L

    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
      val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
      if (cursor.moveToFirst()) {
        if (nameIndex >= 0) fileName = cursor.getString(nameIndex) ?: fileName
        if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) fileSize = cursor.getLong(sizeIndex)
      }
    }

    val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
    val headerBytes = ByteArray(512)
    var readCount = 0
    runCatching {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        readCount = stream.read(headerBytes).coerceAtLeast(0)
      }
    }

    val signature = detectSignature(fileName, mimeType, headerBytes.copyOf(readCount))
    val suggestedFormFactor = suggestFormFactor(fileName, mimeType, signature)
    val suggestedSkin = when (suggestedFormFactor) {
      OsFormFactor.PHONE -> OsSkin.PHONE_PURE
      OsFormFactor.COMPUTER -> when {
        fileName.endsWith(".dmg", true) -> OsSkin.MAC_GLASS
        fileName.endsWith(".sh", true) || fileName.endsWith(".deb", true) || fileName.contains("linux", true) -> OsSkin.UBUNTU_SHELL
        fileName.endsWith(".bin", true) || fileName.endsWith(".rom", true) -> OsSkin.RETRO_98
        else -> OsSkin.AERO_11
      }
    }

    PendingImageSelection(
      displayName = fileName,
      uriString = uri.toString(),
      fileSizeBytes = fileSize,
      mimeType = mimeType,
      quickSignature = signature,
      formFactor = suggestedFormFactor,
      osSkin = suggestedSkin,
    )
  }

  suspend fun scanSelection(
    selection: PendingImageSelection,
    onProgress: suspend (Float, String) -> Unit,
  ): FileScanReport = withContext(Dispatchers.IO) {
    val digest = MessageDigest.getInstance("SHA-256")
    val firstChunk = ByteArray(256)
    var firstChunkLen = 0
    var totalRead = 0L
    var printableCount = 0L
    var sampledForRatio = 0L

    val uriStr = selection.uriString
    if (uriStr != null) {
      val uri = Uri.parse(uriStr)
      val expectedTotal = selection.fileSizeBytes.coerceAtLeast(1L)
      val buffer = ByteArray(64 * 1024)

      val opened = runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
      if (opened != null) {
        opened.use { stream ->
          while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
            if (firstChunkLen < firstChunk.size) {
              val copyLen = minOf(read, firstChunk.size - firstChunkLen)
              System.arraycopy(buffer, 0, firstChunk, firstChunkLen, copyLen)
              firstChunkLen += copyLen
            }
            if (sampledForRatio < 65_536L) {
              for (i in 0 until read) {
                val b = buffer[i].toInt() and 0xFF
                if (b in 32..126 || b == 9 || b == 10 || b == 13) printableCount++
                sampledForRatio++
                if (sampledForRatio >= 65_536L) break
              }
            }
            totalRead += read
            // Cap ultra-huge multi-GB streaming scan at 32 MB for snappy UX while scanning real bytes
            if (totalRead >= 32L * 1024L * 1024L) {
              onProgress(0.85f, "Просканировано первых 32 МБ потока (${formatBytes(totalRead)})")
              break
            }
            val pct = (totalRead.toFloat() / expectedTotal.toFloat()).coerceIn(0.05f, 0.85f)
            onProgress(pct, "Чтение блоков: ${formatBytes(totalRead)}")
          }
        }
      } else {
        // Fallback if URI permission expired on older device
        val fallbackSeed = "${selection.displayName}|${selection.fileSizeBytes}|${selection.mimeType}".toByteArray()
        digest.update(fallbackSeed)
        firstChunkLen = minOf(fallbackSeed.size, firstChunk.size)
        System.arraycopy(fallbackSeed, 0, firstChunk, 0, firstChunkLen)
        totalRead = selection.fileSizeBytes
      }
    } else {
      // Built-in virtual OS image manifest scan
      val manifestText = buildString {
        appendLine("OMNIOS_IMAGE_HEADER v2.4")
        appendLine("PACKAGE=${selection.displayName}")
        appendLine("FORM_FACTOR=${selection.formFactor.name}")
        appendLine("SKIN=${selection.osSkin.name}")
        appendLine("SIGNATURE=${selection.quickSignature}")
        appendLine("MODULES=KERNEL,WINDOW_WM,FILE_VFS,PC_CONTROLS,PHONE_BRIDGE")
      }
      val bytes = manifestText.toByteArray()
      digest.update(bytes)
      firstChunkLen = minOf(bytes.size, firstChunk.size)
      System.arraycopy(bytes, 0, firstChunk, 0, firstChunkLen)
      totalRead = selection.fileSizeBytes
      printableCount = bytes.size.toLong()
      sampledForRatio = bytes.size.toLong()
      onProgress(0.75f, "Проверка виртуальной разметки образа (${formatBytes(totalRead)})")
    }

    val hashBytes = digest.digest()
    val shaFull = hashBytes.joinToString("") { "%02x".format(it) }
    val shaShort = shaFull.take(12).uppercase()

    val headerSlice = firstChunk.copyOf(firstChunkLen)
    val signature = if (uriStr != null) {
      detectSignature(selection.displayName, selection.mimeType, headerSlice)
    } else {
      selection.quickSignature
    }

    val printableRatio = if (sampledForRatio > 0L) {
      ((printableCount * 100L) / sampledForRatio).toInt().coerceIn(0, 100)
    } else 0

    val previewHex = headerSlice.take(96).chunked(8).joinToString("\n") { row ->
      row.joinToString(" ") { b -> "%02X".format(b) }
    }.ifEmpty { "00 00 00 00 (Пустой файл)" }

    val previewText = headerSlice.map { b ->
      val code = b.toInt() and 0xFF
      if (code in 32..126 || code == 10 || code == 13) code.toChar() else '.'
    }.joinToString("")

    FileScanReport(
      fileName = selection.displayName,
      uriString = selection.uriString,
      fileSizeBytes = if (selection.fileSizeBytes > 0L) selection.fileSizeBytes else totalRead,
      mimeType = selection.mimeType,
      sha256Full = shaFull,
      sha256Short = shaShort,
      detectedSignature = signature,
      printableRatioPercent = printableRatio,
      previewHex = previewHex,
      previewText = previewText,
      scanTimestamp = System.currentTimeMillis(),
    )
  }

  private fun detectSignature(fileName: String, mimeType: String, header: ByteArray): String {
    if (header.size >= 4 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()) {
      return when {
        fileName.endsWith(".apk", true) -> "ZIP / Android Package (APK)"
        fileName.endsWith(".jar", true) -> "ZIP / Java Archive (JAR)"
        fileName.endsWith(".docx", true) || fileName.endsWith(".xlsx", true) -> "ZIP / Office Document"
        else -> "PKZIP Archive Container"
      }
    }
    if (header.size >= 4 && header[0] == 0x7F.toByte() && header[1] == 'E'.code.toByte() && header[2] == 'L'.code.toByte() && header[3] == 'F'.code.toByte()) {
      return "ELF Binary / Linux System"
    }
    if (header.size >= 2 && header[0] == 'M'.code.toByte() && header[1] == 'Z'.code.toByte()) {
      return "PE / MZ Windows Executable"
    }
    if (header.size >= 4 && header[0] == '%'.code.toByte() && header[1] == 'P'.code.toByte() && header[2] == 'D'.code.toByte() && header[3] == 'F'.code.toByte()) {
      return "PDF Portable Document"
    }
    if (header.size >= 4 && header[0] == 0x89.toByte() && header[1] == 'P'.code.toByte() && header[2] == 'N'.code.toByte() && header[3] == 'G'.code.toByte()) {
      return "PNG Raster Asset"
    }
    if (header.size >= 3 && header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() && header[2] == 0xFF.toByte()) {
      return "JPEG Media Image"
    }
    if (header.size >= 2 && header[0] == 0x1F.toByte() && header[1] == 0x8B.toByte()) {
      return "GZIP Compressed Tarball"
    }
    if (header.size >= 16 && String(header.copyOf(15)).startsWith("SQLite format 3")) {
      return "SQLite 3 Database"
    }
    val trimmed = String(header).trimStart()
    if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
      return "JSON System / Config File"
    }
    if (trimmed.startsWith("#!")) {
      return "Shell / Boot Script"
    }
    if (fileName.endsWith(".iso", true)) return "ISO-9660 Disk Image"
    if (fileName.endsWith(".img", true)) return "Raw Disk / System Image (.img)"
    if (fileName.endsWith(".rom", true)) return "System Firmware ROM"
    if (mimeType.startsWith("text/")) return "UTF-8 Plain Text / Config"
    return "Universal Binary / Data File"
  }

  private fun suggestFormFactor(fileName: String, mimeType: String, signature: String): OsFormFactor {
    val lower = fileName.lowercase()
    return when {
      lower.endsWith(".apk") || lower.endsWith(".rom") || lower.contains("phone") || lower.contains("android") || lower.contains("mobile") ->
        OsFormFactor.PHONE
      signature.contains("Android") -> OsFormFactor.PHONE
      mimeType.startsWith("image/") || mimeType.startsWith("audio/") -> OsFormFactor.PHONE
      else -> OsFormFactor.COMPUTER
    }
  }

  companion object {
    fun formatBytes(bytes: Long): String {
      if (bytes <= 0L) return "0 Б"
      val kb = bytes / 1024.0
      val mb = kb / 1024.0
      val gb = mb / 1024.0
      return when {
        gb >= 1.0 -> String.format("%.2f ГБ", gb)
        mb >= 1.0 -> String.format("%.1f МБ", mb)
        kb >= 1.0 -> String.format("%.1f КБ", kb)
        else -> "$bytes Б"
      }
    }
  }
}
