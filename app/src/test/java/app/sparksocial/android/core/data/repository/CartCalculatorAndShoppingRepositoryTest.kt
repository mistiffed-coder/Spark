package app.sparksocial.android.core.data.repository

import app.sparksocial.android.core.data.model.CartCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartCalculatorAndShoppingRepositoryTest {

  @Test
  fun cartTotals_calculateAndFormatAccuratelyAcrossQuantityUpdates() {
    val repo = InMemoryShoppingRepository()
    val first = repo.products.value[0]
    val second = repo.products.value[1]

    assertEquals(0L, CartCalculator.calculateSubtotalCents(repo.cartItems.value))
    assertEquals("$0.00", CartCalculator.formatUsd(0L))

    repo.addToCart(first.id)
    repo.addToCart(first.id)
    repo.addToCart(second.id)

    val expectedSubtotal = first.priceCents * 2 + second.priceCents
    assertEquals(3, CartCalculator.calculateTotalQuantity(repo.cartItems.value))
    assertEquals(expectedSubtotal, CartCalculator.calculateSubtotalCents(repo.cartItems.value))

    repo.updateCartQuantity(first.id, -1)
    assertEquals(2, CartCalculator.calculateTotalQuantity(repo.cartItems.value))
    assertEquals(
      first.priceCents + second.priceCents,
      CartCalculator.calculateSubtotalCents(repo.cartItems.value),
    )

    repo.updateCartQuantity(first.id, -1)
    assertEquals(1, repo.cartItems.value.size)
    assertEquals(second.priceCents, CartCalculator.calculateSubtotalCents(repo.cartItems.value))
  }

  @Test
  fun formatUsd_formatsCentsWithTwoDecimals() {
    assertEquals("$0.05", CartCalculator.formatUsd(5L))
    assertEquals("$68.50", CartCalculator.formatUsd(6850L))
    assertEquals("$149.00", CartCalculator.formatUsd(14900L))
  }

  @Test
  fun toggleWishlist_updatesProductAndCartItem() {
    val repo = InMemoryShoppingRepository()
    val target = repo.products.value.first { !it.isWishlisted }
    repo.addToCart(target.id)

    assertFalse(repo.products.value.first { it.id == target.id }.isWishlisted)
    repo.toggleWishlist(target.id)

    assertTrue(repo.products.value.first { it.id == target.id }.isWishlisted)
    assertTrue(repo.cartItems.value.first { it.product.id == target.id }.product.isWishlisted)
  }
}
