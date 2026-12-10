package app.sparksocial.android.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.sparksocial.android.R
import app.sparksocial.android.core.data.ThemeMode
import app.sparksocial.android.core.designsystem.SparkSpacing

private data class ThemeOptionUi(
  val mode: ThemeMode,
  val labelRes: Int,
  val descriptionRes: Int,
  val icon: ImageVector,
  val testTag: String,
)

private val ThemeOptions =
  listOf(
    ThemeOptionUi(
      mode = ThemeMode.SYSTEM,
      labelRes = R.string.settings_theme_system,
      descriptionRes = R.string.settings_theme_system_desc,
      icon = Icons.Outlined.BrightnessAuto,
      testTag = "theme_option_system",
    ),
    ThemeOptionUi(
      mode = ThemeMode.LIGHT,
      labelRes = R.string.settings_theme_light,
      descriptionRes = R.string.settings_theme_light_desc,
      icon = Icons.Outlined.LightMode,
      testTag = "theme_option_light",
    ),
    ThemeOptionUi(
      mode = ThemeMode.DARK,
      labelRes = R.string.settings_theme_dark,
      descriptionRes = R.string.settings_theme_dark_desc,
      icon = Icons.Outlined.DarkMode,
      testTag = "theme_option_dark",
    ),
  )

@Composable
fun SettingsScreen(
  themeMode: ThemeMode,
  onThemeModeSelected: (ThemeMode) -> Unit,
  onExitPreview: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.lg),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
      Text(
        text = stringResource(R.string.settings_appearance_section),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = SparkSpacing.xs),
      )

      Spacer(modifier = Modifier.height(SparkSpacing.xs))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = SparkSpacing.sm)) {
          Column(modifier = Modifier.padding(horizontal = SparkSpacing.md)) {
            Text(
              text = stringResource(R.string.settings_theme_label),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(SparkSpacing.xxs))
            Text(
              text = stringResource(R.string.settings_theme_description),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Spacer(modifier = Modifier.height(SparkSpacing.sm))

          Column(modifier = Modifier.fillMaxWidth().selectableGroup()) {
            ThemeOptions.forEachIndexed { index, option ->
              val isSelected = themeMode == option.mode
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag(option.testTag)
                    .selectable(
                      selected = isSelected,
                      onClick = { onThemeModeSelected(option.mode) },
                      role = Role.RadioButton,
                    )
                    .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SparkSpacing.md),
              ) {
                Icon(
                  imageVector = option.icon,
                  contentDescription = null,
                  tint =
                    if (isSelected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(option.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(option.descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(SparkSpacing.xs))
                RadioButton(
                  selected = isSelected,
                  onClick = null,
                )
              }
              if (index < ThemeOptions.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = SparkSpacing.md),
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.lg))

      Text(
        text = stringResource(R.string.settings_preview_section),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = SparkSpacing.xs),
      )

      Spacer(modifier = Modifier.height(SparkSpacing.xs))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
          Text(
            text = stringResource(R.string.settings_exit_preview_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(SparkSpacing.xxs))
          Text(
            text = stringResource(R.string.settings_exit_preview_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(SparkSpacing.md))
          OutlinedButton(
            onClick = onExitPreview,
            modifier = Modifier.fillMaxWidth().testTag("settings_exit_preview_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.Logout,
              contentDescription = null,
            )
            Spacer(modifier = Modifier.width(SparkSpacing.xs))
            Text(stringResource(R.string.settings_exit_preview_button))
          }
        }
      }
    }
  }
}
