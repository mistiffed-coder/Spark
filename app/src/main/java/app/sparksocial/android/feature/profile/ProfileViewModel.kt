package app.sparksocial.android.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.UserProfile
import app.sparksocial.android.core.data.repository.ProfileRepository
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel(
  private val profileRepository: ProfileRepository,
) : ViewModel() {
  val profile: StateFlow<UserProfile> = profileRepository.profile

  fun updateProfile(displayName: String, bio: String): Boolean {
    if (displayName.trim().isEmpty()) return false
    profileRepository.updateProfile(displayName, bio)
    return true
  }

  companion object {
    fun factory(profileRepository: ProfileRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ProfileViewModel(profileRepository) as T
        }
      }
  }
}
