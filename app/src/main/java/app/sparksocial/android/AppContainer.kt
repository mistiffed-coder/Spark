package app.sparksocial.android

import android.content.Context
import app.sparksocial.android.core.data.ThemeMode
import app.sparksocial.android.core.data.ThemePreferencesRepository
import app.sparksocial.android.core.data.repository.FeedRepository
import app.sparksocial.android.core.data.repository.GroupsRepository
import app.sparksocial.android.core.data.repository.HelpRepository
import app.sparksocial.android.core.data.repository.InMemoryFeedRepository
import app.sparksocial.android.core.data.repository.InMemoryGroupsRepository
import app.sparksocial.android.core.data.repository.InMemoryHelpRepository
import app.sparksocial.android.core.data.repository.InMemoryMessagesRepository
import app.sparksocial.android.core.data.repository.InMemoryProfileRepository
import app.sparksocial.android.core.data.repository.InMemoryShoppingRepository
import app.sparksocial.android.core.data.repository.MessagesRepository
import app.sparksocial.android.core.data.repository.ProfileRepository
import app.sparksocial.android.core.data.repository.ShoppingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  val themePreferencesRepository: ThemePreferencesRepository =
    ThemePreferencesRepository(context.applicationContext)

  val themeMode: StateFlow<ThemeMode> =
    themePreferencesRepository.themeMode.stateIn(
      scope = applicationScope,
      started = SharingStarted.Eagerly,
      initialValue = ThemeMode.SYSTEM,
    )

  val feedRepository: FeedRepository = InMemoryFeedRepository()
  val groupsRepository: GroupsRepository = InMemoryGroupsRepository()
  val messagesRepository: MessagesRepository = InMemoryMessagesRepository()
  val shoppingRepository: ShoppingRepository = InMemoryShoppingRepository()
  val profileRepository: ProfileRepository = InMemoryProfileRepository()
  val helpRepository: HelpRepository = InMemoryHelpRepository()

  fun setThemeMode(mode: ThemeMode) {
    applicationScope.launch { themePreferencesRepository.setThemeMode(mode) }
  }
}
