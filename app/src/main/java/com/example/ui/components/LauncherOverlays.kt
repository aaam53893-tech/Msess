package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FileScannerService
import com.example.model.FileScanReport
import com.example.model.LauncherAppId
import com.example.model.OsFormFactor
import com.example.model.OsSkin
import com.example.model.WindowState

@Composable
fun StartMenuOverlay(
  osSkin: OsSkin,
  formFactor: OsFormFactor,
  report: FileScanReport?,
  onDismiss: () -> Unit,
  onOpenApp: (LauncherAppId) -> Unit,
  onToggleFormFactor: () -> Unit,
  onEjectToLoader: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.45f))
      .clickable(onClick = onDismiss)
      .padding(14.dp),
    contentAlignment = Alignment.BottomStart,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
      border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.5f)),
      shadowElevation = 16.dp,
      modifier = Modifier
        .widthIn(max = 420.dp)
        .fillMaxWidth()
        .clickable(enabled = false) {}
        .testTag("start_menu_panel"),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(osSkin.titleRu, style = MaterialTheme.typography.titleLarge)
            Text(
              text = report?.fileName ?: "Виртуальный образ",
              style = MaterialTheme.typography.labelSmall,
              color = osSkin.accentColor,
            )
          }
          OutlinedButton(
            onClick = onToggleFormFactor,
            modifier = Modifier.height(42.dp),
          ) {
            Icon(
              imageVector = if (formFactor == OsFormFactor.COMPUTER) Icons.Default.PhoneAndroid else Icons.Default.Computer,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(if (formFactor == OsFormFactor.COMPUTER) "В Телефон" else "В ПК")
          }
        }

        HorizontalDivider()

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          LauncherAppId.entries.forEach { appId ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenApp(appId) }
                .padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = appIconFor(appId),
                contentDescription = appId.titleRu,
                tint = osSkin.accentColor,
              )
              Spacer(Modifier.width(12.dp))
              Text(appId.titleRu, style = MaterialTheme.typography.titleMedium)
            }
          }
        }

        HorizontalDivider()

        Button(
          onClick = onEjectToLoader,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = Color.White),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_menu_eject"),
        ) {
          Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Загрузить другой файл")
        }
      }
    }
  }
}

@Composable
fun TaskSwitcherOverlay(
  windows: List<WindowState>,
  osSkin: OsSkin,
  onDismiss: () -> Unit,
  onFocusWindow: (LauncherAppId) -> Unit,
  onCloseWindow: (LauncherAppId) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.55f))
      .clickable(onClick = onDismiss)
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.5f)),
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .clickable(enabled = false) {}
        .testTag("task_switcher_panel"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Открытые окна (${windows.size})", style = MaterialTheme.typography.titleLarge)
          IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Default.Close, contentDescription = "Закрыть")
          }
        }
        if (windows.isEmpty()) {
          Text(
            text = "Сейчас нет открытых окон. Нажмите на любой значок на рабочем столе или в меню «Пуск».",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(windows, key = { it.appId.name }) { win ->
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onFocusWindow(win.appId) },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(appIconFor(win.appId), contentDescription = null, tint = osSkin.accentColor)
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(win.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                      if (win.isMinimized) "Свёрнуто" else "Активно",
                      style = MaterialTheme.typography.labelSmall,
                      color = osSkin.accentColor,
                    )
                  }
                  IconButton(
                    onClick = { onCloseWindow(win.appId) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть окно")
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SearchOverlay(
  query: String,
  osSkin: OsSkin,
  onQueryChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onOpenApp: (LauncherAppId) -> Unit,
) {
  val matches = LauncherAppId.entries.filter {
    query.isBlank() || it.titleRu.contains(query, ignoreCase = true) || it.shortRu.contains(query, ignoreCase = true)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.55f))
      .clickable(onClick = onDismiss)
      .padding(20.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.5f)),
      modifier = Modifier
        .padding(top = 48.dp)
        .widthIn(max = 480.dp)
        .fillMaxWidth()
        .clickable(enabled = false) {}
        .testTag("search_overlay_panel"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = query,
          onValueChange = onQueryChange,
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = onDismiss) {
              Icon(Icons.Default.Close, contentDescription = "Закрыть поиск")
            }
          },
          placeholder = { Text("Поиск приложений и инструментов...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("search_overlay_input"),
        )
        matches.forEach { appId ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onOpenApp(appId) }
              .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(appIconFor(appId), contentDescription = null, tint = osSkin.accentColor)
            Spacer(Modifier.width(12.dp))
            Text(appId.titleRu, style = MaterialTheme.typography.titleMedium)
          }
        }
      }
    }
  }
}

@Composable
fun ClipboardOverlay(
  clipboardPreview: String,
  report: FileScanReport?,
  osSkin: OsSkin,
  onCopyText: (String, String) -> Unit,
  onOpenNotes: () -> Unit,
  onDismiss: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.5f))
      .clickable(onClick = onDismiss)
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.5f)),
      modifier = Modifier
        .widthIn(max = 440.dp)
        .fillMaxWidth()
        .clickable(enabled = false) {}
        .testTag("clipboard_overlay_panel"),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Буфер обмена ПК", style = MaterialTheme.typography.titleLarge)
          IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Default.Close, contentDescription = "Закрыть")
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = clipboardPreview.ifBlank { "(Буфер обмена пуст)" },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
        if (report != null) {
          OutlinedButton(
            onClick = {
              onCopyText(
                "Отчёт файла",
                "${report.fileName} | ${FileScannerService.formatBytes(report.fileSizeBytes)} | SHA-256: ${report.sha256Full}"
              )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Скопировать данные файла и SHA-256")
          }
        }
        Button(
          onClick = {
            onDismiss()
            onOpenNotes()
          },
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Text("Открыть Блокнот для вставки")
        }
      }
    }
  }
}
