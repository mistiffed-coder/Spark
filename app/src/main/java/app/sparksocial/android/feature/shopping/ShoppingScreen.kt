package app.sparksocial.android.feature.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.CartCalculator
import app.sparksocial.android.core.data.model.Product
import app.sparksocial.android.core.data.model.ProductCategory
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAmber
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun ShoppingScreen(
  viewModel: ShoppingViewModel,
  onOpenProductDetail: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val products by viewModel.products.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val wishlistOnly by viewModel.wishlistOnly.collectAsStateWithLifecycle()

  val filteredProducts by
    remember(products, searchQuery, selectedCategory, wishlistOnly) {
      derivedStateOf {
        val q = searchQuery.trim().lowercase()
        products.filter { product ->
          val matchesCategory =
            selectedCategory == ProductCategory.ALL || product.category == selectedCategory
          val matchesWishlist = !wishlistOnly || product.isWishlisted
          val matchesQuery =
            q.isEmpty() ||
              product.title.lowercase().contains(q) ||
              product.seller.lowercase().contains(q) ||
              product.category.label.lowercase().contains(q)
          matchesCategory && matchesWishlist && matchesQuery
        }
      }
    }

  val cartQuantities by
    remember(cartItems) {
      derivedStateOf { cartItems.associate { it.product.id to it.quantity } }
    }

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 160.dp),
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
    horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
    verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
  ) {
    item(span = { GridItemSpan(maxLineSpan) }, key = "shopping_controls") {
      Column(verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm)) {
        SampleDataBadge()

        OutlinedTextField(
          value = searchQuery,
          onValueChange = viewModel::onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.shopping_search_hint)) },
          leadingIcon = {
            Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                Icon(
                  imageVector = Icons.Outlined.Clear,
                  contentDescription = stringResource(R.string.groups_clear_search),
                )
              }
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("shopping_search_input"),
        )

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
        ) {
          item(key = "wishlist_chip") {
            FilterChip(
              selected = wishlistOnly,
              onClick = viewModel::toggleWishlistFilter,
              label = { Text(stringResource(R.string.shopping_wishlist_filter)) },
              leadingIcon = {
                Icon(
                  imageVector =
                    if (wishlistOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                  contentDescription = null,
                )
              },
              modifier = Modifier.testTag("shopping_wishlist_chip"),
            )
          }
          items(ProductCategory.entries, key = { it.name }) { category ->
            FilterChip(
              selected = selectedCategory == category,
              onClick = { viewModel.onCategorySelected(category) },
              label = { Text(category.label) },
              modifier = Modifier.testTag("shopping_category_${category.name}"),
            )
          }
        }
      }
    }

    if (filteredProducts.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }, key = "shopping_empty") {
        Text(
          text = stringResource(R.string.shopping_empty),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = SparkSpacing.lg),
        )
      }
    } else {
      items(filteredProducts, key = { it.id }) { product ->
        ProductGridCard(
          product = product,
          quantityInCart = cartQuantities[product.id] ?: 0,
          onToggleWishlist = { viewModel.toggleProductWishlist(product.id) },
          onAddToCart = { viewModel.addToCart(product.id) },
          onClick = { onOpenProductDetail(product.id) },
        )
      }
    }
  }
}

@Composable
private fun ProductGridCard(
  product: Product,
  quantityInCart: Int,
  onToggleWishlist: () -> Unit,
  onAddToCart: () -> Unit,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("product_card_${product.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.sm)) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clip(MaterialTheme.shapes.small),
      ) {
        SparkLocalIllustration(
          spec = product.artwork,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          modifier = Modifier.align(Alignment.TopEnd).padding(SparkSpacing.xxs),
          shape = MaterialTheme.shapes.small,
          color = Color.Black.copy(alpha = 0.45f),
        ) {
          IconButton(
            onClick = onToggleWishlist,
            modifier = Modifier.testTag("wishlist_toggle_${product.id}"),
          ) {
            Icon(
              imageVector =
                if (product.isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                stringResource(
                  if (product.isWishlisted) R.string.cd_wishlist_remove else R.string.cd_wishlist_add,
                ),
              tint = if (product.isWishlisted) SparkAmber else Color.White,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.xs))

      Text(
        text = product.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = product.seller,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(SparkSpacing.xxs))
      Text(
        text = CartCalculator.formatUsd(product.priceCents),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(SparkSpacing.xs))

      FilledTonalButton(
        onClick = onAddToCart,
        modifier = Modifier.fillMaxWidth().testTag("add_to_cart_${product.id}"),
      ) {
        Text(
          text =
            if (quantityInCart > 0) {
              stringResource(R.string.shopping_add_another, quantityInCart)
            } else {
              stringResource(R.string.shopping_add_to_cart)
            },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
