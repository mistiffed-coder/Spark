package app.sparksocial.android.feature.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.CartCalculator
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun ProductDetailScreen(
  productId: String,
  viewModel: ShoppingViewModel,
  modifier: Modifier = Modifier,
) {
  val products by viewModel.products.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()

  val product = products.firstOrNull { it.id == productId } ?: return
  val quantityInCart = cartItems.firstOrNull { it.product.id == productId }?.quantity ?: 0

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
      SparkLocalIllustration(
        spec = product.artwork,
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(MaterialTheme.shapes.large),
      )

      Spacer(modifier = Modifier.height(SparkSpacing.md))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SampleDataBadge()
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ) {
            Text(
              text = product.category.label,
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = SparkSpacing.sm, vertical = SparkSpacing.xxs),
            )
          }
        }

        IconButton(onClick = { viewModel.toggleProductWishlist(product.id) }) {
          Icon(
            imageVector =
              if (product.isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription =
              stringResource(
                if (product.isWishlisted) R.string.cd_wishlist_remove else R.string.cd_wishlist_add,
              ),
            tint =
              if (product.isWishlisted) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
          )
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Text(
        text = product.title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.xxs))

      Row(
        horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.shopping_seller_label, product.seller),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = stringResource(R.string.shopping_rating_label, product.rating),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Text(
        text = CartCalculator.formatUsd(product.priceCents),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.md))

      Text(
        text = product.description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.lg))

      Button(
        onClick = { viewModel.addToCart(product.id) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text =
            if (quantityInCart > 0) {
              stringResource(R.string.shopping_add_another, quantityInCart)
            } else {
              stringResource(R.string.shopping_add_to_cart)
            },
        )
      }
    }
  }
}
