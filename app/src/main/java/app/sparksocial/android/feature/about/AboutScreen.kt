package app.sparksocial.android.feature.about

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sparksocial.android.BuildConfig
import app.sparksocial.android.R
import app.sparksocial.android.core.designsystem.SparkAmber
import app.sparksocial.android.core.designsystem.SparkIndigo
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
  val emblemDescription = stringResource(R.string.about_app_icon_cd)

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.xl),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier =
          Modifier.size(88.dp).semantics {
            contentDescription = emblemDescription
          },
        shape = MaterialTheme.shapes.large,
        color = SparkIndigo,
        tonalElevation = 4.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.size(48.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val innerOffset = w * 0.14f
            val sparkPath =
              Path().apply {
                moveTo(cx, 0f)
                lineTo(cx + innerOffset, cy - innerOffset)
                lineTo(w, cy)
                lineTo(cx + innerOffset, cy + innerOffset)
                lineTo(cx, h)
                lineTo(cx - innerOffset, cy + innerOffset)
                lineTo(0f, cy)
                lineTo(cx - innerOffset, cy - innerOffset)
                close()
              }
            drawPath(path = sparkPath, color = SparkAmber)
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.md))

      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.lg))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
          AboutInfoRow(
            label = stringResource(R.string.about_version_label),
            value =
              stringResource(
                R.string.about_version_value,
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE,
              ),
          )
          HorizontalDivider(
            modifier = Modifier.padding(vertical = SparkSpacing.sm),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          AboutInfoRow(
            label = stringResource(R.string.about_build_label),
            value = BuildConfig.VERSION_CODE.toString(),
          )
          HorizontalDivider(
            modifier = Modifier.padding(vertical = SparkSpacing.sm),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          AboutInfoRow(
            label = stringResource(R.string.about_package_label),
            value = BuildConfig.APPLICATION_ID,
          )
        }
      }
    }
  }
}

@Composable
private fun AboutInfoRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = SparkSpacing.md),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(1f, fill = false),
    )
  }
}
