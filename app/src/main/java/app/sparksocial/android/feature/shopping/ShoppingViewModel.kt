package app.sparksocial.android.feature.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.sparksocial.android.core.data.model.CartItem
import app.sparksocial.android.core.data.model.Product
import app.sparksocial.android.core.data.model.ProductCategory
import app.sparksocial.android.core.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ShoppingViewModel(
  private val shoppingRepository: ShoppingRepository,
) : ViewModel() {
  val products: StateFlow<List<Product>> = shoppingRepository.products
  val cartItems: StateFlow<List<CartItem>> = shoppingRepository.cartItems

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
  val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

  private val _wishlistOnly = MutableStateFlow(false)
  val wishlistOnly: StateFlow<Boolean> = _wishlistOnly.asStateFlow()

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun onCategorySelected(category: ProductCategory) {
    _selectedCategory.value = category
  }

  fun toggleWishlistFilter() {
    _wishlistOnly.value = !_wishlistOnly.value
  }

  fun toggleProductWishlist(productId: String) {
    shoppingRepository.toggleWishlist(productId)
  }

  fun addToCart(productId: String) {
    shoppingRepository.addToCart(productId)
  }

  fun updateCartQuantity(productId: String, delta: Int) {
    shoppingRepository.updateCartQuantity(productId, delta)
  }

  fun removeFromCart(productId: String) {
    shoppingRepository.removeFromCart(productId)
  }

  companion object {
    fun factory(shoppingRepository: ShoppingRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return ShoppingViewModel(shoppingRepository) as T
        }
      }
  }
}
