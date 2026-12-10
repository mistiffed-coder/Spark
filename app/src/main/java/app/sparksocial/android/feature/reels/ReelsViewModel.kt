package app.sparksocial.android.feature.reels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.ReelItem
import app.sparksocial.android.core.data.repository.FeedRepository
import kotlinx.coroutines.flow.StateFlow

class ReelsViewModel(
  private val feedRepository: FeedRepository,
) : ViewModel() {
  val reels: StateFlow<List<ReelItem>> = feedRepository.reels

  fun toggleLike(reelId: String) {
    feedRepository.toggleReelLike(reelId)
  }

  fun toggleSave(reelId: String) {
    feedRepository.toggleReelSave(reelId)
  }

  fun addComment(reelId: String, commentText: String) {
    feedRepository.addReelComment(reelId, commentText)
  }

  companion object {
    fun factory(feedRepository: FeedRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ReelsViewModel(feedRepository) as T
        }
      }
  }
}
