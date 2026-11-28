package com.example.data

import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.DeviceTelemetry

class DeviceTelemetryHelper(private val context: Context) {

  fun readTelemetry(): DeviceTelemetry {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)

    val totalRamMb = memInfo.totalMem / (1024L * 1024L)
    val availRamMb = memInfo.availMem / (1024L * 1024L)
    val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

    val statFs = StatFs(Environment.getDataDirectory().path)
    val totalStorageBytes = statFs.totalBytes.toFloat()
    val freeStorageBytes = statFs.availableBytes.toFloat()
    val gbFactor = 1024f * 1024f * 1024f
    val totalStorageGb = totalStorageBytes / gbFactor
    val usedStorageGb = ((totalStorageBytes - freeStorageBytes) / gbFactor).coerceAtLeast(0f)

    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clipText = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
      ?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()

    return DeviceTelemetry(
      modelName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
      androidVersion = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
      batteryPercent = batteryPct,
      isCharging = charging,
      ramUsedMb = usedRamMb,
      ramTotalMb = totalRamMb,
      storageUsedGb = usedStorageGb,
      storageTotalGb = totalStorageGb,
      clipboardPreview = clipText,
    )
  }

  fun copyToClipboard(label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  fun readClipboard(): String {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    return clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
      ?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
  }
}
