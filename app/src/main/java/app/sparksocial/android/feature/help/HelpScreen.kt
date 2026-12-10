package app.sparksocial.android.feature.help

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
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.FaqItem
import app.sparksocial.android.core.data.repository.HelpRepository
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkSpacing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HelpViewModel(
  helpRepository: HelpRepository,
) : ViewModel() {
  val faqs: StateFlow<List<FaqItem>> = helpRepository.faqs

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  companion object {
    fun factory(helpRepository: HelpRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return HelpViewModel(helpRepository) as T
        }
      }
  }
}

@Composable
fun HelpScreen(
  viewModel: HelpViewModel,
  modifier: Modifier = Modifier,
) {
  val faqs by viewModel.faqs.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  var expandedFaqId by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredFaqs by
    remember(faqs, searchQuery) {
      derivedStateOf {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
          faqs
        } else {
          faqs.filter { item ->
            item.question.lowercase().contains(q) ||
              item.answer.lowercase().contains(q) ||
              item.category.lowercase().contains(q)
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
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
    ) {
      item(key = "help_header") {
        Column(verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm)) {
          SampleDataBadge()
          OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = { Text(stringResource(R.string.help_search_hint)) },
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
            modifier = Modifier.fillMaxWidth().testTag("help_search_input"),
          )
        }
      }

      if (filteredFaqs.isEmpty()) {
        item(key = "help_empty") {
          Text(
            text = stringResource(R.string.help_empty_search),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = SparkSpacing.lg),
          )
        }
      } else {
        items(filteredFaqs, key = { it.id }) { item ->
          val expanded = expandedFaqId == item.id
          FaqCard(
            item = item,
            expanded = expanded,
            onToggle = {
              expandedFaqId = if (expanded) null else item.id
            },
          )
        }
      }
    }
  }
}

@Composable
private fun FaqCard(
  item: FaqItem,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  Card(
    onClick = onToggle,
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
      Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ) {
        Text(
          text = item.category,
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.padding(horizontal = SparkSpacing.xs, vertical = 2.dp),
        )
      }
      Spacer(modifier = Modifier.height(SparkSpacing.xs))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.question,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f).padding(end = SparkSpacing.sm),
        )
        Icon(
          imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
          contentDescription =
            stringResource(if (expanded) R.string.cd_collapse_faq else R.string.cd_expand_faq),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = SparkSpacing.sm),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          Text(
            text = item.answer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
