package app.sparksocial.android.feature.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.Conversation
import app.sparksocial.android.core.data.repository.MessagesRepository
import kotlinx.coroutines.flow.StateFlow

class MessagesViewModel(
  private val messagesRepository: MessagesRepository,
) : ViewModel() {
  val conversations: StateFlow<List<Conversation>> = messagesRepository.conversations

  fun sendLocalPreviewMessage(conversationId: String, text: String) {
    messagesRepository.sendLocalPreviewMessage(conversationId, text)
  }

  companion object {
    fun factory(messagesRepository: MessagesRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return MessagesViewModel(messagesRepository) as T
        }
      }
  }
}
