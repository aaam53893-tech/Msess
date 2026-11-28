package com.example.ui.screens.apps

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.data.FileScannerService
import com.example.data.LauncherSettings
import com.example.model.DeviceTelemetry
import com.example.model.FileScanReport
import com.example.model.HelperButtonsMode
import com.example.model.OsFormFactor
import com.example.model.OsSkin

@Composable
fun MonitorAppWindow(
  telemetry: DeviceTelemetry,
  report: FileScanReport?,
  osSkin: OsSkin,
  onRefresh: () -> Unit,
) {
  val ramRatio = if (telemetry.ramTotalMb > 0L) {
    (telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.toFloat()).coerceIn(0f, 1f)
  } else 0f
  val storageRatio = if (telemetry.storageTotalGb > 0f) {
    (telemetry.storageUsedGb / telemetry.storageTotalGb).coerceIn(0f, 1f)
  } else 0f

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(telemetry.modelName, style = MaterialTheme.typography.titleMedium)
        Text(
          telemetry.androidVersion,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      OutlinedButton(onClick = onRefresh, modifier = Modifier.height(44.dp)) {
        Icon(Icons.Default.Refresh, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Обновить")
      }
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Оперативная память (RAM): ${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} МБ")
        LinearProgressIndicator(
          progress = { ramRatio },
          modifier = Modifier.fillMaxWidth().height(8.dp),
          color = osSkin.accentColor,
        )
        Text(
          "Накопитель: ${String.format("%.1f", telemetry.storageUsedGb)} / ${String.format("%.1f", telemetry.storageTotalGb)} ГБ"
        )
        LinearProgressIndicator(
          progress = { storageRatio },
          modifier = Modifier.fillMaxWidth().height(8.dp),
          color = Color(0xFF10B981),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF10B981))
          Spacer(Modifier.width(6.dp))
          Text("Батарея: ${telemetry.batteryPercent}% ${if (telemetry.isCharging) "(идёт зарядка)" else ""}")
        }
      }
    }

    if (report != null) {
      Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Отчёт сканирования образа", style = MaterialTheme.typography.titleMedium)
          Text("Файл: ${report.fileName}", style = MaterialTheme.typography.bodyMedium)
          Text("Сигнатура: ${report.detectedSignature}", style = MaterialTheme.typography.bodyMedium, color = osSkin.accentColor)
          Text("Размер: ${FileScannerService.formatBytes(report.fileSizeBytes)}", style = MaterialTheme.typography.bodyMedium)
          Text("Читаемость ASCII: ${report.printableRatioPercent}%", style = MaterialTheme.typography.bodyMedium)
          Text("SHA-256: ${report.sha256Full}", style = MaterialTheme.typography.labelSmall)
        }
      }
    }
  }
}

@Composable
fun PhoneHubAppWindow(
  osSkin: OsSkin,
  onSetCustomWallpaper: (Uri?) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var urlInput by remember { mutableStateOf("https://www.wikipedia.org") }
  var previewPhotoUri by remember { mutableStateOf<Uri?>(null) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      previewPhotoUri = uri
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "Быстрые функции телефона прямо из лаунчера",
      style = MaterialTheme.typography.titleMedium,
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = {
          runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL))
          }.onFailure { onShowMessage("Не удалось открыть звонилку") }
        },
        modifier = Modifier.weight(1f).height(50.dp).testTag("phone_hub_dial"),
      ) {
        Icon(Icons.Default.Call, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Телефон")
      }
      Button(
        onClick = {
          runCatching {
            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")))
          }.onFailure { onShowMessage("Не удалось открыть сообщения") }
        },
        modifier = Modifier.weight(1f).height(50.dp).testTag("phone_hub_sms"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Сообщения")
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedButton(
        onClick = {
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier.weight(1f).height(48.dp),
      ) {
        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Галерея")
      }
      OutlinedButton(
        onClick = {
          runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
          }.onFailure { onShowMessage("Не удалось открыть системные настройки") }
        },
        modifier = Modifier.weight(1f).height(48.dp),
      ) {
        Icon(Icons.Default.Settings, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Android")
      }
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Веб-портал (открыть сайт)", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
          value = urlInput,
          onValueChange = { urlInput = it },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AssistChip(onClick = { urlInput = "https://www.google.com" }, label = { Text("Google") })
          AssistChip(onClick = { urlInput = "https://ru.wikipedia.org" }, label = { Text("Wikipedia") })
        }
        Button(
          onClick = {
            val target = if (urlInput.startsWith("http")) urlInput else "https://$urlInput"
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
            }.onFailure { onShowMessage("Браузер не найден") }
          },
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(Icons.Default.Language, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Открыть в браузере")
        }
      }
    }

    if (previewPhotoUri != null) {
      Card(shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Image(
            painter = rememberAsyncImagePainter(previewPhotoUri),
            contentDescription = "Выбранное фото",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp)),
          )
          Button(
            onClick = { onSetCustomWallpaper(previewPhotoUri) },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            colors = ButtonDefaults.buttonColors(containerColor = osSkin.accentColor),
          ) {
            Icon(Icons.Default.Wallpaper, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Сделать обоями рабочего стола")
          }
        }
      }
    }
  }
}

