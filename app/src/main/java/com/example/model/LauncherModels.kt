package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.MacSlate
import com.example.ui.theme.PhoneTeal
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.UbuntuOrange

enum class OsFormFactor(val labelRu: String, val shortRu: String) {
  COMPUTER("Компьютер (ПК-лаунчер)", "ПК"),
  PHONE("Телефон (Мобильный лаунчер)", "Телефон"),
}

enum class OsSkin(
  val titleRu: String,
  val versionLabel: String,
  val defaultFormFactor: OsFormFactor,
  val accentColor: Color,
  val descriptionRu: String,
) {
  AERO_11(
    titleRu = "AeroDesk 11",
    versionLabel = "v11.4 Desktop",
    defaultFormFactor = OsFormFactor.COMPUTER,
    accentColor = AeroBlue,
    descriptionRu = "Современный рабочий стол с панелью задач, окнами и быстрыми кнопками",
  ),
  MAC_GLASS(
    titleRu = "AquaOS Studio",
    versionLabel = "v15.2 Glass",
    defaultFormFactor = OsFormFactor.COMPUTER,
    accentColor = MacSlate,
    descriptionRu = "Плавный рабочий стол с док-панелью и интуитивным управлением",
  ),
  UBUNTU_SHELL(
    titleRu = "Ubuntu Shell",
    versionLabel = "24.04 LTS",
    defaultFormFactor = OsFormFactor.COMPUTER,
    accentColor = UbuntuOrange,
    descriptionRu = "Мощная система с терминалом, файловым инспектором и боковым доком",
  ),
  RETRO_98(
    titleRu = "Classic PC 98",
    versionLabel = "Build 4.10",
    defaultFormFactor = OsFormFactor.COMPUTER,
    accentColor = RetroTeal,
    descriptionRu = "Классический интерфейс ПК с понятными кнопками и меню Пуск",
  ),
  PHONE_PURE(
    titleRu = "PhoneOS Pure",
    versionLabel = "Mobile 16",
    defaultFormFactor = OsFormFactor.PHONE,
    accentColor = PhoneTeal,
    descriptionRu = "Мобильный лаунчер с сеткой приложений и опциональными ПК-кнопками",
  ),
}

enum class ScreenStage {
  FILE_INSTALLER,
  SCANNING_BOOT,
  ACTIVE_LAUNCHER,
}

enum class HelperButtonsMode(val titleRu: String, val subtitleRu: String) {
  LARGE_LABELED("Крупные с подписями", "Максимально понятные ПК-кнопки для быстрой навигации"),
  STANDARD("Компактная панель", "Аккуратные кнопки управления над панелью задач"),
  HIDDEN("Скрыта", "Только стандартная панель задач / док"),
}

enum class LauncherAppId(val titleRu: String, val shortRu: String) {
  FILES("Проводник файлов", "Файлы"),
  TERMINAL("Терминал", "Консоль"),
  NOTES("Блокнот", "Заметки"),
  CALCULATOR("Калькулятор", "Кальк."),
  MONITOR("Монитор и Скан", "Монитор"),
  PHONE_HUB("Телефон и Сеть", "Связь"),
  SETTINGS("Панель управления", "Настройки"),
}

data class PendingImageSelection(
  val id: Long? = null,
  val displayName: String,
  val uriString: String?,
  val fileSizeBytes: Long,
  val mimeType: String,
  val quickSignature: String,
  val formFactor: OsFormFactor,
  val osSkin: OsSkin,
)

data class FileScanReport(
  val fileName: String,
  val uriString: String?,
  val fileSizeBytes: Long,
  val mimeType: String,
  val sha256Full: String,
  val sha256Short: String,
  val detectedSignature: String,
  val printableRatioPercent: Int,
  val previewHex: String,
  val previewText: String,
  val scanTimestamp: Long,
)

data class ScanStepInfo(
  val title: String,
  val detail: String,
  val done: Boolean,
  val active: Boolean,
)

data class ScanUiState(
  val progress: Float = 0f,
  val statusHeadline: String = "Подготовка...",
  val steps: List<ScanStepInfo> = emptyList(),
  val logs: List<String> = emptyList(),
  val report: FileScanReport? = null,
  val completed: Boolean = false,
  val errorMessage: String? = null,
)

data class WindowState(
  val appId: LauncherAppId,
  val title: String,
  val isMinimized: Boolean = false,
  val isMaximized: Boolean = false,
  val zOrder: Int = 0,
)

data class DeviceTelemetry(
  val modelName: String = "",
  val androidVersion: String = "",
  val batteryPercent: Int = 100,
  val isCharging: Boolean = false,
  val ramUsedMb: Long = 0L,
  val ramTotalMb: Long = 0L,
  val storageUsedGb: Float = 0f,
  val storageTotalGb: Float = 0f,
  val clipboardPreview: String = "",
)

data class PresetSystemPackage(
  val id: String,
  val fileName: String,
  val titleRu: String,
  val sizeLabel: String,
  val virtualSizeBytes: Long,
  val formFactor: OsFormFactor,
  val osSkin: OsSkin,
  val signature: String,
  val descriptionRu: String,
)
