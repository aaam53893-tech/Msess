package com.example.ui.screens.apps

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FileScannerService
import com.example.data.WorkspaceNoteEntity
import com.example.model.FileScanReport
import com.example.model.OsSkin

@Composable
fun FilesAppWindow(
  report: FileScanReport?,
  osSkin: OsSkin,
  onPickAndBootNewFile: (Uri) -> Unit,
  onCopyText: (String, String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) onPickAndBootNewFile(uri)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilledTonalButton(
        onClick = { picker.launch(arrayOf("*/*")) },
        modifier = Modifier.weight(1f).height(48.dp).testTag("files_open_another"),
      ) {
        Icon(Icons.Default.FolderOpen, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Открыть файл")
      }
      if (report?.uriString != null) {
        OutlinedButton(
          onClick = {
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(report.uriString), report.mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
              }
              context.startActivity(Intent.createChooser(intent, "Открыть через"))
            }.onFailure {
              onShowMessage("На устройстве нет внешнего приложения для этого типа файла")
            }
          },
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Внешне")
        }
      }
    }

    if (report != null) {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.35f)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Смонтированный файл: ${report.fileName}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Размер: ${FileScannerService.formatBytes(report.fileSizeBytes)} • MIME: ${report.mimeType}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Сигнатура: ${report.detectedSignature}",
            style = MaterialTheme.typography.bodyMedium,
            color = osSkin.accentColor,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "SHA-256: ${report.sha256Short}...",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = { onCopyText("SHA-256", report.sha256Full) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Копировать SHA-256")
            }
          }
        }
      }

      Text(
        text = "HEX-дамп первых байтов:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF070B14),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
      ) {
        Text(
          text = report.previewHex,
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF7DD3FC),
          modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
      }

      Text(
        text = "Текстовый срез (ASCII):",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF070B14),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
      ) {
        Text(
          text = report.previewText.ifBlank { "(Двоичный поток без печатных символов)" },
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFA7F3D0),
          modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
      }
    }
  }
}

@Composable
fun TerminalAppWindow(
  lines: List<String>,
  osSkin: OsSkin,
  onRunCommand: (String) -> Unit,
) {
  var commandInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF060A12))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Clickable quick command buttons (PC simplification!)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf("help", "scan", "sysinfo", "uname", "neofetch", "ls", "clear").forEach { cmd ->
        AssistChip(
          onClick = { onRunCommand(cmd) },
          label = { Text(cmd, style = MaterialTheme.typography.labelSmall, color = osSkin.accentColor) },
        )
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items(lines) { line ->
        Text(
          text = line,
          style = MaterialTheme.typography.labelSmall,
          color = if (line.startsWith("$")) osSkin.accentColor else Color(0xFFE2E8F0),
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = commandInput,
        onValueChange = { commandInput = it },
        placeholder = { Text("Введите команду...", color = Color(0xFF64748B)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.labelSmall.copy(color = Color.White),
        modifier = Modifier.weight(1f).testTag("terminal_input"),
      )
      Button(
        onClick = {
          onRunCommand(commandInput)
          commandInput = ""
        },
        modifier = Modifier.height(54.dp).testTag("terminal_send"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Выполнить")
      }
    }
  }
}

@Composable
fun NotesAppWindow(
  notes: List<WorkspaceNoteEntity>,
  onSaveNote: (Long, String, String) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onCopyText: (String, String) -> Unit,
  onReadClipboard: () -> String,
) {
  var editingId by remember { mutableStateOf(0L) }
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          editingId = 0L
          title = ""
          content = ""
        },
        modifier = Modifier.height(44.dp),
      ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Новая")
      }
      OutlinedButton(
        onClick = {
          val clip = onReadClipboard()
          if (clip.isNotBlank()) content = if (content.isBlank()) clip else "$content\n$clip"
        },
        modifier = Modifier.height(44.dp),
      ) {
        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Вставить")
      }
      Button(
        onClick = { onSaveNote(editingId, title, content) },
        modifier = Modifier.weight(1f).height(44.dp).testTag("note_save_button"),
      ) {
        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Сохранить")
      }
    }

    OutlinedTextField(
      value = title,
      onValueChange = { title = it },
      label = { Text("Заголовок заметки") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
    )

    OutlinedTextField(
      value = content,
      onValueChange = { content = it },
      label = { Text("Текст заметки") },
      modifier = Modifier.fillMaxWidth().height(120.dp).testTag("note_content_input"),
    )

    Text(
      text = "Сохранённые заметки и снимки (${notes.size})",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(notes, key = { it.id }) { note ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              editingId = note.id
              title = note.title
              content = note.content
            },
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(note.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
              Text(
                note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
              )
            }
            IconButton(
              onClick = { onCopyText(note.title, note.content) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Копировать")
            }
            IconButton(
              onClick = { onDeleteNote(note.id) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить")
            }
          }
        }
      }
    }
  }
}

@Composable
fun CalculatorAppWindow(
  expression: String,
  display: String,
  osSkin: OsSkin,
  onCalcInput: (String) -> Unit,
  onCopyText: (String, String) -> Unit,
) {
  val rows = listOf(
    listOf("C", "(", ")", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "⌫", "="),
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = expression.ifEmpty { " " },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          IconButton(
            onClick = { onCopyText("Результат", display) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Копировать результат")
          }
          Text(
            text = display,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      rows.forEach { row ->
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          row.forEach { token ->
            val isOp = token in listOf("÷", "×", "−", "+", "=", "C", "⌫")
            val bg = when {
              token == "=" -> osSkin.accentColor
              isOp -> osSkin.accentColor.copy(alpha = 0.22f)
              else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            }
            Surface(
              color = bg,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onCalcInput(token) }
                .testTag("calc_$token"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = token,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = if (token == "=") Color.White else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}
