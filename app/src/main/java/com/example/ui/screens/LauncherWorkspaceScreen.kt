package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.FileScannerService
import com.example.data.LauncherSettings
import com.example.data.WorkspaceNoteEntity
import com.example.model.DeviceTelemetry
import com.example.model.FileScanReport
import com.example.model.LauncherAppId
import com.example.model.OsFormFactor
import com.example.model.OsSkin
import com.example.model.WindowState
import com.example.ui.components.ClipboardOverlay
import com.example.ui.components.ComputerHelperButtonsBar
import com.example.ui.components.DesktopTaskbar
import com.example.ui.components.OsWindowFrame
import com.example.ui.components.SearchOverlay
import com.example.ui.components.StartMenuOverlay
import com.example.ui.components.TaskSwitcherOverlay
import com.example.ui.components.appIconFor
import com.example.ui.screens.apps.CalculatorAppWindow
import com.example.ui.screens.apps.ControlPanelAppWindow
import com.example.ui.screens.apps.FilesAppWindow
import com.example.ui.screens.apps.MonitorAppWindow
import com.example.ui.screens.apps.NotesAppWindow
import com.example.ui.screens.apps.PhoneHubAppWindow
import com.example.ui.screens.apps.TerminalAppWindow
import com.example.ui.theme.RetroTeal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun LauncherWorkspaceScreen(
  activeFormFactor: OsFormFactor,
  activeOsSkin: OsSkin,
  activeReport: FileScanReport?,
  settings: LauncherSettings,
  openWindows: List<WindowState>,
  startMenuOpen: Boolean,
  taskSwitcherOpen: Boolean,
  searchOpen: Boolean,
  searchQuery: String,
  clipboardSheetOpen: Boolean,
  snackbarMessage: String?,
  telemetry: DeviceTelemetry,
  notes: List<WorkspaceNoteEntity>,
  terminalLines: List<String>,
  calcExpression: String,
  calcDisplay: String,
  onClearMessage: () -> Unit,
  onBack: () -> Unit,
  onOpenApp: (LauncherAppId) -> Unit,
  onFocusWindow: (LauncherAppId) -> Unit,
  onMinimizeWindow: (LauncherAppId) -> Unit,
  onToggleMaximizeWindow: (LauncherAppId) -> Unit,
  onCloseWindow: (LauncherAppId) -> Unit,
  onShowDesktop: () -> Unit,
  onToggleStartMenu: () -> Unit,
  onToggleTaskSwitcher: () -> Unit,
  onToggleSearch: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onToggleClipboard: () -> Unit,
  onSaveSnapshot: () -> Unit,
  onSwitchFormFactor: (OsFormFactor) -> Unit,
  onSwitchOsSkin: (OsSkin) -> Unit,
  onHelperButtonsModeChanged: (com.example.model.HelperButtonsMode) -> Unit,
  onDarkThemeChanged: (Boolean) -> Unit,
  onSetCustomWallpaper: (Uri?) -> Unit,
  onPickAndBootNewFile: (Uri) -> Unit,
  onEjectToLoader: () -> Unit,
  onSaveNote: (Long, String, String) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onCopyText: (String, String) -> Unit,
  onReadClipboard: () -> String,
  onRefreshTelemetry: () -> Unit,
  onRunTerminalCommand: (String) -> Unit,
  onCalcInput: (String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  BackHandler { onBack() }

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(snackbarMessage) {
    if (snackbarMessage != null) {
      snackbarHostState.showSnackbar(snackbarMessage)
      onClearMessage()
    }
  }

  var clockText by remember { mutableStateOf(currentClockString()) }
  LaunchedEffect(Unit) {
    while (true) {
      clockText = currentClockString()
      delay(15_000L)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // 1. Wallpaper layer
    if (settings.customWallpaperUri != null) {
      Image(
        painter = rememberAsyncImagePainter(Uri.parse(settings.customWallpaperUri)),
        contentDescription = "Пользовательские обои",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (activeOsSkin == OsSkin.RETRO_98) {
      Box(modifier = Modifier.fillMaxSize().background(RetroTeal))
    } else {
      val resId = if (activeFormFactor == OsFormFactor.COMPUTER) {
        R.drawable.img_wallpaper_desktop
      } else {
        R.drawable.img_wallpaper_mobile
      }
      Image(
        painter = painterResource(id = resId),
        contentDescription = "Обои системы",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Subtle readability scrim
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = 0.25f),
              Color.Black.copy(alpha = 0.12f),
              Color.Black.copy(alpha = 0.38f),
            )
          )
        )
    )

    // 2. Main Foreground Structure
    Column(modifier = Modifier.fillMaxSize()) {
      // Top System Bar
      TopOsStatusBar(
        osSkin = activeOsSkin,
        formFactor = activeFormFactor,
        fileName = activeReport?.fileName ?: "OmniOS",
        telemetry = telemetry,
        clockText = clockText,
        onToggleFormFactor = {
          val next = if (activeFormFactor == OsFormFactor.COMPUTER) OsFormFactor.PHONE else OsFormFactor.COMPUTER
          onSwitchFormFactor(next)
        },
      )

      // Desktop / Phone Grid + Windows Area
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
          // Mounted File Active Widget Card
          if (activeReport != null) {
            MountedFileBannerCard(
              report = activeReport,
              osSkin = activeOsSkin,
              formFactor = activeFormFactor,
              onInspectClick = { onOpenApp(LauncherAppId.FILES) },
            )
            Spacer(Modifier.height(10.dp))
          }

          // App Icons Grid
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 92.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            items(LauncherAppId.entries) { appId ->
              LauncherIconTile(
                appId = appId,
                osSkin = activeOsSkin,
                isPhoneMode = activeFormFactor == OsFormFactor.PHONE,
                onClick = { onOpenApp(appId) },
              )
            }
          }
        }

        // Open non-minimized App Windows
        val visibleWindows = openWindows.filterNot { it.isMinimized }.sortedBy { it.zOrder }
        visibleWindows.forEach { window ->
          OsWindowFrame(
            window = window,
            osSkin = activeOsSkin,
            onMinimize = { onMinimizeWindow(window.appId) },
            onToggleMaximize = { onToggleMaximizeWindow(window.appId) },
            onClose = { onCloseWindow(window.appId) },
          ) {
            when (window.appId) {
              LauncherAppId.FILES -> FilesAppWindow(
                report = activeReport,
                osSkin = activeOsSkin,
                onPickAndBootNewFile = onPickAndBootNewFile,
                onCopyText = onCopyText,
                onShowMessage = onShowMessage,
              )
              LauncherAppId.TERMINAL -> TerminalAppWindow(
                lines = terminalLines,
                osSkin = activeOsSkin,
                onRunCommand = onRunTerminalCommand,
              )
              LauncherAppId.NOTES -> NotesAppWindow(
                notes = notes,
                onSaveNote = onSaveNote,
                onDeleteNote = onDeleteNote,
                onCopyText = onCopyText,
                onReadClipboard = onReadClipboard,
              )
              LauncherAppId.CALCULATOR -> CalculatorAppWindow(
                expression = calcExpression,
                display = calcDisplay,
                osSkin = activeOsSkin,
                onCalcInput = onCalcInput,
                onCopyText = onCopyText,
              )
              LauncherAppId.MONITOR -> MonitorAppWindow(
                telemetry = telemetry,
                report = activeReport,
                osSkin = activeOsSkin,
                onRefresh = onRefreshTelemetry,
              )
              LauncherAppId.PHONE_HUB -> PhoneHubAppWindow(
                osSkin = activeOsSkin,
                onSetCustomWallpaper = onSetCustomWallpaper,
                onShowMessage = onShowMessage,
              )
              LauncherAppId.SETTINGS -> ControlPanelAppWindow(
                activeFormFactor = activeFormFactor,
                activeOsSkin = activeOsSkin,
                settings = settings,
                onSwitchFormFactor = onSwitchFormFactor,
                onSwitchOsSkin = onSwitchOsSkin,
                onHelperModeChanged = onHelperButtonsModeChanged,
                onDarkThemeChanged = onDarkThemeChanged,
                onSetCustomWallpaper = onSetCustomWallpaper,
                onEjectToLoader = onEjectToLoader,
              )
            }
          }
        }

        // Snackbar inside workspace above bars
        SnackbarHost(
          hostState = snackbarHostState,
          modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
        )
      }

      // Signature Computer-Style Helper Buttons Bar
      ComputerHelperButtonsBar(
        mode = settings.helperButtonsMode,
        osSkin = activeOsSkin,
        openWindowCount = openWindows.size,
        onBack = onBack,
        onShowDesktop = onShowDesktop,
        onOpenWindows = onToggleTaskSwitcher,
        onOpenSearch = onToggleSearch,
        onOpenClipboard = onToggleClipboard,
        onSaveSnapshot = onSaveSnapshot,
        onOpenSettings = { onOpenApp(LauncherAppId.SETTINGS) },
      )

      // Bottom Taskbar (Computer) OR Phone Dock (Phone)
      if (activeFormFactor == OsFormFactor.COMPUTER) {
        DesktopTaskbar(
          osSkin = activeOsSkin,
          openWindows = openWindows,
          startMenuOpen = startMenuOpen,
          onToggleStart = onToggleStartMenu,
          onWindowPillClick = onFocusWindow,
          onShowDesktop = onShowDesktop,
        )
      } else {
        PhoneLauncherDock(
          osSkin = activeOsSkin,
          onOpenApp = onOpenApp,
          onToggleStart = onToggleStartMenu,
          onShowMessage = onShowMessage,
        )
      }
    }

    // 3. Overlays
    if (startMenuOpen) {
      StartMenuOverlay(
        osSkin = activeOsSkin,
        formFactor = activeFormFactor,
        report = activeReport,
        onDismiss = onToggleStartMenu,
        onOpenApp = onOpenApp,
        onToggleFormFactor = {
          val next = if (activeFormFactor == OsFormFactor.COMPUTER) OsFormFactor.PHONE else OsFormFactor.COMPUTER
          onSwitchFormFactor(next)
          onToggleStartMenu()
        },
        onEjectToLoader = onEjectToLoader,
      )
    }

    if (taskSwitcherOpen) {
      TaskSwitcherOverlay(
        windows = openWindows,
        osSkin = activeOsSkin,
        onDismiss = onToggleTaskSwitcher,
        onFocusWindow = onFocusWindow,
        onCloseWindow = onCloseWindow,
      )
    }

    if (searchOpen) {
      SearchOverlay(
        query = searchQuery,
        osSkin = activeOsSkin,
        onQueryChange = onSearchQueryChange,
        onDismiss = onToggleSearch,
        onOpenApp = onOpenApp,
      )
    }

    if (clipboardSheetOpen) {
      ClipboardOverlay(
        clipboardPreview = telemetry.clipboardPreview,
        report = activeReport,
        osSkin = activeOsSkin,
        onCopyText = onCopyText,
        onOpenNotes = { onOpenApp(LauncherAppId.NOTES) },
        onDismiss = onToggleClipboard,
      )
    }
  }
}

