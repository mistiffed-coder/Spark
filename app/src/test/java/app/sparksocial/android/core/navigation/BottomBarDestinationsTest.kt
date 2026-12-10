package app.sparksocial.android.core.navigation

import app.sparksocial.android.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomBarDestinationsTest {

  @Test
  fun bottomBarDestinations_containsFiveExpectedTabsInOrder() {
    val destinations = BottomBarDestination.entries

    assertEquals(5, destinations.size)
    assertEquals(
      listOf(
        SparkDestination.Home,
        SparkDestination.Reels,
        SparkDestination.Groups,
        SparkDestination.Shopping,
        SparkDestination.Profile,
      ),
      destinations.map { it.destination },
    )
    assertEquals(
      listOf(
        R.string.nav_home,
        R.string.nav_reels,
        R.string.nav_groups,
        R.string.nav_shopping,
        R.string.nav_profile,
      ),
      destinations.map { it.labelRes },
    )
  }

  @Test
  fun bottomBarDestinations_haveUniqueRoutesAndTagsAndDoNotOverlapDrawer() {
    val bottomRoutes = BottomBarDestination.entries.map { it.destination.route }
    val bottomTags = BottomBarDestination.entries.map { it.testTag }
    val drawerRoutes = DrawerDestination.entries.map { it.destination.route }.toSet()

    assertEquals(bottomRoutes.size, bottomRoutes.toSet().size)
    assertEquals(bottomTags.size, bottomTags.toSet().size)
    assertTrue(bottomRoutes.all { it.isNotBlank() })
    assertTrue(bottomRoutes.none { it in drawerRoutes })
  }

  @Test
  fun fromRoute_resolvesKnownAndFallbackRoutes() {
    SparkDestination.allDestinations.forEach { destination ->
      assertEquals(destination, SparkDestination.fromRoute(destination.route))
    }
    assertEquals(SparkDestination.Home, SparkDestination.fromRoute(null))
    assertEquals(SparkDestination.Home, SparkDestination.fromRoute("nonexistent"))
  }
}
