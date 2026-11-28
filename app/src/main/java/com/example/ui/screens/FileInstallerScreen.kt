package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FileScannerService
import com.example.data.InstalledProfileEntity
import com.example.data.PresetPackages
import com.example.model.OsFormFactor
import com.example.model.OsSkin
import com.example.model.PendingImageSelection
import com.example.model.PresetSystemPackage

@Composable
fun FileInstallerScreen(
  pendingSelection: PendingImageSelection?,
  installedProfiles: List<InstalledProfileEntity>,
  onPickCustomFile: (Uri) -> Unit,
  onSelectPreset: (PresetSystemPackage) -> Unit,
  onSelectSavedProfile: (InstalledProfileEntity) -> Unit,
  onDeleteSavedProfile: (Long) -> Unit,
  onFormFactorChanged: (OsFormFactor) -> Unit,
  onSkinChanged: (OsSkin) -> Unit,
  onActivateClick: () -> Unit,
) {
  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      onPickCustomFile(uri)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      if (pendingSelection != null) {
        Surface(
          tonalElevation = 8.dp,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Button(
              onClick = onActivateClick,
              modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .height(54.dp)
                .testTag("activate_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = pendingSelection.osSkin.accentColor,
                contentColor = Color.White,
              ),
            ) {
              Icon(Icons.Default.RocketLaunch, contentDescription = null)
              Spacer(Modifier.width(10.dp))
              Text(
                text = "Активировать и сканировать",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize()
          .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item {
          HeroInstallerBanner(
            onPickFileClick = { filePickerLauncher.launch(arrayOf("*/*")) }
          )
        }

        if (pendingSelection != null) {
          item {
            SelectedFileConfigCard(
              selection = pendingSelection,
              onFormFactorChanged = onFormFactorChanged,
              onSkinChanged = onSkinChanged,
              onChangeFileClick = { filePickerLauncher.launch(arrayOf("*/*")) },
            )
          }
        }

        if (installedProfiles.isNotEmpty()) {
          item {
            Text(
              text = "Установленные и недавние файлы",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          items(installedProfiles, key = { it.id }) { profile ->
            SavedProfileRow(
              profile = profile,
              isSelected = pendingSelection?.id == profile.id,
              onSelect = { onSelectSavedProfile(profile) },
              onDelete = { onDeleteSavedProfile(profile.id) },
            )
          }
        }

        item {
          Text(
            text = "Готовые образы ПК и Телефона",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Выберите готовую сборку или нажмите «Выбрать файл с телефона» выше, чтобы загрузить любой файл (.iso, .img, .zip, .bin, .json, .apk и др.)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        items(PresetPackages.items, key = { it.id }) { pkg ->
          val isSelected = pendingSelection?.uriString == null && pendingSelection?.displayName == pkg.fileName
          PresetPackageCard(
            pkg = pkg,
            isSelected = isSelected,
            onClick = { onSelectPreset(pkg) },
          )
        }

        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }
}

@Composable
private fun HeroInstallerBanner(onPickFileClick: () -> Unit) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(156.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_boot_hero),
          contentDescription = "Иллюстрация загрузчика систем OmniOS",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.18f),
                  MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                )
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = "OMNIOS LOADER",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Spacer(Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.boot_hub_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(
          text = stringResource(R.string.boot_hub_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        FilledTonalButton(
          onClick = onPickFileClick,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("pick_any_file_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Default.FolderOpen, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.pick_any_file),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun SelectedFileConfigCard(
  selection: PendingImageSelection,
  onFormFactorChanged: (OsFormFactor) -> Unit,
  onSkinChanged: (OsSkin) -> Unit,
  onChangeFileClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ),
    border = BorderStroke(1.5.dp, selection.osSkin.accentColor.copy(alpha = 0.7f)),
    modifier = Modifier.testTag("selected_file_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(selection.osSkin.accentColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (selection.formFactor == OsFormFactor.COMPUTER) Icons.Default.Computer else Icons.Default.PhoneAndroid,
              contentDescription = null,
              tint = selection.osSkin.accentColor,
            )
          }
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = selection.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${FileScannerService.formatBytes(selection.fileSizeBytes)} • ${selection.quickSignature}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        IconButton(
          onClick = onChangeFileClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("swap_file_button"),
        ) {
          Icon(
            imageVector = Icons.Default.FolderOpen,
            contentDescription = "Выбрать другой файл",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Text(
        text = "1. Выберите тип устройства для запуска:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OsFormFactor.entries.forEach { factor ->
          val selected = selection.formFactor == factor
          FilterChip(
            selected = selected,
            onClick = { onFormFactorChanged(factor) },
            label = {
              Text(
                text = factor.shortRu,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = if (factor == OsFormFactor.COMPUTER) Icons.Default.Computer else Icons.Default.PhoneAndroid,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("form_factor_${factor.name.lowercase()}"),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = selection.osSkin.accentColor.copy(alpha = 0.22f),
              selectedLabelColor = selection.osSkin.accentColor,
              selectedLeadingIconColor = selection.osSkin.accentColor,
            ),
          )
        }
      }

      Text(
        text = "2. Версия системы / оболочка:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OsSkin.entries.forEach { skin ->
          val selected = selection.osSkin == skin
          FilterChip(
            selected = selected,
            onClick = { onSkinChanged(skin) },
            label = { Text(skin.titleRu) },
            modifier = Modifier.height(44.dp).testTag("skin_chip_${skin.name.lowercase()}"),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = skin.accentColor.copy(alpha = 0.25f),
              selectedLabelColor = skin.accentColor,
            ),
          )
        }
      }
    }
  }
}

@Composable
private fun PresetPackageCard(
  pkg: PresetSystemPackage,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  OutlinedCard(
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) pkg.osSkin.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    ),
    colors = CardDefaults.outlinedCardColors(
      containerColor = if (isSelected) pkg.osSkin.accentColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("preset_${pkg.id}"),
  ) {
    Row(
      modifier = Modifier
        .padding(14.dp)
        .fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(pkg.osSkin.accentColor.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (pkg.formFactor == OsFormFactor.COMPUTER) Icons.Default.Computer else Icons.Default.PhoneAndroid,
          contentDescription = null,
          tint = pkg.osSkin.accentColor,
        )
      }
      Spacer(Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = pkg.titleRu,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (isSelected) {
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Default.Verified,
              contentDescription = "Выбрано",
              tint = pkg.osSkin.accentColor,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Text(
          text = "${pkg.fileName} • ${pkg.sizeLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = pkg.osSkin.accentColor,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = pkg.descriptionRu,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun SavedProfileRow(
  profile: InstalledProfileEntity,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onDelete: () -> Unit,
) {
  val skin = runCatching { OsSkin.valueOf(profile.osSkinName) }.getOrDefault(OsSkin.AERO_11)
  OutlinedCard(
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) skin.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
    ),
    colors = CardDefaults.outlinedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onSelect)
      .testTag("saved_profile_${profile.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(skin.accentColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Default.Memory,
          contentDescription = null,
          tint = skin.accentColor,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = profile.fileName,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${skin.titleRu} • SHA: ${profile.sha256Short}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onSelect,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = "Выбрать образ", tint = skin.accentColor)
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          Icons.Default.DeleteOutline,
          contentDescription = "Удалить",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
