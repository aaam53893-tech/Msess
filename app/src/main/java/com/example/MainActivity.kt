package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.OsSkin
import com.example.model.ScreenStage
import com.example.ui.OmniOsViewModel
import com.example.ui.screens.BootScannerScreen
import com.example.ui.screens.FileInstallerScreen
import com.example.ui.screens.LauncherWorkspaceScreen
import com.example.ui.theme.OmniOsTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: OmniOsViewModel = viewModel()
      val stage by vm.stage.collectAsStateWithLifecycle()
      val pendingSelection by vm.pendingSelection.collectAsStateWithLifecycle()
      val installedProfiles by vm.installedProfiles.collectAsStateWithLifecycle()
      val scanState by vm.scanUiState.collectAsStateWithLifecycle()
      val activeReport by vm.activeReport.collectAsStateWithLifecycle()
      val activeFormFactor by vm.activeFormFactor.collectAsStateWithLifecycle()
      val activeOsSkin by vm.activeOsSkin.collectAsStateWithLifecycle()
      val settings by vm.launcherSettings.collectAsStateWithLifecycle()
      val openWindows by vm.openWindows.collectAsStateWithLifecycle()
      val startMenuOpen by vm.startMenuOpen.collectAsStateWithLifecycle()
      val taskSwitcherOpen by vm.taskSwitcherOpen.collectAsStateWithLifecycle()
      val searchOpen by vm.searchOpen.collectAsStateWithLifecycle()
      val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
      val clipboardSheetOpen by vm.clipboardSheetOpen.collectAsStateWithLifecycle()
      val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()
      val telemetry by vm.deviceTelemetry.collectAsStateWithLifecycle()
      val notes by vm.workspaceNotes.collectAsStateWithLifecycle()
      val terminalLines by vm.terminalLines.collectAsStateWithLifecycle()
      val calcExpression by vm.calcExpression.collectAsStateWithLifecycle()
      val calcDisplay by vm.calcDisplay.collectAsStateWithLifecycle()

      OmniOsTheme(darkTheme = settings.darkTheme) {
        Crossfade(targetState = stage, label = "omnios_stage") { currentStage ->
          when (currentStage) {
            ScreenStage.FILE_INSTALLER -> FileInstallerScreen(
              pendingSelection = pendingSelection,
              installedProfiles = installedProfiles,
              onPickCustomFile = vm::onCustomFilePicked,
              onSelectPreset = vm::selectPresetPackage,
              onSelectSavedProfile = vm::selectSavedProfile,
              onDeleteSavedProfile = vm::deleteSavedProfile,
              onFormFactorChanged = vm::updateSelectionFormFactor,
              onSkinChanged = vm::updateSelectionOsSkin,
              onActivateClick = vm::activateAndScanSelection,
            )

            ScreenStage.SCANNING_BOOT -> BootScannerScreen(
              scanState = scanState,
              targetSkin = pendingSelection?.osSkin ?: OsSkin.AERO_11,
              fileName = pendingSelection?.displayName ?: "system.img",
              onCancel = vm::cancelScanAndReturn,
            )

            ScreenStage.ACTIVE_LAUNCHER -> LauncherWorkspaceScreen(
              activeFormFactor = activeFormFactor,
              activeOsSkin = activeOsSkin,
              activeReport = activeReport,
              settings = settings,
              openWindows = openWindows,
              startMenuOpen = startMenuOpen,
              taskSwitcherOpen = taskSwitcherOpen,
              searchOpen = searchOpen,
              searchQuery = searchQuery,
              clipboardSheetOpen = clipboardSheetOpen,
              snackbarMessage = snackbarMessage,
              telemetry = telemetry,
              notes = notes,
              terminalLines = terminalLines,
              calcExpression = calcExpression,
              calcDisplay = calcDisplay,
              onClearMessage = vm::clearMessage,
              onBack = vm::onPcBackPressed,
              onOpenApp = vm::openApp,
              onFocusWindow = vm::focusWindow,
              onMinimizeWindow = vm::minimizeWindow,
              onToggleMaximizeWindow = vm::toggleMaximizeWindow,
              onCloseWindow = vm::closeWindow,
              onShowDesktop = vm::showDesktopMinimizeAll,
              onToggleStartMenu = vm::toggleStartMenu,
              onToggleTaskSwitcher = vm::toggleTaskSwitcher,
              onToggleSearch = vm::toggleSearch,
              onSearchQueryChange = vm::updateSearchQuery,
              onToggleClipboard = vm::toggleClipboardHelper,
              onSaveSnapshot = vm::saveWorkspaceSnapshotToNotes,
              onSwitchFormFactor = vm::switchFormFactorInLauncher,
              onSwitchOsSkin = vm::switchOsSkinInLauncher,
              onHelperButtonsModeChanged = vm::setHelperButtonsMode,
              onDarkThemeChanged = vm::setDarkTheme,
              onSetCustomWallpaper = vm::setCustomWallpaperUri,
              onPickAndBootNewFile = vm::pickAndBootFile,
              onEjectToLoader = vm::ejectToInstaller,
              onSaveNote = vm::saveNote,
              onDeleteNote = vm::deleteNote,
              onCopyText = vm::copyText,
              onReadClipboard = vm::readClipboardText,
              onRefreshTelemetry = vm::refreshTelemetry,
              onRunTerminalCommand = vm::runTerminalCommand,
              onCalcInput = vm::onCalcInput,
              onShowMessage = vm::showMessage,
            )
          }
        }
      }
    }
  }
}
