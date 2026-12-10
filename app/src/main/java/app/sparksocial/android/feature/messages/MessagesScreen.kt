package app.sparksocial.android.feature.messages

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.Conversation
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun MessagesScreen(
  viewModel: MessagesViewModel,
  onOpenConversation: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val conversations by viewModel.conversations.collectAsStateWithLifecycle()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
    ) {
      item(key = "sample_badge") {
        SampleDataBadge()
      }

      if (conversations.isEmpty()) {
        item(key = "empty") {
          Text(
            text = stringResource(R.string.messages_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        items(conversations, key = { it.id }) { conversation ->
          ConversationCard(
            conversation = conversation,
            onClick = { onOpenConversation(conversation.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun ConversationCard(
  conversation: Conversation,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("conversation_${conversation.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md),
      horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SparkAvatar(name = conversation.participantName, seed = conversation.avatarSeed)
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = conversation.participantName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = conversation.lastTimeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = conversation.lastMessagePreview,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