@Composable
private fun TopOsStatusBar(
  osSkin: OsSkin,
  formFactor: OsFormFactor,
  fileName: String,
  telemetry: DeviceTelemetry,
  clockText: String,
  onToggleFormFactor: () -> Unit,
) {
  Surface(
    color = Color.Black.copy(alpha = 0.45f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .statusBarsPadding()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(osSkin.accentColor)
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "${osSkin.titleRu} • $fileName",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = osSkin.accentColor.copy(alpha = 0.28f),
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.7f)),
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleFormFactor)
            .testTag("top_toggle_mode"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (formFactor == OsFormFactor.COMPUTER) Icons.Default.Computer else Icons.Default.PhoneAndroid,
              contentDescription = "Переключить режим",
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = formFactor.shortRu,
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
            )
          }
        }

        Icon(
          imageVector = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
          contentDescription = "Батарея",
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "${telemetry.batteryPercent}%",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
        Text(
          text = clockText,
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
        )
      }
    }
  }
}

@Composable
private fun MountedFileBannerCard(
  report: FileScanReport,
  osSkin: OsSkin,
  formFactor: OsFormFactor,
  onInspectClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.52f)),
    border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.55f)),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onInspectClick)
      .testTag("mounted_file_widget"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Default.Verified,
        contentDescription = "Файл активен",
        tint = Color(0xFF10B981),
        modifier = Modifier.size(24.dp),
      )
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Активирован: ${report.fileName}",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${report.detectedSignature} • ${FileScannerService.formatBytes(report.fileSizeBytes)} • ${formFactor.shortRu}",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFCBD5E1),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "Открыть",
        style = MaterialTheme.typography.labelLarge,
        color = osSkin.accentColor,
      )
    }
  }
}