@Composable
fun ControlPanelAppWindow(
  activeFormFactor: OsFormFactor,
  activeOsSkin: OsSkin,
  settings: LauncherSettings,
  onSwitchFormFactor: (OsFormFactor) -> Unit,
  onSwitchOsSkin: (OsSkin) -> Unit,
  onHelperModeChanged: (HelperButtonsMode) -> Unit,
  onDarkThemeChanged: (Boolean) -> Unit,
  onSetCustomWallpaper: (Uri?) -> Unit,
  onEjectToLoader: () -> Unit,
) {
  val wallpaperPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) onSetCustomWallpaper(uri)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("Режим интерфейса", style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OsFormFactor.entries.forEach { factor ->
        FilterChip(
          selected = activeFormFactor == factor,
          onClick = { onSwitchFormFactor(factor) },
          label = { Text(factor.shortRu) },
          leadingIcon = {
            Icon(
              imageVector = if (factor == OsFormFactor.COMPUTER) Icons.Default.Computer else Icons.Default.PhoneAndroid,
              contentDescription = null,
            )
          },
          modifier = Modifier.weight(1f).height(48.dp),
        )
      }
    }

    Text("Версия и стиль оболочки", style = MaterialTheme.typography.titleMedium)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      OsSkin.entries.forEach { skin ->
        FilterChip(
          selected = activeOsSkin == skin,
          onClick = { onSwitchOsSkin(skin) },
          label = { Text("${skin.titleRu} — ${skin.versionLabel}") },
          modifier = Modifier.fillMaxWidth().height(46.dp),
        )
      }
    }

    Text("Компьютерные кнопки управления", style = MaterialTheme.typography.titleMedium)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      HelperButtonsMode.entries.forEach { mode ->
        FilterChip(
          selected = settings.helperButtonsMode == mode,
          onClick = { onHelperModeChanged(mode) },
          label = { Text(mode.titleRu) },
          modifier = Modifier.fillMaxWidth().height(46.dp).testTag("helper_mode_${mode.name.lowercase()}"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Тёмная тема окон и меню", style = MaterialTheme.typography.titleMedium)
      Switch(
        checked = settings.darkTheme,
        onCheckedChange = onDarkThemeChanged,
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = {
          wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier.weight(1f).height(48.dp),
      ) {
        Icon(Icons.Default.Wallpaper, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Свои обои")
      }
      if (settings.customWallpaperUri != null) {
        OutlinedButton(
          onClick = { onSetCustomWallpaper(null) },
          modifier = Modifier.height(48.dp),
        ) {
          Text("Сброс")
        }
      }
    }

    Button(
      onClick = onEjectToLoader,
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = Color.White),
      modifier = Modifier.fillMaxWidth().height(50.dp).testTag("eject_to_loader_button"),
    ) {
      Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text("Выбрать другой файл / Перезагрузить")
    }
  }
}
