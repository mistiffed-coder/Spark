package app.sparksocial.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.core.designsystem.SparkTheme
import app.sparksocial.android.core.navigation.SparkApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as SparkApplication).container
    setContent {
      val themeMode by container.themeMode.collectAsStateWithLifecycle()
      SparkTheme(themeMode = themeMode) {
        SparkApp(
          appContainer = container,
          themeMode = themeMode,
          onThemeModeSelected = container::setThemeMode,
        )
      }
    }
  }
}
