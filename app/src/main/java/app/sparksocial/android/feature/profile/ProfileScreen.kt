package app.sparksocial.android.feature.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun ProfileScreen(
  viewModel: ProfileViewModel,
  modifier: Modifier = Modifier,
) {
  val profile by viewModel.profile.collectAsStateWithLifecycle()
  var showEditDialog by rememberSaveable { mutableStateOf(false) }
  var selectedPostId by rememberSaveable { mutableStateOf<String?>(null) }

  val postRows = profile.posts.chunked(3)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.md),
    ) {
      item(key = "profile_header") {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
            SampleDataBadge()
            Spacer(modifier = Modifier.height(SparkSpacing.sm))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(SparkSpacing.md),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SparkAvatar(name = profile.displayName, seed = 0, size = 68.dp)
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = profile.displayName,
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = profile.handle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            if (profile.bio.isNotBlank()) {
              Spacer(modifier = Modifier.height(SparkSpacing.sm))
              Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Spacer(modifier = Modifier.height(SparkSpacing.md))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              ProfileStat(
                count = profile.posts.size,
                label = stringResource(R.string.profile_posts_label),
              )
              ProfileStat(
                count = profile.followersCount,
                label = stringResource(R.string.profile_followers_label),
              )
              ProfileStat(
                count = profile.followingCount,
                label = stringResource(R.string.profile_following_label),
              )
            }

            Spacer(modifier = Modifier.height(SparkSpacing.md))

            FilledTonalButton(
              onClick = { showEditDialog = true },
              modifier = Modifier.fillMaxWidth().testTag("profile_edit_button"),
            ) {
              Text(stringResource(R.string.profile_edit_button))
            }
          }
        }
      }

      item(key = "posts_heading") {
        Text(
          text = stringResource(R.string.profile_posts_heading),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = SparkSpacing.xxs),
        )
      }

      items(postRows, key = { row -> row.joinToString("_") { it.id } }) { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
        ) {
          row.forEach { tile ->
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .aspectRatio(1f)
                  .clip(MaterialTheme.shapes.small)
                  .clickable { selectedPostId = tile.id },
            ) {
              SparkLocalIllustration(
                spec = tile.artwork,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
          repeat(3 - row.size) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      initialName = profile.displayName,
      initialBio = profile.bio,
      onDismiss = { showEditDialog = false },
      onSave = { name, bio ->
        if (viewModel.updateProfile(name, bio)) {
          showEditDialog = false
        }
      },
    )
  }

  val selectedTile = profile.posts.firstOrNull { it.id == selectedPostId }
  if (selectedTile != null) {
    AlertDialog(
      onDismissRequest = { selectedPostId = null },
      title = { Text(selectedTile.title) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm)) {
          SparkLocalIllustration(
            spec = selectedTile.artwork,
            modifier =
              Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(MaterialTheme.shapes.small),
          )
          Text(
            text = selectedTile.caption,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedPostId = null }) {
          Text(stringResource(R.string.profile_close_button))
        }
      },
    )
  }
}

@Composable
private fun ProfileStat(
  count: Int,
  label: String,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = count.toString(),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun EditProfileDialog(
  initialName: String,
  initialBio: String,
  onDismiss: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var name by rememberSaveable { mutableStateOf(initialName) }
  var bio by rememberSaveable { mutableStateOf(initialBio) }
  var showNameError by rememberSaveable { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.profile_edit_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm)) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            if (showNameError && it.isNotBlank()) showNameError = false
          },
          label = { Text(stringResource(R.string.profile_name_label)) },
          isError = showNameError,
          supportingText =
            if (showNameError) {
              { Text(stringResource(R.string.profile_name_error)) }
            } else {
              null
            },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          label = { Text(stringResource(R.string.profile_bio_label)) },
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.trim().isEmpty()) {
            showNameError = true
          } else {
            onSave(name, bio)
          }
        },
      ) {
        Text(stringResource(R.string.profile_save_button))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.profile_cancel_button))
      }
    },
  )
}
