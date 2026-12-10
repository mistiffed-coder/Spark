package app.sparksocial.android.core.data.repository

import app.sparksocial.android.core.data.model.CartItem
import app.sparksocial.android.core.data.model.Conversation
import app.sparksocial.android.core.data.model.FaqItem
import app.sparksocial.android.core.data.model.FeedPost
import app.sparksocial.android.core.data.model.Product
import app.sparksocial.android.core.data.model.ReelItem
import app.sparksocial.android.core.data.model.SocialGroup
import app.sparksocial.android.core.data.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface FeedRepository {
  val posts: StateFlow<List<FeedPost>>
  val reels: StateFlow<List<ReelItem>>

  fun togglePostLike(postId: String)
  fun togglePostSave(postId: String)
  fun addPostComment(postId: String, commentText: String)

  fun toggleReelLike(reelId: String)
  fun toggleReelSave(reelId: String)
  fun addReelComment(reelId: String, commentText: String)
}

interface GroupsRepository {
  val groups: StateFlow<List<SocialGroup>>

  fun toggleJoin(groupId: String)
}

interface MessagesRepository {
  val conversations: StateFlow<List<Conversation>>

  fun sendLocalPreviewMessage(conversationId: String, messageText: String)
}

interface ShoppingRepository {
  val products: StateFlow<List<Product>>
  val cartItems: StateFlow<List<CartItem>>

  fun toggleWishlist(productId: String)
  fun addToCart(productId: String)
  fun updateCartQuantity(productId: String, delta: Int)
  fun removeFromCart(productId: String)
}

interface ProfileRepository {
  val profile: StateFlow<UserProfile>

  fun updateProfile(displayName: String, bio: String)
}

interface HelpRepository {
  val faqs: StateFlow<List<FaqItem>>
}
