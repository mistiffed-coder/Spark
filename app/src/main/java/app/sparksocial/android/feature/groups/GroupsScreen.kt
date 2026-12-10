package app.sparksocial.android.feature.groups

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
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.SocialGroup
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun GroupsScreen(
  viewModel: GroupsViewModel,
  onOpenGroupDetail: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val groups by viewModel.groups.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

  val filteredGroups by
    remember(groups, searchQuery) {
      derivedStateOf {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
          groups
        } else {
          groups.filter { group ->
            group.name.lowercase().contains(q) ||
              group.category.lowercase().contains(q) ||
              group.summary.lowercase().contains(q)
          }
        }
      }
    }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.md),
    ) {
      item(key = "header") {
        Column(verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm)) {
          SampleDataBadge()
          OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = { Text(stringResource(R.string.groups_search_hint)) },
            leadingIcon = {
              Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                  Icon(
                    imageVector = Icons.Outlined.Clear,
                    contentDescription = stringResource(R.string.groups_clear_search),
                  )
                }
              }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("groups_search_input"),
          )
        }
      }

      if (filteredGroups.isEmpty()) {
        item(key = "empty") {
          Text(
            text = stringResource(R.string.groups_empty_search),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = SparkSpacing.lg),
          )
        }
      } else {
        items(filteredGroups, key = { it.id }) { group ->
          GroupCard(
            group = group,
            onToggleJoin = { viewModel.toggleJoin(group.id) },
            onClick = { onOpenGroupDetail(group.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun GroupCard(
  group: SocialGroup,
  onToggleJoin: () -> Unit,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("group_card_${group.id}"),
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
        SparkAvatar(name = group.name, seed = group.accentSeed)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = group.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = MaterialTheme.shapes.extraSmall,
              color = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
              Text(
                text = group.category,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = SparkSpacing.xs, vertical = 2.dp),
              )
            }
            Text(
              text = stringResource(R.string.groups_members_count, group.memberCount),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Text(
        text = group.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        if (group.isJoined) {
          FilledTonalButton(
            onClick = onToggleJoin,
            modifier = Modifier.testTag("group_join_${group.id}"),
          ) {
            Text(stringResource(R.string.groups_joined))
          }
        } else {
          Button(
            onClick = onToggleJoin,
            modifier = Modifier.testTag("group_join_${group.id}"),
          ) {
            Text(stringResource(R.string.groups_join))
          }
        }
      }
    }
  }
}
