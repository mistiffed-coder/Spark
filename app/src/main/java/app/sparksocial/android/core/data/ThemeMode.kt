package app.sparksocial.android.core.data

enum class ThemeMode(val storageValue: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromStorageValue(value: String?): ThemeMode {
      return entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
  }
}
