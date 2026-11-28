package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HelperButtonsMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "omnios_prefs")

data class LauncherSettings(
  val helperButtonsMode: HelperButtonsMode = HelperButtonsMode.LARGE_LABELED,
  val showButtonHints: Boolean = true,
  val customWallpaperUri: String? = null,
  val darkTheme: Boolean = true,
)

class LauncherPreferencesRepository(private val context: Context) {
  private object Keys {
    val HELPER_BUTTONS_MODE = stringPreferencesKey("helper_buttons_mode")
    val SHOW_BUTTON_HINTS = booleanPreferencesKey("show_button_hints")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val DARK_THEME = booleanPreferencesKey("dark_theme")
  }

  val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
    val modeName = prefs[Keys.HELPER_BUTTONS_MODE] ?: HelperButtonsMode.LARGE_LABELED.name
    val mode = runCatching { HelperButtonsMode.valueOf(modeName) }
      .getOrDefault(HelperButtonsMode.LARGE_LABELED)
    LauncherSettings(
      helperButtonsMode = mode,
      showButtonHints = prefs[Keys.SHOW_BUTTON_HINTS] ?: true,
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
      darkTheme = prefs[Keys.DARK_THEME] ?: true,
    )
  }

  suspend fun setHelperButtonsMode(mode: HelperButtonsMode) {
    context.launcherDataStore.edit { it[Keys.HELPER_BUTTONS_MODE] = mode.name }
  }

  suspend fun setShowButtonHints(show: Boolean) {
    context.launcherDataStore.edit { it[Keys.SHOW_BUTTON_HINTS] = show }
  }

  suspend fun setCustomWallpaperUri(uri: String?) {
    context.launcherDataStore.edit {
      if (uri == null) it.remove(Keys.CUSTOM_WALLPAPER_URI)
      else it[Keys.CUSTOM_WALLPAPER_URI] = uri
    }
  }

  suspend fun setDarkTheme(dark: Boolean) {
    context.launcherDataStore.edit { it[Keys.DARK_THEME] = dark }
  }
}
