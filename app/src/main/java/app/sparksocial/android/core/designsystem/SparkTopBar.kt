package app.sparksocial.android.core.designsystem

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import app.sparksocial.android.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SparkTopBar(
  title: String,
  onMenuClick: (() -> Unit)? = null,
  onBackClick: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  modifier: Modifier = Modifier,
) {
  TopAppBar(
    modifier = modifier,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    },
    navigationIcon = {
      when {
        onBackClick != null -> {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier.testTag("top_bar_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_navigate_back),
            )
          }
        }
        onMenuClick != null -> {
          IconButton(
            onClick = onMenuClick,
            modifier = Modifier.testTag("top_bar_menu_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Menu,
              contentDescription = stringResource(R.string.cd_open_menu),
            )
          }
        }
      }
    },
    actions = actions,
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        actionIconContentColor = MaterialTheme.colorScheme.onSurface,
      ),
  )
}
