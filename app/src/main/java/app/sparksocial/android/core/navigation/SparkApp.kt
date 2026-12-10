package app.sparksocial.android.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.sparksocial.android.AppContainer
import app.sparksocial.android.R
import app.sparksocial.android.core.data.ThemeMode
import app.sparksocial.android.core.data.model.CartCalculator
import app.sparksocial.android.core.designsystem.SparkAmber
import app.sparksocial.android.core.designsystem.SparkIndigo
import app.sparksocial.android.core.designsystem.SparkSpacing
import app.sparksocial.android.core.designsystem.SparkTopBar
import app.sparksocial.android.feature.about.AboutScreen
import app.sparksocial.android.feature.auth.LoginScreen
import app.sparksocial.android.feature.auth.SignupScreen
import app.sparksocial.android.feature.groups.GroupDetailScreen
import app.sparksocial.android.feature.groups.GroupsScreen
import app.sparksocial.android.feature.groups.GroupsViewModel
import app.sparksocial.android.feature.help.HelpScreen
import app.sparksocial.android.feature.help.HelpViewModel
import app.sparksocial.android.feature.home.HomeScreen
import app.sparksocial.android.feature.home.HomeViewModel
import app.sparksocial.android.feature.messages.ChatScreen
import app.sparksocial.android.feature.messages.MessagesScreen
import app.sparksocial.android.feature.messages.MessagesViewModel
import app.sparksocial.android.feature.profile.ProfileScreen
import app.sparksocial.android.feature.profile.ProfileViewModel
import app.sparksocial.android.feature.reels.ReelsScreen
import app.sparksocial.android.feature.reels.ReelsViewModel
import app.sparksocial.android.feature.settings.SettingsScreen
import app.sparksocial.android.feature.shopping.CartScreen
import app.sparksocial.android.feature.shopping.ProductDetailScreen
import app.sparksocial.android.feature.shopping.ShoppingScreen
import app.sparksocial.android.feature.shopping.ShoppingViewModel
import kotlinx.coroutines.launch

