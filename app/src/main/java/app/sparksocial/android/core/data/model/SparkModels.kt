package app.sparksocial.android.core.data.model

import java.util.Locale

enum class ArtworkMotif {
  SUNSET_HILLS,
  NEON_CITY,
  COASTAL_WAVES,
  STUDIO_DESK,
  MOUNTAIN_TRAIL,
  SNEAKER_DROP,
  AUDIO_HEADPHONES,
  CERAMIC_BREW,
  CANVAS_TOTE,
  DESK_LAMP,
  SMART_WATCH,
}

data class LocalArtworkSpec(
  val motif: ArtworkMotif,
  val label: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
)

enum class PostType {
  TEXT,
  PHOTO,
  CAROUSEL,
}

data class PostComment(
  val id: String,
  val authorName: String,
  val text: String,
  val timestampLabel: String,
  val isLocalPreview: Boolean = false,
)

data class FeedPost(
  val id: String,
  val authorName: String,
  val authorHandle: String,
  val avatarSeed: Int,
  val timestampLabel: String,
  val type: PostType,
  val bodyText: String,
  val mediaSlides: List<LocalArtworkSpec>,
  val likeCount: Int,
  val isLiked: Boolean,
  val isSaved: Boolean,
  val comments: List<PostComment>,
)

data class ReelItem(
  val id: String,
  val creatorName: String,
  val creatorHandle: String,
  val avatarSeed: Int,
  val caption: String,
  val audioLabel: String,
  val durationLabel: String,
  val artwork: LocalArtworkSpec,
  val likeCount: Int,
  val isLiked: Boolean,
  val isSaved: Boolean,
  val comments: List<PostComment>,
)

data class GroupChannel(
  val id: String,
  val name: String,
  val description: String,
  val recentTopic: String,
  val unreadCount: Int,
)

data class SocialGroup(
  val id: String,
  val name: String,
  val category: String,
  val memberCount: Int,
  val summary: String,
  val isJoined: Boolean,
  val accentSeed: Int,
  val channels: List<GroupChannel>,
)

data class ChatMessage(
  val id: String,
  val senderName: String,
  val text: String,
  val timeLabel: String,
  val isFromMe: Boolean,
  val isLocalPreviewOnly: Boolean = false,
)

data class Conversation(
  val id: String,
  val participantName: String,
  val participantHandle: String,
  val avatarSeed: Int,
  val lastMessagePreview: String,
  val lastTimeLabel: String,
  val messages: List<ChatMessage>,
)

enum class ProductCategory(val label: String) {
  ALL("All"),
  TECH("Tech"),
  APPAREL("Apparel"),
  HOME("Home"),
  AUDIO("Audio"),
  ACCESSORIES("Accessories"),
}

data class Product(
  val id: String,
  val title: String,
  val seller: String,
  val category: ProductCategory,
  val priceCents: Long,
  val rating: Double,
  val description: String,
  val artwork: LocalArtworkSpec,
  val isWishlisted: Boolean,
)

data class CartItem(
  val product: Product,
  val quantity: Int,
) {
  val lineTotalCents: Long
    get() = product.priceCents * quantity.coerceAtLeast(0)
}

object CartCalculator {
  fun calculateSubtotalCents(items: List<CartItem>): Long =
    items.sumOf { it.lineTotalCents }

  fun calculateTotalQuantity(items: List<CartItem>): Int =
    items.sumOf { it.quantity.coerceAtLeast(0) }

  fun formatUsd(cents: Long): String {
    val safeCents = cents.coerceAtLeast(0)
    val dollars = safeCents / 100
    val remainder = safeCents % 100
    return String.format(Locale.US, "$%d.%02d", dollars, remainder)
  }
}

data class UserProfile(
  val displayName: String,
  val handle: String,
  val bio: String,
  val followersCount: Int,
  val followingCount: Int,
  val posts: List<ProfilePostTile>,
)

data class ProfilePostTile(
  val id: String,
  val title: String,
  val caption: String,
  val artwork: LocalArtworkSpec,
)

data class FaqItem(
  val id: String,
  val category: String,
  val question: String,
  val answer: String,
)
