package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceTelemetryHelper
import com.example.data.FileScannerService
import com.example.data.InstalledProfileEntity
import com.example.data.LauncherPreferencesRepository
import com.example.data.LauncherSettings
import com.example.data.OmniOsDatabase
import com.example.data.PresetPackages
import com.example.data.WorkspaceNoteEntity
import com.example.model.DeviceTelemetry
import com.example.model.FileScanReport
import com.example.model.HelperButtonsMode
import com.example.model.LauncherAppId
import com.example.model.OsFormFactor
import com.example.model.OsSkin
import com.example.model.PendingImageSelection
import com.example.model.PresetSystemPackage
import com.example.model.ScanStepInfo
import com.example.model.ScanUiState
import com.example.model.ScreenStage
import com.example.model.WindowState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OmniOsViewModel(application: Application) : AndroidViewModel(application) {

  private val db = OmniOsDatabase.getInstance(application)
  private val profileDao = db.installedProfileDao()
  private val noteDao = db.workspaceNoteDao()
  private val prefsRepo = LauncherPreferencesRepository(application)
  private val scanner = FileScannerService(application)
  private val telemetryHelper = DeviceTelemetryHelper(application)

  val installedProfiles: StateFlow<List<InstalledProfileEntity>> =
    profileDao.observeProfiles().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val workspaceNotes: StateFlow<List<WorkspaceNoteEntity>> =
    noteDao.observeNotes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val launcherSettings: StateFlow<LauncherSettings> =
    prefsRepo.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LauncherSettings())

  private val _stage = MutableStateFlow(ScreenStage.FILE_INSTALLER)
  val stage: StateFlow<ScreenStage> = _stage.asStateFlow()

  private val _pendingSelection = MutableStateFlow<PendingImageSelection?>(
    PresetPackages.items.first().let { pkg ->
      PendingImageSelection(
        displayName = pkg.fileName,
        uriString = null,
        fileSizeBytes = pkg.virtualSizeBytes,
        mimeType = "application/x-iso9660-image",
        quickSignature = pkg.signature,
        formFactor = pkg.formFactor,
        osSkin = pkg.osSkin,
      )
    }
  )
  val pendingSelection: StateFlow<PendingImageSelection?> = _pendingSelection.asStateFlow()

  private val _scanUiState = MutableStateFlow(ScanUiState())
  val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

  private val _activeReport = MutableStateFlow<FileScanReport?>(null)
  val activeReport: StateFlow<FileScanReport?> = _activeReport.asStateFlow()

  private val _activeFormFactor = MutableStateFlow(OsFormFactor.COMPUTER)
  val activeFormFactor: StateFlow<OsFormFactor> = _activeFormFactor.asStateFlow()

  private val _activeOsSkin = MutableStateFlow(OsSkin.AERO_11)
  val activeOsSkin: StateFlow<OsSkin> = _activeOsSkin.asStateFlow()

  private val _openWindows = MutableStateFlow<List<WindowState>>(emptyList())
  val openWindows: StateFlow<List<WindowState>> = _openWindows.asStateFlow()

  private val _startMenuOpen = MutableStateFlow(false)
  val startMenuOpen: StateFlow<Boolean> = _startMenuOpen.asStateFlow()

  private val _taskSwitcherOpen = MutableStateFlow(false)
  val taskSwitcherOpen: StateFlow<Boolean> = _taskSwitcherOpen.asStateFlow()

  private val _searchOpen = MutableStateFlow(false)
  val searchOpen: StateFlow<Boolean> = _searchOpen.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _clipboardSheetOpen = MutableStateFlow(false)
  val clipboardSheetOpen: StateFlow<Boolean> = _clipboardSheetOpen.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  private val _deviceTelemetry = MutableStateFlow(telemetryHelper.readTelemetry())
  val deviceTelemetry: StateFlow<DeviceTelemetry> = _deviceTelemetry.asStateFlow()

  private val _terminalLines = MutableStateFlow(
    listOf(
      "OmniOS Shell v2.4 [ARM64 Virtual Environment]",
      "Введите 'help' или нажмите кнопку команды ниже.",
    )
  )
  val terminalLines: StateFlow<List<String>> = _terminalLines.asStateFlow()

  private val _calcExpression = MutableStateFlow("")
  val calcExpression: StateFlow<String> = _calcExpression.asStateFlow()

  private val _calcDisplay = MutableStateFlow("0")
  val calcDisplay: StateFlow<String> = _calcDisplay.asStateFlow()

  private var nextZOrder = 1
  private var scanJob: Job? = null

  fun onCustomFilePicked(uri: Uri) {
    viewModelScope.launch {
      val inspected = scanner.inspectUriMetadata(uri)
      _pendingSelection.value = inspected
      showMessage("Файл выбран: ${inspected.displayName}")
    }
  }

  fun pickAndBootFile(uri: Uri) {
    viewModelScope.launch {
      val inspected = scanner.inspectUriMetadata(uri)
      _pendingSelection.value = inspected
      activateAndScanSelection()
    }
  }

  fun selectPresetPackage(pkg: PresetSystemPackage) {
    _pendingSelection.value = PendingImageSelection(
      displayName = pkg.fileName,
      uriString = null,
      fileSizeBytes = pkg.virtualSizeBytes,
      mimeType = "application/x-system-image",
      quickSignature = pkg.signature,
      formFactor = pkg.formFactor,
      osSkin = pkg.osSkin,
    )
  }

  fun selectSavedProfile(profile: InstalledProfileEntity) {
    val formFactor = runCatching { OsFormFactor.valueOf(profile.formFactorName) }.getOrDefault(OsFormFactor.COMPUTER)
    val skin = runCatching { OsSkin.valueOf(profile.osSkinName) }.getOrDefault(OsSkin.AERO_11)
    _pendingSelection.value = PendingImageSelection(
      id = profile.id,
      displayName = profile.fileName,
      uriString = profile.uriString,
      fileSizeBytes = profile.fileSizeBytes,
      mimeType = profile.mimeType,
      quickSignature = profile.detectedSignature,
      formFactor = formFactor,
      osSkin = skin,
    )
  }

  fun deleteSavedProfile(id: Long) {
    viewModelScope.launch {
      profileDao.deleteProfile(id)
      showMessage("Образ удалён из списка")
    }
  }

  fun updateSelectionFormFactor(formFactor: OsFormFactor) {
    _pendingSelection.update { current ->
      current?.copy(
        formFactor = formFactor,
        osSkin = if (formFactor == OsFormFactor.PHONE && current.osSkin.defaultFormFactor == OsFormFactor.COMPUTER) {
          OsSkin.PHONE_PURE
        } else if (formFactor == OsFormFactor.COMPUTER && current.osSkin == OsSkin.PHONE_PURE) {
          OsSkin.AERO_11
        } else {
          current.osSkin
        },
      )
    }
  }

  fun updateSelectionOsSkin(skin: OsSkin) {
    _pendingSelection.update { current ->
      current?.copy(osSkin = skin, formFactor = skin.defaultFormFactor)
    }
  }

  fun activateAndScanSelection() {
    val selection = _pendingSelection.value ?: return
    scanJob?.cancel()
    _stage.value = ScreenStage.SCANNING_BOOT

    val initialSteps = listOf(
      ScanStepInfo("Проверка заголовка файла", "Определение формата и сигнатуры", done = false, active = true),
      ScanStepInfo("Глубокое сканирование SHA-256", "Чтение блоков и проверка целостности", done = false, active = false),
      ScanStepInfo("Монтирование файловой системы", "Подготовка виртуального раздела", done = false, active = false),
      ScanStepInfo("Запуск оболочки и ПК-кнопок", "Инициализация интерфейса ${selection.osSkin.titleRu}", done = false, active = false),
    )

    _scanUiState.value = ScanUiState(
      progress = 0.05f,
      statusHeadline = "Анализ файла ${selection.displayName}...",
      steps = initialSteps,
      logs = listOf(
        "[BOOT] Инициализация загрузчика OmniOS...",
        "[FILE] Объект: ${selection.displayName} (${FileScannerService.formatBytes(selection.fileSizeBytes)})",
      ),
    )

    scanJob = viewModelScope.launch {
      try {
        delay(280)
        appendScanLog("[SCAN] Чтение магических байтов и MIME-типа (${selection.mimeType})...")
        markStep(activeIndex = 1, progress = 0.25f, headline = "Сканирование содержимого файла...")

        val report = scanner.scanSelection(selection) { pct, msg ->
          _scanUiState.update { state ->
            state.copy(
              progress = (0.25f + pct * 0.45f).coerceIn(0.25f, 0.72f),
              statusHeadline = msg,
            )
          }
        }

        appendScanLog("[SIG ] Сигнатура: ${report.detectedSignature}")
        appendScanLog("[HASH] SHA-256: ${report.sha256Short}... (читаемость: ${report.printableRatioPercent}%)")
        markStep(activeIndex = 2, progress = 0.78f, headline = "Монтирование системы ${selection.osSkin.titleRu}...")
        delay(320)

        appendScanLog("[VFS ] Раздел смонтирован как /mnt/boot_image")
        markStep(activeIndex = 3, progress = 0.94f, headline = "Запуск рабочего стола и ПК-панели...")
        delay(300)

        appendScanLog("[UI  ] Готово! Активация режима: ${selection.formFactor.labelRu}")
        _scanUiState.update { state ->
          state.copy(
            progress = 1f,
            statusHeadline = "Система готова к работе!",
            steps = state.steps.map { it.copy(done = true, active = false) },
            report = report,
            completed = true,
          )
        }

        // Persist or update installed profile in Room
        val now = System.currentTimeMillis()
        if (selection.id != null) {
          profileDao.updateBootStats(
            id = selection.id,
            timestamp = now,
            sha256Short = report.sha256Short,
            signature = report.detectedSignature,
            formFactorName = selection.formFactor.name,
            osSkinName = selection.osSkin.name,
          )
        } else {
          val insertedId = profileDao.insertProfile(
            InstalledProfileEntity(
              displayName = selection.osSkin.titleRu,
              fileName = selection.displayName,
              uriString = selection.uriString,
              fileSizeBytes = report.fileSizeBytes,
              mimeType = report.mimeType,
              detectedSignature = report.detectedSignature,
              sha256Short = report.sha256Short,
              formFactorName = selection.formFactor.name,
              osSkinName = selection.osSkin.name,
              createdAt = now,
              lastBootedAt = now,
            )
          )
          _pendingSelection.update { it?.copy(id = insertedId) }
        }

        _activeReport.value = report
        _activeFormFactor.value = selection.formFactor
        _activeOsSkin.value = selection.osSkin
        _openWindows.value = emptyList()
        _terminalLines.value = listOf(
          "OmniOS Kernel 6.8 • ${selection.osSkin.titleRu} (${selection.osSkin.versionLabel})",
          "Смонтирован файл: ${report.fileName} [${report.detectedSignature}]",
          "SHA-256: ${report.sha256Short}... • Размер: ${FileScannerService.formatBytes(report.fileSizeBytes)}",
          "Введите 'help' или нажмите быструю команду ниже.",
        )

        delay(450)
        refreshTelemetry()
        _stage.value = ScreenStage.ACTIVE_LAUNCHER
      } catch (e: Exception) {
        _scanUiState.update {
          it.copy(errorMessage = e.message ?: "Ошибка сканирования файла")
        }
      }
    }
  }

  fun cancelScanAndReturn() {
    scanJob?.cancel()
    _stage.value = ScreenStage.FILE_INSTALLER
  }

  fun ejectToInstaller() {
    _startMenuOpen.value = false
    _taskSwitcherOpen.value = false
    _searchOpen.value = false
    _clipboardSheetOpen.value = false
    _openWindows.value = emptyList()
    _stage.value = ScreenStage.FILE_INSTALLER
  }

  fun openApp(appId: LauncherAppId) {
    _startMenuOpen.value = false
    _taskSwitcherOpen.value = false
    _searchOpen.value = false
    refreshTelemetry()

    _openWindows.update { current ->
      val existing = current.find { it.appId == appId }
      val newZ = nextZOrder++
      if (existing != null) {
        current.map {
          if (it.appId == appId) it.copy(isMinimized = false, zOrder = newZ) else it
        }
      } else {
        current + WindowState(
          appId = appId,
          title = appId.titleRu,
          isMinimized = false,
          isMaximized = _activeFormFactor.value == OsFormFactor.PHONE,
          zOrder = newZ,
        )
      }
    }
  }

  fun focusWindow(appId: LauncherAppId) {
    _taskSwitcherOpen.value = false
    val newZ = nextZOrder++
    _openWindows.update { list ->
      list.map { if (it.appId == appId) it.copy(isMinimized = false, zOrder = newZ) else it }
    }
  }

  fun minimizeWindow(appId: LauncherAppId) {
    _openWindows.update { list ->
      list.map { if (it.appId == appId) it.copy(isMinimized = true) else it }
    }
  }

  fun toggleMaximizeWindow(appId: LauncherAppId) {
    _openWindows.update { list ->
      list.map { if (it.appId == appId) it.copy(isMaximized = !it.isMaximized, zOrder = nextZOrder++) else it }
    }
  }

  fun closeWindow(appId: LauncherAppId) {
    _openWindows.update { list -> list.filterNot { it.appId == appId } }
  }

  // Computer helper buttons actions
  fun onPcBackPressed() {
    when {
      _searchOpen.value -> _searchOpen.value = false
      _taskSwitcherOpen.value -> _taskSwitcherOpen.value = false
      _startMenuOpen.value -> _startMenuOpen.value = false
      _clipboardSheetOpen.value -> _clipboardSheetOpen.value = false
      else -> {
        val topWindow = _openWindows.value.filterNot { it.isMinimized }.maxByOrNull { it.zOrder }
        if (topWindow != null) {
          closeWindow(topWindow.appId)
        } else {
          showMessage("Вы на главном экране. Нажмите «Файлы» или «Пуск».")
        }
      }
    }
  }

  fun showDesktopMinimizeAll() {
    _startMenuOpen.value = false
    _taskSwitcherOpen.value = false
    _searchOpen.value = false
    _clipboardSheetOpen.value = false
    _openWindows.update { list -> list.map { it.copy(isMinimized = true) } }
    showMessage("Рабочий стол показан (окна свёрнуты)")
  }

  fun toggleStartMenu() {
    _taskSwitcherOpen.value = false
    _searchOpen.value = false
    _clipboardSheetOpen.value = false
    _startMenuOpen.update { !it }
  }

  fun toggleTaskSwitcher() {
    _startMenuOpen.value = false
    _searchOpen.value = false
    _clipboardSheetOpen.value = false
    _taskSwitcherOpen.update { !it }
  }

  fun toggleSearch() {
    _startMenuOpen.value = false
    _taskSwitcherOpen.value = false
    _clipboardSheetOpen.value = false
    _searchQuery.value = ""
    _searchOpen.update { !it }
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun toggleClipboardHelper() {
    _startMenuOpen.value = false
    _taskSwitcherOpen.value = false
    _searchOpen.value = false
    refreshTelemetry()
    _clipboardSheetOpen.update { !it }
  }

  fun saveWorkspaceSnapshotToNotes() {
    viewModelScope.launch {
      refreshTelemetry()
      val report = _activeReport.value
      val tel = _deviceTelemetry.value
      val timeStr = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())
      val title = "Снимок системы • ${report?.fileName ?: _activeOsSkin.value.titleRu}"
      val content = buildString {
        appendLine("Время снимка: $timeStr")
        appendLine("Оболочка: ${_activeOsSkin.value.titleRu} (${_activeFormFactor.value.labelRu})")
        if (report != null) {
          appendLine("Файл: ${report.fileName}")
          appendLine("Сигнатура: ${report.detectedSignature}")
          appendLine("SHA-256: ${report.sha256Short}...")
          appendLine("Размер: ${FileScannerService.formatBytes(report.fileSizeBytes)}")
        }
        appendLine("RAM: ${tel.ramUsedMb}/${tel.ramTotalMb} МБ • Батарея: ${tel.batteryPercent}%")
      }
      noteDao.upsertNote(WorkspaceNoteEntity(title = title, content = content))
      showMessage("Снимок сохранён в Блокнот")
    }
  }

  fun switchFormFactorInLauncher(formFactor: OsFormFactor) {
    _activeFormFactor.value = formFactor
    if (formFactor == OsFormFactor.PHONE && _activeOsSkin.value.defaultFormFactor == OsFormFactor.COMPUTER) {
      _activeOsSkin.value = OsSkin.PHONE_PURE
    } else if (formFactor == OsFormFactor.COMPUTER && _activeOsSkin.value == OsSkin.PHONE_PURE) {
      _activeOsSkin.value = OsSkin.AERO_11
    }
    showMessage("Режим переключён: ${formFactor.labelRu}")
  }

  fun switchOsSkinInLauncher(skin: OsSkin) {
    _activeOsSkin.value = skin
    _activeFormFactor.value = skin.defaultFormFactor
    showMessage("Активирована оболочка: ${skin.titleRu}")
  }

  fun setHelperButtonsMode(mode: HelperButtonsMode) {
    viewModelScope.launch { prefsRepo.setHelperButtonsMode(mode) }
  }

  fun setDarkTheme(dark: Boolean) {
    viewModelScope.launch { prefsRepo.setDarkTheme(dark) }
  }

  fun setCustomWallpaperUri(uri: Uri?) {
    viewModelScope.launch {
      prefsRepo.setCustomWallpaperUri(uri?.toString())
      showMessage(if (uri != null) "Обои обновлены" else "Установлены стандартные обои")
    }
  }

  // Notes CRUD
  fun saveNote(id: Long, title: String, content: String) {
    if (title.isBlank() && content.isBlank()) return
    viewModelScope.launch {
      noteDao.upsertNote(
        WorkspaceNoteEntity(
          id = id,
          title = title.ifBlank { "Без названия" },
          content = content,
          updatedAt = System.currentTimeMillis(),
        )
      )
      showMessage("Заметка сохранена")
    }
  }

  fun deleteNote(id: Long) {
    viewModelScope.launch {
      noteDao.deleteNote(id)
      showMessage("Заметка удалена")
    }
  }

  // Clipboard helpers
  fun copyText(label: String, text: String) {
    telemetryHelper.copyToClipboard(label, text)
    refreshTelemetry()
    showMessage("Скопировано в буфер обмена")
  }

  fun readClipboardText(): String = telemetryHelper.readClipboard()

  fun refreshTelemetry() {
    _deviceTelemetry.value = telemetryHelper.readTelemetry()
  }

  // Terminal commands
  fun runTerminalCommand(rawCommand: String) {
    val cmd = rawCommand.trim()
    if (cmd.isEmpty()) return
    refreshTelemetry()
    val tel = _deviceTelemetry.value
    val report = _activeReport.value
    val lower = cmd.lowercase()

    if (lower == "clear" || lower == "cls") {
      _terminalLines.value = listOf("Терминал очищен. Введите 'help' для списка команд.")
      return
    }

    val output = when {
      lower == "help" -> listOf(
        "Доступные команды:",
        "  uname      - версия ОС и ядра",
        "  scan       - отчёт о сканировании файла",
        "  sysinfo    - RAM, хранилище и батарея",
        "  ls         - список смонтированных модулей",
        "  neofetch   - карточка системы",
        "  date       - текущая дата и время",
        "  clear      - очистить консоль",
      )
      lower.startsWith("uname") -> listOf(
        "OmniOS ${_activeOsSkin.value.titleRu} ${_activeOsSkin.value.versionLabel} (${_activeFormFactor.value.shortRu}) ${tel.androidVersion}"
      )
      lower == "scan" -> if (report != null) {
        listOf(
          "Файл: ${report.fileName}",
          "Размер: ${FileScannerService.formatBytes(report.fileSizeBytes)} | MIME: ${report.mimeType}",
          "Сигнатура: ${report.detectedSignature}",
          "SHA-256: ${report.sha256Full}",
        )
      } else {
        listOf("Нет активного файла.")
      }
      lower == "sysinfo" -> listOf(
        "Устройство: ${tel.modelName}",
        "ОС хоста: ${tel.androidVersion}",
        "RAM: ${tel.ramUsedMb} МБ / ${tel.ramTotalMb} МБ",
        "Память: ${String.format("%.1f", tel.storageUsedGb)} / ${String.format("%.1f", tel.storageTotalGb)} ГБ",
        "Батарея: ${tel.batteryPercent}% ${if (tel.isCharging) "(зарядка)" else ""}",
      )
      lower == "ls" -> listOf(
        "/boot/${report?.fileName ?: "system.img"}",
        "/apps/files.app   /apps/terminal.app   /apps/notes.app",
        "/apps/calc.app    /apps/monitor.app    /apps/phone_hub.app",
      )
      lower == "neofetch" -> listOf(
        "  ____  __  __ _   _ ___ ___  ____  ",
        " / __ \\|  \\/  | \\ | |_ _/ _ \\/ ___| ",
        "| |  | | |\\/| |  \\| || | | | \\___ \\ ",
        "| |__| | |  | | |\\  || | |_| |___) |",
        " \\____/|_|  |_|_| \\_|___\\___/|____/ ",
        "OS: ${_activeOsSkin.value.titleRu} | Mode: ${_activeFormFactor.value.shortRu}",
        "Host: ${tel.modelName} | RAM: ${tel.ramUsedMb}/${tel.ramTotalMb} MB",
      )
      lower == "date" -> listOf(
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss", Locale.getDefault()).format(Date())
      )
      lower.startsWith("echo ") -> listOf(cmd.drop(5))
      else -> listOf("Команда '$cmd' не найдена. Введите 'help'.")
    }

    _terminalLines.update { existing ->
      (existing + "$ $cmd" + output).takeLast(80)
    }
  }

  // Calculator actions
  fun onCalcInput(token: String) {
    when (token) {
      "C" -> {
        _calcExpression.value = ""
        _calcDisplay.value = "0"
      }
      "⌫" -> {
        val updated = _calcExpression.value.dropLast(1)
        _calcExpression.value = updated
        _calcDisplay.value = updated.ifEmpty { "0" }
      }
      "=" -> {
        val expr = _calcExpression.value
        if (expr.isNotEmpty()) {
          val result = evaluateSimpleExpression(expr)
          _calcDisplay.value = result
          _calcExpression.value = if (result == "Ошибка") "" else result
        }
      }
      else -> {
        val current = _calcExpression.value
        val next = current + token
        _calcExpression.value = next
        _calcDisplay.value = next
      }
    }
  }

  private fun evaluateSimpleExpression(expr: String): String {
    return try {
      val clean = expr.replace("×", "*").replace("÷", "/").replace("−", "-")
      val value = ExpressionParser(clean).parse()
      if (value.isNaN() || value.isInfinite()) "Ошибка"
      else if (value % 1.0 == 0.0 && kotlin.math.abs(value) < 1e12) value.toLong().toString()
      else String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
    } catch (_: Exception) {
      "Ошибка"
    }
  }

  fun showMessage(msg: String) {
    _snackbarMessage.value = msg
  }

  fun clearMessage() {
    _snackbarMessage.value = null
  }

  private fun appendScanLog(line: String) {
    _scanUiState.update { state ->
      state.copy(logs = state.logs + line)
    }
  }

  private fun markStep(activeIndex: Int, progress: Float, headline: String) {
    _scanUiState.update { state ->
      val updatedSteps = state.steps.mapIndexed { idx, step ->
        step.copy(done = idx < activeIndex, active = idx == activeIndex)
      }
      state.copy(
        progress = progress,
        statusHeadline = headline,
        steps = updatedSteps,
      )
    }
  }

  private class ExpressionParser(private val input: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
      ch = if (++pos < input.length) input[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
      while (ch == ' '.code) nextChar()
      if (ch == charToEat) {
        nextChar()
        return true
      }
      return false
    }

    fun parse(): Double {
      nextChar()
      val x = parseExpression()
      if (pos < input.length) throw IllegalArgumentException("Unexpected char")
      return x
    }

    private fun parseExpression(): Double {
      var x = parseTerm()
      while (true) {
        when {
          eat('+'.code) -> x += parseTerm()
          eat('-'.code) -> x -= parseTerm()
          else -> return x
        }
      }
    }

    private fun parseTerm(): Double {
      var x = parseFactor()
      while (true) {
        when {
          eat('*'.code) -> x *= parseFactor()
          eat('/'.code) -> x /= parseFactor()
          else -> return x
        }
      }
    }

    private fun parseFactor(): Double {
      if (eat('+'.code)) return parseFactor()
      if (eat('-'.code)) return -parseFactor()
      var x: Double
      val startPos = pos
      if (eat('('.code)) {
        x = parseExpression()
        eat(')'.code)
      } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
        while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
        x = input.substring(startPos, pos).toDouble()
      } else {
        throw IllegalArgumentException("Unexpected")
      }
      return x
    }
  }
}