@Composable
fun SparkApp(
  appContainer: AppContainer,
  themeMode: ThemeMode,
  onThemeModeSelected: (ThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val navController = rememberNavController()
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val coroutineScope = rememberCoroutineScope()

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val currentDestination = SparkDestination.fromRoute(currentRoute)

  val isTopLevelTab =
    BottomBarDestination.entries.any { it.destination.route == currentDestination.route }
  val isDrawerScreen =
    DrawerDestination.entries.any { it.destination.route == currentDestination.route }
  val drawerGesturesEnabled = isTopLevelTab || isDrawerScreen
  val showTopBar = currentDestination != SparkDestination.Login

  val cartItems by appContainer.shoppingRepository.cartItems.collectAsStateWithLifecycle()
  val cartCount = CartCalculator.calculateTotalQuantity(cartItems)

  BackHandler(enabled = drawerState.isOpen) {
    coroutineScope.launch { drawerState.close() }
  }

  ModalNavigationDrawer(
    modifier = modifier,
    drawerState = drawerState,
    gesturesEnabled = drawerGesturesEnabled,
    drawerContent = {
      SparkDrawerSheet(
        currentDestination = currentDestination,
        onDrawerItemClick = { item ->
          coroutineScope.launch { drawerState.close() }
          navigateToDrawerDestination(
            navController = navController,
            currentRoute = currentRoute,
            targetDestination = item.destination,
          )
        },
      )
    },
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        if (showTopBar) {
          SparkTopBar(
            title = stringResource(currentDestination.titleRes),
            onMenuClick =
              if (drawerGesturesEnabled) {
                { coroutineScope.launch { drawerState.open() } }
              } else {
                null
              },
            onBackClick =
              if (!drawerGesturesEnabled) {
                { navController.popBackStack() }
              } else {
                null
              },
            actions = {
              when (currentDestination) {
                SparkDestination.Home -> {
                  IconButton(
                    onClick = {
                      navController.navigate(SparkDestination.Messages.route) {
                        launchSingleTop = true
                      }
                    },
                    modifier = Modifier.testTag("top_bar_messages_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.ChatBubbleOutline,
                      contentDescription = stringResource(R.string.cd_messages),
                    )
                  }
                }
                SparkDestination.Shopping, SparkDestination.ProductDetail -> {
                  IconButton(
                    onClick = {
                      navController.navigate(SparkDestination.Cart.route) {
                        launchSingleTop = true
                      }
                    },
                    modifier = Modifier.testTag("top_bar_cart_button"),
                  ) {
                    BadgedBox(
                      badge = {
                        if (cartCount > 0) {
                          Badge { Text(cartCount.toString()) }
                        }
                      },
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription =
                          if (cartCount > 0) {
                            stringResource(R.string.cd_cart_with_count, cartCount)
                          } else {
                            stringResource(R.string.cd_cart)
                          },
                      )
                    }
                  }
                }
                else -> {}
              }
            },
          )
        }
      },
      bottomBar = {
        if (isTopLevelTab) {
          SparkBottomBar(
            currentDestination = currentDestination,
            onTabSelected = { item ->
              navigateToBottomBarDestination(
                navController = navController,
                currentRoute = currentRoute,
                targetDestination = item.destination,
              )
            },
          )
        }
      },
    ) { innerPadding ->
      NavHost(
        navController = navController,
        startDestination = SparkDestination.Login.route,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        composable(SparkDestination.Login.route) {
          LoginScreen(
            onNavigateToSignup = {
              navController.navigate(SparkDestination.Signup.route) {
                launchSingleTop = true
              }
            },
            onPreviewApp = {
              navController.navigate(SparkDestination.Home.route) {
                popUpTo(SparkDestination.Login.route) { inclusive = true }
                launchSingleTop = true
              }
            },
          )
        }

        composable(SparkDestination.Signup.route) {
          SignupScreen(
            onBackToLogin = { navController.popBackStack() },
          )
        }

        composable(SparkDestination.Home.route) {
          val vm: HomeViewModel =
            viewModel(factory = HomeViewModel.factory(appContainer.feedRepository))
          HomeScreen(viewModel = vm)
        }

        composable(SparkDestination.Reels.route) {
          val vm: ReelsViewModel =
            viewModel(factory = ReelsViewModel.factory(appContainer.feedRepository))
          ReelsScreen(viewModel = vm)
        }

        composable(SparkDestination.Groups.route) {
          val vm: GroupsViewModel =
            viewModel(factory = GroupsViewModel.factory(appContainer.groupsRepository))
          GroupsScreen(
            viewModel = vm,
            onOpenGroupDetail = { groupId ->
              navController.navigate(SparkDestination.GroupDetail.createRoute(groupId)) {
                launchSingleTop = true
              }
            },
          )
        }

        composable(
          route = SparkDestination.GroupDetail.route,
          arguments =
            listOf(
              navArgument(SparkDestination.GroupDetail.ARG_GROUP_ID) {
                type = NavType.StringType
              },
            ),
        ) { backStackEntry ->
          val groupId =
            backStackEntry.arguments?.getString(SparkDestination.GroupDetail.ARG_GROUP_ID).orEmpty()
          val vm: GroupsViewModel =
            viewModel(factory = GroupsViewModel.factory(appContainer.groupsRepository))
          GroupDetailScreen(groupId = groupId, viewModel = vm)
        }

        composable(SparkDestination.Shopping.route) {
          val vm: ShoppingViewModel =
            viewModel(factory = ShoppingViewModel.factory(appContainer.shoppingRepository))
          ShoppingScreen(
            viewModel = vm,
            onOpenProductDetail = { productId ->
              navController.navigate(SparkDestination.ProductDetail.createRoute(productId)) {
                launchSingleTop = true
              }
            },
          )
        }

        composable(
          route = SparkDestination.ProductDetail.route,
          arguments =
            listOf(
              navArgument(SparkDestination.ProductDetail.ARG_PRODUCT_ID) {
                type = NavType.StringType
              },
            ),
        ) { backStackEntry ->
          val productId =
            backStackEntry.arguments?.getString(SparkDestination.ProductDetail.ARG_PRODUCT_ID).orEmpty()
          val vm: ShoppingViewModel =
            viewModel(factory = ShoppingViewModel.factory(appContainer.shoppingRepository))
          ProductDetailScreen(productId = productId, viewModel = vm)
        }

        composable(SparkDestination.Cart.route) {
          val vm: ShoppingViewModel =
            viewModel(factory = ShoppingViewModel.factory(appContainer.shoppingRepository))
          CartScreen(
            viewModel = vm,
            onBrowseShopping = { navController.popBackStack() },
          )
        }

        composable(SparkDestination.Profile.route) {
          val vm: ProfileViewModel =
            viewModel(factory = ProfileViewModel.factory(appContainer.profileRepository))
          ProfileScreen(viewModel = vm)
        }

        composable(SparkDestination.Messages.route) {
          val vm: MessagesViewModel =
            viewModel(factory = MessagesViewModel.factory(appContainer.messagesRepository))
          MessagesScreen(
            viewModel = vm,
            onOpenConversation = { conversationId ->
              navController.navigate(SparkDestination.Chat.createRoute(conversationId)) {
                launchSingleTop = true
              }
            },
          )
        }

        composable(
          route = SparkDestination.Chat.route,
          arguments =
            listOf(
              navArgument(SparkDestination.Chat.ARG_CONVERSATION_ID) {
                type = NavType.StringType
              },
            ),
        ) { backStackEntry ->
          val conversationId =
            backStackEntry.arguments?.getString(SparkDestination.Chat.ARG_CONVERSATION_ID).orEmpty()
          val vm: MessagesViewModel =
            viewModel(factory = MessagesViewModel.factory(appContainer.messagesRepository))
          ChatScreen(conversationId = conversationId, viewModel = vm)
        }

        composable(SparkDestination.Settings.route) {
          SettingsScreen(
            themeMode = themeMode,
            onThemeModeSelected = onThemeModeSelected,
            onExitPreview = {
              navController.navigate(SparkDestination.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
              }
            },
          )
        }

        composable(SparkDestination.About.route) { AboutScreen() }

        composable(SparkDestination.Help.route) {
          val vm: HelpViewModel =
            viewModel(factory = HelpViewModel.factory(appContainer.helpRepository))
          HelpScreen(viewModel = vm)
        }
      }
    }
  }
}

