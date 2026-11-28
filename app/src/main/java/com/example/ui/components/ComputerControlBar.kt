package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.HelperButtonsMode
import com.example.model.LauncherAppId
import com.example.model.OsSkin
import com.example.model.WindowState
import com.example.ui.theme.RetroGray
import com.example.ui.theme.RetroNavy

fun appIconFor(appId: LauncherAppId): ImageVector = when (appId) {
  LauncherAppId.FILES -> Icons.Default.Folder
  LauncherAppId.TERMINAL -> Icons.Default.Terminal
  LauncherAppId.NOTES -> Icons.Default.EditNote
  LauncherAppId.CALCULATOR -> Icons.Default.Calculate
  LauncherAppId.MONITOR -> Icons.Default.MonitorHeart
  LauncherAppId.PHONE_HUB -> Icons.Default.PhoneAndroid
  LauncherAppId.SETTINGS -> Icons.Default.Settings
}

@Composable
fun ComputerHelperButtonsBar(
  mode: HelperButtonsMode,
  osSkin: OsSkin,
  openWindowCount: Int,
  onBack: () -> Unit,
  onShowDesktop: () -> Unit,
  onOpenWindows: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenClipboard: () -> Unit,
  onSaveSnapshot: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  if (mode == HelperButtonsMode.HIDDEN) return

  val isLarge = mode == HelperButtonsMode.LARGE_LABELED
  val isRetro = osSkin == OsSkin.RETRO_98
  val barBg = if (isRetro) Color(0xFFD4D0C8) else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
  val barContent = if (isRetro) Color.Black else MaterialTheme.colorScheme.onSurface

  Surface(
    color = barBg,
    shape = RoundedCornerShape(if (isRetro) 4.dp else 18.dp),
    border = BorderStroke(
      width = if (isRetro) 1.5.dp else 1.dp,
      color = if (isRetro) Color(0xFF808080) else osSkin.accentColor.copy(alpha = 0.35f),
    ),
    tonalElevation = 6.dp,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 10.dp, vertical = 4.dp)
      .testTag("computer_helper_bar"),
  ) {
    Row(
      modifier = Modifier
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PcQuickButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        label = "Назад",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_back",
        onClick = onBack,
      )
      PcQuickButton(
        icon = Icons.Default.DesktopWindows,
        label = "Стол",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_desktop",
        onClick = onShowDesktop,
      )
      PcQuickButton(
        icon = Icons.Default.ViewCarousel,
        label = "Окна",
        badgeCount = openWindowCount,
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_windows",
        onClick = onOpenWindows,
      )
      PcQuickButton(
        icon = Icons.Default.Search,
        label = "Поиск",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_search",
        onClick = onOpenSearch,
      )
      PcQuickButton(
        icon = Icons.Default.ContentPaste,
        label = "Буфер",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_clipboard",
        onClick = onOpenClipboard,
      )
      PcQuickButton(
        icon = Icons.Default.CameraAlt,
        label = "Снимок",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_snapshot",
        onClick = onSaveSnapshot,
      )
      PcQuickButton(
        icon = Icons.Default.Settings,
        label = "Настройки",
        showLabel = isLarge,
        accent = osSkin.accentColor,
        contentColor = barContent,
        isRetro = isRetro,
        tag = "pc_btn_settings",
        onClick = onOpenSettings,
      )
    }
  }
}

