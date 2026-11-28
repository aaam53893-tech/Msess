package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.OsSkin
import com.example.model.ScanUiState

@Composable
fun BootScannerScreen(
  scanState: ScanUiState,
  targetSkin: OsSkin,
  fileName: String,
  onCancel: () -> Unit,
) {
  BackHandler { onCancel() }

  val animatedProgress by animateFloatAsState(
    targetValue = scanState.progress,
    label = "scan_progress",
  )
  val logListState = rememberLazyListState()

  LaunchedEffect(scanState.logs.size) {
    if (scanState.logs.isNotEmpty()) {
      logListState.animateScrollToItem(scanState.logs.lastIndex)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF060A14),
            targetSkin.accentColor.copy(alpha = 0.14f),
            Color(0xFF060A14),
          )
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 580.dp)
        .fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(targetSkin.accentColor.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = targetSkin.accentColor,
            modifier = Modifier.size(28.dp),
          )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Сканирование и активация",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = fileName,
            style = MaterialTheme.typography.labelSmall,
            color = targetSkin.accentColor,
          )
        }
        Text(
          text = "${(animatedProgress * 100).toInt()}%",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = targetSkin.accentColor,
        )
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(5.dp))
          .testTag("scan_progress_bar"),
        color = targetSkin.accentColor,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )

      Text(
        text = scanState.statusHeadline,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // 4-step checklist
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          scanState.steps.forEach { step ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              when {
                step.done -> Icon(
                  Icons.Default.CheckCircle,
                  contentDescription = "Готово",
                  tint = Color(0xFF10B981),
                  modifier = Modifier.size(22.dp),
                )
                step.active -> CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.5.dp,
                  color = targetSkin.accentColor,
                )
                else -> Icon(
                  Icons.Default.RadioButtonUnchecked,
                  contentDescription = "Ожидание",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Column {
                Text(
                  text = step.title,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (step.done || step.active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = step.detail,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Live monospace scanner console
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF050810),
        border = BorderStroke(1.dp, targetSkin.accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        LazyColumn(
          state = logListState,
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(scanState.logs) { line ->
            Text(
              text = line,
              style = MaterialTheme.typography.labelSmall,
              color = if (line.startsWith("[UI")) Color(0xFF34D399) else Color(0xFFCBD5E1),
            )
          }
        }
      }

      if (scanState.errorMessage != null) {
        Text(
          text = "Ошибка: ${scanState.errorMessage}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.error,
        )
      }

      OutlinedButton(
        onClick = onCancel,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("cancel_scan_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Default.Close, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Отменить и вернуться к выбору файла")
      }
    }
  }
}
