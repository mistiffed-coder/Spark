package app.sparksocial.android.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sparkPreferencesDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "spark_preferences")

class ThemePreferencesRepository(private val context: Context) {

  val themeMode: Flow<ThemeMode> =
    context.sparkPreferencesDataStore.data.map { preferences ->
      ThemeMode.fromStorageValue(preferences[THEME_MODE_KEY])
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.sparkPreferencesDataStore.edit { preferences ->
      preferences[THEME_MODE_KEY] = mode.storageValue
    }
  }

  private companion object {
    val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
  }
}