@Composable
private fun PcQuickButton(
  icon: ImageVector,
  label: String,
  showLabel: Boolean,
  accent: Color,
  contentColor: Color,
  isRetro: Boolean,
  tag: String,
  badgeCount: Int = 0,
  onClick: () -> Unit,
) {
  val bg = if (isRetro) RetroGray else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
  Surface(
    color = bg,
    shape = RoundedCornerShape(if (isRetro) 2.dp else 12.dp),
    border = BorderStroke(
      1.dp,
      if (isRetro) Color(0xFF404040) else accent.copy(alpha = 0.25f),
    ),
    modifier = Modifier
      .height(48.dp)
      .clip(RoundedCornerShape(if (isRetro) 2.dp else 12.dp))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = if (showLabel) 12.dp else 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (badgeCount > 0) {
        BadgedBox(
          badge = {
            Badge(containerColor = accent, contentColor = Color.White) {
              Text(badgeCount.toString())
            }
          }
        ) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isRetro) Color.Black else accent,
            modifier = Modifier.size(20.dp),
          )
        }
      } else {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (isRetro) Color.Black else accent,
          modifier = Modifier.size(20.dp),
        )
      }
      if (showLabel) {
        Spacer(Modifier.width(7.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = contentColor,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun DesktopTaskbar(
  osSkin: OsSkin,
  openWindows: List<WindowState>,
  startMenuOpen: Boolean,
  onToggleStart: () -> Unit,
  onWindowPillClick: (LauncherAppId) -> Unit,
  onShowDesktop: () -> Unit,
) {
  val isRetro = osSkin == OsSkin.RETRO_98
  val barColor = if (isRetro) RetroGray else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
  val topActiveId = openWindows.filterNot { it.isMinimized }.maxByOrNull { it.zOrder }?.appId

  Surface(
    color = barColor,
    border = BorderStroke(1.dp, if (isRetro) Color.White else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    tonalElevation = 10.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .navigationBarsPadding()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Start button ("Пуск")
      Surface(
        color = if (startMenuOpen) osSkin.accentColor else osSkin.accentColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(if (isRetro) 2.dp else 14.dp),
        border = BorderStroke(1.dp, osSkin.accentColor.copy(alpha = 0.6f)),
        modifier = Modifier
          .height(48.dp)
          .clip(RoundedCornerShape(if (isRetro) 2.dp else 14.dp))
          .clickable(onClick = onToggleStart)
          .testTag("taskbar_start_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Default.Apps,
            contentDescription = "Пуск",
            tint = if (startMenuOpen) Color.White else osSkin.accentColor,
            modifier = Modifier.size(22.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Пуск",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (startMenuOpen) Color.White else if (isRetro) Color.Black else MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Open window taskbar pills
      Row(
        modifier = Modifier
          .weight(1f)
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (openWindows.isEmpty()) {
          Text(
            text = "Нет открытых окон • Нажмите иконку",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isRetro) Color.DarkGray else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp),
          )
        } else {
          openWindows.forEach { win ->
            val isFocused = win.appId == topActiveId
            Surface(
              color = when {
                isFocused && isRetro -> Color.White
                isFocused -> osSkin.accentColor.copy(alpha = 0.24f)
                isRetro -> Color(0xFFB0B0B0)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
              },
              shape = RoundedCornerShape(if (isRetro) 2.dp else 12.dp),
              border = if (isFocused) BorderStroke(1.dp, osSkin.accentColor) else null,
              modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(if (isRetro) 2.dp else 12.dp))
                .clickable { onWindowPillClick(win.appId) }
                .testTag("taskbar_pill_${win.appId.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = appIconFor(win.appId),
                  contentDescription = win.title,
                  tint = if (isRetro) Color.Black else osSkin.accentColor,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = win.appId.shortRu,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isRetro) Color.Black else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Far-right quick Show Desktop corner button
      IconButton(
        onClick = onShowDesktop,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(if (isRetro) 2.dp else 12.dp))
          .background(if (isRetro) Color(0xFFBDBDBD) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
          .testTag("taskbar_show_desktop"),
      ) {
        Icon(
          imageVector = Icons.Default.Home,
          contentDescription = "Показать рабочий стол",
          tint = if (isRetro) Color.Black else MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
fun OsWindowFrame(
  window: WindowState,
  osSkin: OsSkin,
  onMinimize: () -> Unit,
  onToggleMaximize: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable (PaddingValues) -> Unit,
) {
  val isRetro = osSkin == OsSkin.RETRO_98
  val shape = RoundedCornerShape(
    when {
      window.isMaximized -> 0.dp
      isRetro -> 4.dp
      else -> 20.dp
    }
  )

  Surface(
    shape = shape,
    color = if (isRetro) RetroGray else MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
    border = BorderStroke(
      width = if (isRetro) 2.dp else 1.dp,
      color = if (isRetro) Color(0xFF404040) else osSkin.accentColor.copy(alpha = 0.45f),
    ),
    shadowElevation = 14.dp,
    modifier = modifier
      .then(if (window.isMaximized) Modifier.fillMaxSize() else Modifier.fillMaxSize().padding(10.dp))
      .testTag("window_${window.appId.name.lowercase()}"),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Classic PC Window Title Bar with _, □, × buttons
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            if (isRetro) RetroNavy else osSkin.accentColor.copy(alpha = 0.16f)
          )
          .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (osSkin == OsSkin.MAC_GLASS) {
          // macOS-inspired traffic lights on left too? Keeping right controls clear & 48dp accessible!
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(Color(0xFF10B981))
          )
          Spacer(Modifier.width(8.dp))
        }
        Icon(
          imageVector = appIconFor(window.appId),
          contentDescription = null,
          tint = if (isRetro) Color.White else osSkin.accentColor,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = window.title,
          style = MaterialTheme.typography.titleMedium,
          color = if (isRetro) Color.White else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        // Minimize (_)
        IconButton(
          onClick = onMinimize,
          modifier = Modifier.size(44.dp).testTag("win_min_${window.appId.name.lowercase()}"),
        ) {
          Icon(
            imageVector = Icons.Default.Minimize,
            contentDescription = "Свернуть",
            tint = if (isRetro) Color.White else MaterialTheme.colorScheme.onSurface,
          )
        }
        // Maximize / Restore (□)
        IconButton(
          onClick = onToggleMaximize,
          modifier = Modifier.size(44.dp).testTag("win_max_${window.appId.name.lowercase()}"),
        ) {
          Icon(
            imageVector = if (window.isMaximized) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            contentDescription = "Развернуть",
            tint = if (isRetro) Color.White else MaterialTheme.colorScheme.onSurface,
          )
        }
        // Close (×)
        IconButton(
          onClick = onClose,
          modifier = Modifier.size(44.dp).testTag("win_close_${window.appId.name.lowercase()}"),
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Закрыть",
            tint = if (isRetro) Color.White else Color(0xFFF43F5E),
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
      ) {
        content(PaddingValues(14.dp))
      }
    }
  }
}
