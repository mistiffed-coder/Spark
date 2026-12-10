package app.sparksocial.android.feature.groups

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.GroupChannel
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun GroupDetailScreen(
  groupId: String,
  viewModel: GroupsViewModel,
  modifier: Modifier = Modifier,
) {
  val groups by viewModel.groups.collectAsStateWithLifecycle()
  val group = groups.firstOrNull { it.id == groupId } ?: return
  var expandedChannelId by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.md),
    ) {
      item(key = "group_header") {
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
              horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SparkAvatar(name = group.name, seed = group.accentSeed)
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = group.name,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${group.category} · ${stringResource(R.string.groups_members_count, group.memberCount)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(SparkSpacing.sm))
            Text(
              text = group.summary,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(SparkSpacing.md))
            if (group.isJoined) {
              FilledTonalButton(
                onClick = { viewModel.toggleJoin(group.id) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(stringResource(R.string.groups_joined))
              }
            } else {
              Button(
                onClick = { viewModel.toggleJoin(group.id) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(stringResource(R.string.groups_join))
              }
            }
          }
        }
      }

      item(key = "channels_heading") {
        Text(
          text = stringResource(R.string.groups_channels_heading),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = SparkSpacing.xxs),
        )
      }

      items(group.channels, key = { it.id }) { channel ->
        ChannelCard(
          channel = channel,
          expanded = expandedChannelId == channel.id,
          onClick = {
            expandedChannelId = if (expandedChannelId == channel.id) null else channel.id
          },
        )
      }
    }
  }
}

@Composable
private fun ChannelCard(
  channel: GroupChannel,
  expanded: Boolean,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.Tag,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = channel.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = channel.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (channel.unreadCount > 0) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ) {
            Text(
              text = stringResource(R.string.groups_unread_badge, channel.unreadCount),
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = SparkSpacing.xs, vertical = SparkSpacing.xxs),
            )
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = SparkSpacing.sm),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          Text(
            text = channel.recentTopic,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(SparkSpacing.xs))
          Text(
            text = stringResource(R.string.groups_channel_preview_notice),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
