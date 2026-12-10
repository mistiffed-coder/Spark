package app.sparksocial.android.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import app.sparksocial.android.R

sealed interface SparkDestination {
  val route: String
  @get:StringRes val titleRes: Int

  data object Login : SparkDestination {
    override val route: String = "login"
    override val titleRes: Int = R.string.nav_login
  }

  data object Signup : SparkDestination {
    override val route: String = "signup"
    override val titleRes: Int = R.string.nav_signup
  }

  data object Home : SparkDestination {
    override val route: String = "home"
    override val titleRes: Int = R.string.nav_home
  }

  data object Reels : SparkDestination {
    override val route: String = "reels"
    override val titleRes: Int = R.string.nav_reels
  }

  data object Groups : SparkDestination {
    override val route: String = "groups"
    override val titleRes: Int = R.string.nav_groups
  }

  data object GroupDetail : SparkDestination {
    const val ARG_GROUP_ID = "groupId"
    override val route: String = "group/{$ARG_GROUP_ID}"
    override val titleRes: Int = R.string.nav_group_detail

    fun createRoute(groupId: String): String = "group/$groupId"
  }

  data object Shopping : SparkDestination {
    override val route: String = "shopping"
    override val titleRes: Int = R.string.nav_shopping
  }

  data object ProductDetail : SparkDestination {
    const val ARG_PRODUCT_ID = "productId"
    override val route: String = "product/{$ARG_PRODUCT_ID}"
    override val titleRes: Int = R.string.nav_product_detail

    fun createRoute(productId: String): String = "product/$productId"
  }

  data object Cart : SparkDestination {
    override val route: String = "cart"
    override val titleRes: Int = R.string.nav_cart
  }

  data object Profile : SparkDestination {
    override val route: String = "profile"
    override val titleRes: Int = R.string.nav_profile
  }

  data object Messages : SparkDestination {
    override val route: String = "messages"
    override val titleRes: Int = R.string.nav_messages
  }

  data object Chat : SparkDestination {
    const val ARG_CONVERSATION_ID = "conversationId"
    override val route: String = "chat/{$ARG_CONVERSATION_ID}"
    override val titleRes: Int = R.string.nav_chat

    fun createRoute(conversationId: String): String = "chat/$conversationId"
  }

  data object Settings : SparkDestination {
    override val route: String = "settings"
    override val titleRes: Int = R.string.nav_settings
  }

  data object About : SparkDestination {
    override val route: String = "about"
    override val titleRes: Int = R.string.nav_about
  }

  data object Help : SparkDestination {
    override val route: String = "help"
    override val titleRes: Int = R.string.nav_help
  }

  companion object {
    val allDestinations: List<SparkDestination> =
      listOf(
        Login,
        Signup,
        Home,
        Reels,
        Groups,
        GroupDetail,
        Shopping,
        ProductDetail,
        Cart,
        Profile,
        Messages,
        Chat,
        Settings,
        About,
        Help,
      )

    fun fromRoute(route: String?): SparkDestination {
      if (route == null) return Home
      allDestinations.firstOrNull { it.route == route }?.let { return it }
      return when {
        route.startsWith("group/") -> GroupDetail
        route.startsWith("product/") -> ProductDetail
        route.startsWith("chat/") -> Chat
        else -> Home
      }
    }
  }
}

enum class BottomBarDestination(
  val destination: SparkDestination,
  @get:StringRes val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(
    destination = SparkDestination.Home,
    labelRes = R.string.nav_home,
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "bottom_nav_home",
  ),
  REELS(
    destination = SparkDestination.Reels,
    labelRes = R.string.nav_reels,
    selectedIcon = Icons.Filled.PlayCircle,
    unselectedIcon = Icons.Outlined.PlayCircle,
    testTag = "bottom_nav_reels",
  ),
  GROUPS(
    destination = SparkDestination.Groups,
    labelRes = R.string.nav_groups,
    selectedIcon = Icons.Filled.Groups,
    unselectedIcon = Icons.Outlined.Groups,
    testTag = "bottom_nav_groups",
  ),
  SHOPPING(
    destination = SparkDestination.Shopping,
    labelRes = R.string.nav_shopping,
    selectedIcon = Icons.Filled.ShoppingBag,
    unselectedIcon = Icons.Outlined.ShoppingBag,
    testTag = "bottom_nav_shopping",
  ),
  PROFILE(
    destination = SparkDestination.Profile,
    labelRes = R.string.nav_profile,
    selectedIcon = Icons.Filled.Person,
    unselectedIcon = Icons.Outlined.Person,
    testTag = "bottom_nav_profile",
  ),
}

enum class DrawerDestination(
  val destination: SparkDestination,
  @get:StringRes val labelRes: Int,
  val icon: ImageVector,
  val testTag: String,
) {
  SETTINGS(
    destination = SparkDestination.Settings,
    labelRes = R.string.nav_settings,
    icon = Icons.Outlined.Settings,
    testTag = "drawer_nav_settings",
  ),
  ABOUT(
    destination = SparkDestination.About,
    labelRes = R.string.nav_about,
    icon = Icons.Outlined.Info,
    testTag = "drawer_nav_about",
  ),
  HELP(
    destination = SparkDestination.Help,
    labelRes = R.string.nav_help,
    icon = Icons.AutoMirrored.Outlined.HelpOutline,
    testTag = "drawer_nav_help",
  ),
}