@Composable
private fun SparkDrawerSheet(
  currentDestination: SparkDestination,
  onDrawerItemClick: (DrawerDestination) -> Unit,
) {
  ModalDrawerSheet {
    BoxWithConstraints(modifier = Modifier.fillMaxHeight()) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = maxHeight)
            .verticalScroll(rememberScrollState())
            .padding(vertical = SparkSpacing.md),
      ) {
        DrawerBrandHeader()

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(
          modifier = Modifier.padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.sm),
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        DrawerDestination.entries.forEach { item ->
          val selected = currentDestination == item.destination
          NavigationDrawerItem(
            selected = selected,
            onClick = { onDrawerItemClick(item) },
            icon = {
              Icon(
                imageVector = item.icon,
                contentDescription = null,
              )
            },
            label = {
              Text(
                text = stringResource(item.labelRes),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            },
            modifier =
              Modifier
                .padding(NavigationDrawerItemDefaults.ItemPadding)
                .testTag(item.testTag),
          )
        }
      }
    }
  }
}

@Composable
private fun DrawerBrandHeader() {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(horizontal = SparkSpacing.lg, vertical = SparkSpacing.md),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      modifier = Modifier.size(44.dp),
      shape = MaterialTheme.shapes.small,
      color = SparkIndigo,
    ) {
      Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(24.dp)) {
          val w = size.width
          val h = size.height
          val cx = w / 2f
          val cy = h / 2f
          val inner = w * 0.14f
          val path =
            Path().apply {
              moveTo(cx, 0f)
              lineTo(cx + inner, cy - inner)
              lineTo(w, cy)
              lineTo(cx + inner, cy + inner)
              lineTo(cx, h)
              lineTo(cx - inner, cy + inner)
              lineTo(0f, cy)
              lineTo(cx - inner, cy - inner)
              close()
            }
          drawPath(path = path, color = SparkAmber)
        }
      }
    }
    Spacer(modifier = Modifier.width(SparkSpacing.sm))
    Column {
      Text(
        text = stringResource(R.string.drawer_brand_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.drawer_brand_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SparkBottomBar(
  currentDestination: SparkDestination,
  onTabSelected: (BottomBarDestination) -> Unit,
) {
  NavigationBar {
    BottomBarDestination.entries.forEach { item ->
      val selected = currentDestination == item.destination
      NavigationBarItem(
        selected = selected,
        onClick = { onTabSelected(item) },
        icon = {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = null,
          )
        },
        label = {
          Text(
            text = stringResource(item.labelRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        alwaysShowLabel = true,
        modifier = Modifier.testTag(item.testTag),
      )
    }
  }
}

private fun navigateToBottomBarDestination(
  navController: NavHostController,
  currentRoute: String?,
  targetDestination: SparkDestination,
) {
  if (currentRoute == targetDestination.route) return
  navController.navigate(targetDestination.route) {
    popUpTo(SparkDestination.Home.route) {
      saveState = true
    }
    launchSingleTop = true
    restoreState = true
  }
}

private fun navigateToDrawerDestination(
  navController: NavHostController,
  currentRoute: String?,
  targetDestination: SparkDestination,
) {
  if (currentRoute == targetDestination.route) return
  val isCurrentlyOnDrawerRoute =
    DrawerDestination.entries.any { it.destination.route == currentRoute }
  if (isCurrentlyOnDrawerRoute) {
    navController.popBackStack()
  }
  navController.navigate(targetDestination.route) {
    launchSingleTop = true
  }
}
