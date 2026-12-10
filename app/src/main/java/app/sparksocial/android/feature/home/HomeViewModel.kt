package app.sparksocial.android.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.FeedPost
import app.sparksocial.android.core.data.repository.FeedRepository
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(
  private val feedRepository: FeedRepository,
) : ViewModel() {
  val posts: StateFlow<List<FeedPost>> = feedRepository.posts

  fun toggleLike(postId: String) {
    feedRepository.togglePostLike(postId)
  }

  fun toggleSave(postId: String) {
    feedRepository.togglePostSave(postId)
  }

  fun addComment(postId: String, commentText: String) {
    feedRepository.addPostComment(postId, commentText)
  }

  companion object {
    fun factory(feedRepository: FeedRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return HomeViewModel(feedRepository) as T
        }
      }
  }
}
