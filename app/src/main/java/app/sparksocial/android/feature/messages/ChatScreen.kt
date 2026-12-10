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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.ChatMessage
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun ChatScreen(
  conversationId: String,
  viewModel: MessagesViewModel,
  modifier: Modifier = Modifier,
) {
  val conversations by viewModel.conversations.collectAsStateWithLifecycle()
  val conversation = conversations.firstOrNull { it.id == conversationId } ?: return
  var draft by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(conversation.messages.size) {
    if (conversation.messages.isNotEmpty()) {
      listState.animateScrollToItem(conversation.messages.lastIndex)
    }
  }

  Column(
    modifier = modifier.fillMaxSize().imePadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${conversation.participantName} (${conversation.participantHandle})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        SampleDataBadge()
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
      ) {
        items(conversation.messages, key = { it.id }) { message ->
          ChatBubble(message = message)
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text(stringResource(R.string.chat_input_hint)) },
          modifier = Modifier.weight(1f).testTag("chat_message_input"),
          maxLines = 3,
        )
        IconButton(
          onClick = {
            if (draft.isNotBlank()) {
              viewModel.sendLocalPreviewMessage(conversation.id, draft)
              draft = ""
            }
          },
          enabled = draft.isNotBlank(),
          modifier = Modifier.testTag("chat_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = stringResource(R.string.chat_send_cd),
          )
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = if (message.isFromMe) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    Column(
      horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start,
      modifier = Modifier.widthIn(max = 300.dp),
    ) {
      Surface(
        shape = MaterialTheme.shapes.medium,
        color =
          if (message.isFromMe) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
          },
        contentColor =
          if (message.isFromMe) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.onSurface
          },
      ) {
        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.sm),
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text =
          if (message.isLocalPreviewOnly) {
            "${message.timeLabel} · ${stringResource(R.string.chat_local_preview_status)}"
          } else {
            message.timeLabel
          },
        style = MaterialTheme.typography.labelMedium,
        color =
          if (message.isLocalPreviewOnly) {
            MaterialTheme.colorScheme.secondary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
      )
    }
  }
}
