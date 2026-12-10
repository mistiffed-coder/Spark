package app.sparksocial.android.feature.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.CartCalculator
import app.sparksocial.android.core.data.model.CartItem
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun CartScreen(
  viewModel: ShoppingViewModel,
  onBrowseShopping: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val subtotalCents = CartCalculator.calculateSubtotalCents(cartItems)
  val totalQuantity = CartCalculator.calculateTotalQuantity(cartItems)

  if (cartItems.isEmpty()) {
    Box(
      modifier = modifier.fillMaxSize().padding(SparkSpacing.lg),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.size(72.dp),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.ShoppingCart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(32.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(SparkSpacing.md))
        Text(
          text = stringResource(R.string.cart_empty_title),
          style = MaterialTheme.typography.headlineSmall,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SparkSpacing.xs))
        Text(
          text = stringResource(R.string.cart_empty_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SparkSpacing.lg))
        Button(onClick = onBrowseShopping) {
          Text(stringResource(R.string.cart_browse_button))
        }
      }
    }
    return
  }

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
    ) {
      item(key = "badge") {
        SampleDataBadge()
      }
      items(cartItems, key = { it.product.id }) { item ->
        CartItemCard(
          item = item,
          onDecrease = { viewModel.updateCartQuantity(item.product.id, -1) },
          onIncrease = { viewModel.updateCartQuantity(item.product.id, +1) },
          onRemove = { viewModel.removeFromCart(item.product.id) },
        )
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
      tonalElevation = 4.dp,
      color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.cart_items_count_label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = totalQuantity.toString(),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Spacer(modifier = Modifier.height(SparkSpacing.xxs))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.cart_total_label),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = CartCalculator.formatUsd(subtotalCents),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("cart_total_text"),
          )
        }
        Spacer(modifier = Modifier.height(SparkSpacing.sm))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(SparkSpacing.sm))
        Button(
          onClick = {},
          enabled = false,
          modifier = Modifier.fillMaxWidth().testTag("cart_checkout_button"),
        ) {
          Text(stringResource(R.string.cart_checkout_button))
        }
        Spacer(modifier = Modifier.height(SparkSpacing.xxs))
        Text(
          text = stringResource(R.string.cart_checkout_disabled_reason),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun CartItemCard(
  item: CartItem,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  onRemove: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(SparkSpacing.sm),
      horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SparkLocalIllustration(
        spec = item.product.artwork,
        modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small),
      )

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.product.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = CartCalculator.formatUsd(item.lineTotalCents),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onDecrease) {
            Icon(
              imageVector = Icons.Outlined.Remove,
              contentDescription = stringResource(R.string.cart_decrease_qty),
            )
          }
          Text(
            text = item.quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = SparkSpacing.xs),
          )
          IconButton(onClick = onIncrease) {
            Icon(
              imageVector = Icons.Outlined.Add,
              contentDescription = stringResource(R.string.cart_increase_qty),
            )
          }
        }
      }

      IconButton(onClick = onRemove) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cart_remove_item),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
