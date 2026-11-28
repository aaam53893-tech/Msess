package com.example

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.FileScannerService
import com.example.data.PresetPackages
import com.example.model.LauncherAppId
import com.example.model.OsFormFactor
import com.example.model.PendingImageSelection
import com.example.model.ScreenStage
import com.example.ui.OmniOsViewModel
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OmniOsLauncherTest {

  @Test
  fun `scanner detects ZIP PK header and computes SHA256`(): Unit = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val tempFile = File(context.cacheDir, "test_package.zip")
    tempFile.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x48, 0x65, 0x6C, 0x6C, 0x6F))

    val scanner = FileScannerService(context)
    val selection = scanner.inspectUriMetadata(Uri.fromFile(tempFile))
    assertEquals("PKZIP Archive Container", selection.quickSignature)

    val report = scanner.scanSelection(selection) { _, _ -> }
    assertEquals(9L, report.fileSizeBytes)
    assertEquals(64, report.sha256Full.length)
    assertTrue(report.previewHex.startsWith("50 4B 03 04"))
    assertTrue(tempFile.delete())
  }

  @Test
  fun `viewmodel activates preset, opens windows, runs terminal and calculator`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = OmniOsViewModel(app)

    val phonePkg = PresetPackages.items.last()
    vm.selectPresetPackage(phonePkg)
    assertEquals(OsFormFactor.PHONE, vm.pendingSelection.value?.formFactor)

    vm.activateAndScanSelection()
    var attempts = 0
    while (vm.stage.value != ScreenStage.ACTIVE_LAUNCHER && attempts < 20) {
      ShadowLooper.idleMainLooper(300, TimeUnit.MILLISECONDS)
      Thread.sleep(30)
      attempts++
    }
    assertEquals(ScreenStage.ACTIVE_LAUNCHER, vm.stage.value)
    assertNotNull(vm.activeReport.value)

    // Open Files and Calculator windows
    vm.openApp(LauncherAppId.FILES)
    vm.openApp(LauncherAppId.CALCULATOR)
    assertEquals(2, vm.openWindows.value.size)

    // Minimize all via PC helper button action
    vm.showDesktopMinimizeAll()
    assertTrue(vm.openWindows.value.all { it.isMinimized })

    // Terminal command
    vm.runTerminalCommand("uname")
    assertTrue(vm.terminalLines.value.last().contains("OmniOS"))

    // Calculator expression
    listOf("1", "2", "+", "8", "=").forEach { vm.onCalcInput(it) }
    assertEquals("20", vm.calcDisplay.value)
  }
}
