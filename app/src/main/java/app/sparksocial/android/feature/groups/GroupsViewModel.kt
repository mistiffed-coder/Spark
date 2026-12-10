package app.sparksocial.android.feature.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.SocialGroup
import app.sparksocial.android.core.data.repository.GroupsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GroupsViewModel(
  private val groupsRepository: GroupsRepository,
) : ViewModel() {
  val groups: StateFlow<List<SocialGroup>> = groupsRepository.groups

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun toggleJoin(groupId: String) {
    groupsRepository.toggleJoin(groupId)
  }

  companion object {
    fun factory(groupsRepository: GroupsRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return GroupsViewModel(groupsRepository) as T
        }
      }
  }
}
