package app.sparksocial.android.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

  @Test
  fun fromStorageValue_mapsKnownValuesAccurately() {
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("system"))
    assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageValue("light"))
    assertEquals(ThemeMode.DARK, ThemeMode.fromStorageValue("dark"))
  }

  @Test
  fun fromStorageValue_fallsBackToSystemForNullOrUnknown() {
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(null))
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(""))
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("LIGHT"))
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("amoled"))
  }

  @Test
  fun storageValues_roundTripAndRemainUnique() {
    val storageValues = ThemeMode.entries.map { it.storageValue }
    assertEquals(ThemeMode.entries.size, storageValues.toSet().size)

    ThemeMode.entries.forEach { mode ->
      assertEquals(mode, ThemeMode.fromStorageValue(mode.storageValue))
    }
  }
}