@Composable
private fun LauncherIconTile(
  appId: LauncherAppId,
  osSkin: OsSkin,
  isPhoneMode: Boolean,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(6.dp)
      .testTag("desktop_icon_${appId.name.lowercase()}"),
  ) {
    Surface(
      shape = RoundedCornerShape(if (isPhoneMode) 20.dp else 14.dp),
      color = osSkin.accentColor.copy(alpha = 0.28f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
      shadowElevation = 6.dp,
      modifier = Modifier.size(58.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = appIconFor(appId),
          contentDescription = appId.titleRu,
          tint = Color.White,
          modifier = Modifier.size(28.dp),
        )
      }
    }
    Spacer(Modifier.height(6.dp))
    Surface(
      color = Color.Black.copy(alpha = 0.45f),
      shape = RoundedCornerShape(8.dp),
    ) {
      Text(
        text = appId.shortRu,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      )
    }
  }
}

@Composable
private fun PhoneLauncherDock(
  osSkin: OsSkin,
  onOpenApp: (LauncherAppId) -> Unit,
  onToggleStart: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  Surface(
    color = Color.Black.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .navigationBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DockActionIcon(Icons.Default.Call, "Телефон", osSkin.accentColor) {
        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL)) }
          .onFailure { onShowMessage("Звонилка недоступна") }
      }
      DockActionIcon(Icons.AutoMirrored.Filled.Message, "SMS", osSkin.accentColor) {
        runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))) }
          .onFailure { onShowMessage("Сообщения недоступны") }
      }
      DockActionIcon(Icons.Default.Folder, "Файлы", osSkin.accentColor) {
        onOpenApp(LauncherAppId.FILES)
      }
      DockActionIcon(Icons.Default.Language, "Меню", osSkin.accentColor) {
        onToggleStart()
      }
    }
  }
}

@Composable
private fun DockActionIcon(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = accent.copy(alpha = 0.28f),
    modifier = Modifier
      .size(52.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
  }
}

private fun currentClockString(): String =
  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
