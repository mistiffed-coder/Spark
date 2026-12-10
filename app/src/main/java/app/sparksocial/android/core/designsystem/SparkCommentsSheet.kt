package app.sparksocial.android.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.PostComment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SparkCommentsSheet(
  comments: List<PostComment>,
  onDismiss: () -> Unit,
  onAddComment: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var draft by rememberSaveable { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = SparkSpacing.md),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.comments_title),
          style = MaterialTheme.typography.titleLarge,
        )
        SampleDataBadge()
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      if (comments.isEmpty()) {
        Text(
          text = stringResource(R.string.comments_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = SparkSpacing.lg),
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
          verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        ) {
          item { Spacer(modifier = Modifier.height(SparkSpacing.xxs)) }
          items(comments, key = { it.id }) { comment ->
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = comment.authorName,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = comment.timestampLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (comment.isLocalPreview) {
                  Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                  ) {
                    Text(
                      text = stringResource(R.string.comments_local_preview_tag),
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          item { Spacer(modifier = Modifier.height(SparkSpacing.xs)) }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = SparkSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text(stringResource(R.string.comments_input_hint)) },
          modifier = Modifier.weight(1f),
          maxLines = 3,
        )
        Button(
          onClick = {
            if (draft.isNotBlank()) {
              onAddComment(draft)
              draft = ""
            }
          },
          enabled = draft.isNotBlank(),
        ) {
          Text(stringResource(R.string.comments_add_button))
        }
      }
    }
  }
}
