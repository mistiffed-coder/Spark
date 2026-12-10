package app.sparksocial.android.core.data.repository

import app.sparksocial.android.core.data.model.ArtworkMotif
import app.sparksocial.android.core.data.model.CartItem
import app.sparksocial.android.core.data.model.ChatMessage
import app.sparksocial.android.core.data.model.Conversation
import app.sparksocial.android.core.data.model.FaqItem
import app.sparksocial.android.core.data.model.FeedPost
import app.sparksocial.android.core.data.model.GroupChannel
import app.sparksocial.android.core.data.model.LocalArtworkSpec
import app.sparksocial.android.core.data.model.PostComment
import app.sparksocial.android.core.data.model.PostType
import app.sparksocial.android.core.data.model.Product
import app.sparksocial.android.core.data.model.ProductCategory
import app.sparksocial.android.core.data.model.ProfilePostTile
import app.sparksocial.android.core.data.model.ReelItem
import app.sparksocial.android.core.data.model.SocialGroup
import app.sparksocial.android.core.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryFeedRepository : FeedRepository {
  private val _posts = MutableStateFlow(SampleData.initialPosts)
  override val posts: StateFlow<List<FeedPost>> = _posts.asStateFlow()

  private val _reels = MutableStateFlow(SampleData.initialReels)
  override val reels: StateFlow<List<ReelItem>> = _reels.asStateFlow()

  private var nextCommentNumber = 100

  override fun togglePostLike(postId: String) {
    _posts.update { current ->
      current.map { post ->
        if (post.id == postId) {
          val nextLiked = !post.isLiked
          post.copy(
            isLiked = nextLiked,
            likeCount = (post.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0),
          )
        } else {
          post
        }
      }
    }
  }

  override fun togglePostSave(postId: String) {
    _posts.update { current ->
      current.map { post ->
        if (post.id == postId) post.copy(isSaved = !post.isSaved) else post
      }
    }
  }

  override fun addPostComment(postId: String, commentText: String) {
    val trimmed = commentText.trim()
    if (trimmed.isEmpty()) return
    val newComment =
      PostComment(
        id = "c_local_${nextCommentNumber++}",
        authorName = "You",
        text = trimmed,
        timestampLabel = "Just now",
        isLocalPreview = true,
      )
    _posts.update { current ->
      current.map { post ->
        if (post.id == postId) post.copy(comments = post.comments + newComment) else post
      }
    }
  }

  override fun toggleReelLike(reelId: String) {
    _reels.update { current ->
      current.map { reel ->
        if (reel.id == reelId) {
          val nextLiked = !reel.isLiked
          reel.copy(
            isLiked = nextLiked,
            likeCount = (reel.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0),
          )
        } else {
          reel
        }
      }
    }
  }

  override fun toggleReelSave(reelId: String) {
    _reels.update { current ->
      current.map { reel ->
        if (reel.id == reelId) reel.copy(isSaved = !reel.isSaved) else reel
      }
    }
  }

  override fun addReelComment(reelId: String, commentText: String) {
    val trimmed = commentText.trim()
    if (trimmed.isEmpty()) return
    val newComment =
      PostComment(
        id = "rc_local_${nextCommentNumber++}",
        authorName = "You",
        text = trimmed,
        timestampLabel = "Just now",
        isLocalPreview = true,
      )
    _reels.update { current ->
      current.map { reel ->
        if (reel.id == reelId) reel.copy(comments = reel.comments + newComment) else reel
      }
    }
  }
}

class InMemoryGroupsRepository : GroupsRepository {
  private val _groups = MutableStateFlow(SampleData.initialGroups)
  override val groups: StateFlow<List<SocialGroup>> = _groups.asStateFlow()

  override fun toggleJoin(groupId: String) {
    _groups.update { current ->
      current.map { group ->
        if (group.id == groupId) {
          val nextJoined = !group.isJoined
          group.copy(
            isJoined = nextJoined,
            memberCount = (group.memberCount + if (nextJoined) 1 else -1).coerceAtLeast(0),
          )
        } else {
          group
        }
      }
    }
  }
}

class InMemoryMessagesRepository : MessagesRepository {
  private val _conversations = MutableStateFlow(SampleData.initialConversations)
  override val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

  private var nextMessageNumber = 100

  override fun sendLocalPreviewMessage(conversationId: String, messageText: String) {
    val trimmed = messageText.trim()
    if (trimmed.isEmpty()) return
    val newMsg =
      ChatMessage(
        id = "msg_local_${nextMessageNumber++}",
        senderName = "You",
        text = trimmed,
        timeLabel = "Now",
        isFromMe = true,
        isLocalPreviewOnly = true,
      )
    _conversations.update { current ->
      current.map { convo ->
        if (convo.id == conversationId) {
          convo.copy(
            lastMessagePreview = trimmed,
            lastTimeLabel = "Now",
            messages = convo.messages + newMsg,
          )
        } else {
          convo
        }
      }
    }
  }
}

class InMemoryShoppingRepository : ShoppingRepository {
  private val _products = MutableStateFlow(SampleData.initialProducts)
  override val products: StateFlow<List<Product>> = _products.asStateFlow()

  private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
  override val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

  override fun toggleWishlist(productId: String) {
    _products.update { current ->
      current.map { product ->
        if (product.id == productId) {
          val updated = product.copy(isWishlisted = !product.isWishlisted)
          _cartItems.update { cart ->
            cart.map { item ->
              if (item.product.id == productId) item.copy(product = updated) else item
            }
          }
          updated
        } else {
          product
        }
      }
    }
  }

  override fun addToCart(productId: String) {
    val product = _products.value.firstOrNull { it.id == productId } ?: return
    _cartItems.update { current ->
      val existing = current.firstOrNull { it.product.id == productId }
      if (existing != null) {
        current.map { item ->
          if (item.product.id == productId) item.copy(quantity = item.quantity + 1) else item
        }
      } else {
        current + CartItem(product = product, quantity = 1)
      }
    }
  }

  override fun updateCartQuantity(productId: String, delta: Int) {
    _cartItems.update { current ->
      current.mapNotNull { item ->
        if (item.product.id == productId) {
          val nextQty = item.quantity + delta
          if (nextQty <= 0) null else item.copy(quantity = nextQty)
        } else {
          item
        }
      }
    }
  }

  override fun removeFromCart(productId: String) {
    _cartItems.update { current ->
      current.filterNot { it.product.id == productId }
    }
  }
}

class InMemoryProfileRepository : ProfileRepository {
  private val _profile = MutableStateFlow(SampleData.initialProfile)
  override val profile: StateFlow<UserProfile> = _profile.asStateFlow()

  override fun updateProfile(displayName: String, bio: String) {
    val cleanName = displayName.trim()
    if (cleanName.isEmpty()) return
    val cleanBio = bio.trim()
    _profile.update { current ->
      current.copy(displayName = cleanName, bio = cleanBio)
    }
  }
}

class InMemoryHelpRepository : HelpRepository {
  private val _faqs = MutableStateFlow(SampleData.initialFaqs)
  override val faqs: StateFlow<List<FaqItem>> = _faqs.asStateFlow()
}

private object SampleData {
  val initialPosts =
    listOf(
      FeedPost(
        id = "post_1",
        authorName = "Maya Lin",
        authorHandle = "@mayalin",
        avatarSeed = 1,
        timestampLabel = "18m ago",
        type = PostType.PHOTO,
        bodyText =
          "Morning ridge walk before opening the studio. Testing warm amber highlights on our weekend photo journal.",
        mediaSlides =
          listOf(
            LocalArtworkSpec(
              motif = ArtworkMotif.SUNSET_HILLS,
              label = "Ridge Overlook",
              primaryHex = 0xFF4B3FD1,
              secondaryHex = 0xFFFFB020,
              accentHex = 0xFF8C7DFF,
            ),
          ),
        likeCount = 42,
        isLiked = false,
        isSaved = false,
        comments =
          listOf(
            PostComment(
              id = "c1",
              authorName = "Jordan",
              text = "Those indigo shadows with gold sky look crisp.",
              timestampLabel = "10m ago",
            ),
            PostComment(
              id = "c2",
              authorName = "Elena",
              text = "Saving this palette for our design group!",
              timestampLabel = "4m ago",
            ),
          ),
      ),
      FeedPost(
        id = "post_2",
        authorName = "Devon Park",
        authorHandle = "@devonp",
        avatarSeed = 2,
        timestampLabel = "1h ago",
        type = PostType.TEXT,
        bodyText =
          "Quick note for fellow independent makers: keep your first release focused on clarity, fast navigation, and zero clutter. Everything else can wait for feedback.",
        mediaSlides = emptyList(),
        likeCount = 29,
        isLiked = true,
        isSaved = false,
        comments =
          listOf(
            PostComment(
              id = "c3",
              authorName = "Samir",
              text = "100% agree—less noise makes every feature feel intentional.",
              timestampLabel = "41m ago",
            ),
          ),
      ),
      FeedPost(
        id = "post_3",
        authorName = "Sora Creative",
        authorHandle = "@soracreative",
        avatarSeed = 3,
        timestampLabel = "3h ago",
        type = PostType.CAROUSEL,
        bodyText =
          "Swipe through 3 studio moodboards from this week's Desk & Craft drop—each inspired by coastal mornings and warm workshop lighting.",
        mediaSlides =
          listOf(
            LocalArtworkSpec(
              motif = ArtworkMotif.STUDIO_DESK,
              label = "Desk Setup",
              primaryHex = 0xFF3E35A8,
              secondaryHex = 0xFFFFB020,
              accentHex = 0xFF72D6C9,
            ),
            LocalArtworkSpec(
              motif = ArtworkMotif.COASTAL_WAVES,
              label = "Coastal Study",
              primaryHex = 0xFF1F5D8C,
              secondaryHex = 0xFFFFC95C,
              accentHex = 0xFF7BE0E8,
            ),
            LocalArtworkSpec(
              motif = ArtworkMotif.NEON_CITY,
              label = "Evening Grid",
              primaryHex = 0xFF281E6E,
              secondaryHex = 0xFFFF9248,
              accentHex = 0xFF9C8CFF,
            ),
          ),
        likeCount = 87,
        isLiked = false,
        isSaved = true,
        comments =
          listOf(
            PostComment(
              id = "c4",
              authorName = "Noah",
              text = "Slide 2 colors are my favorite.",
              timestampLabel = "2h ago",
            ),
          ),
      ),
    )

  val initialReels =
    listOf(
      ReelItem(
        id = "reel_1",
        creatorName = "Toby Craft",
        creatorHandle = "@tobycraft",
        avatarSeed = 4,
        caption = "60-second desk lamp assembly & warm diffuser test.",
        audioLabel = "Original Audio • Workshop Lo-Fi",
        durationLabel = "0:42",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.DESK_LAMP,
            label = "Warm Lamp Test",
            primaryHex = 0xFF33299A,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFFFE09A,
          ),
        likeCount = 134,
        isLiked = false,
        isSaved = false,
        comments =
          listOf(
            PostComment(
              id = "rc1",
              authorName = "Kira",
              text = "The warm glow looks so calm.",
              timestampLabel = "25m ago",
            ),
          ),
      ),
      ReelItem(
        id = "reel_2",
        creatorName = "Nadia Trails",
        creatorHandle = "@nadiatrails",
        avatarSeed = 5,
        caption = "Golden hour trail loop above the pine ridge.",
        audioLabel = "Ambient • Ridge Wind",
        durationLabel = "0:28",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.MOUNTAIN_TRAIL,
            label = "Alpine Loop",
            primaryHex = 0xFF24497A,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFF7AD2B6,
          ),
        likeCount = 219,
        isLiked = true,
        isSaved = false,
        comments =
          listOf(
            PostComment(
              id = "rc2",
              authorName = "Liam",
              text = "Adding this trail to my weekend list!",
              timestampLabel = "1h ago",
            ),
          ),
      ),
      ReelItem(
        id = "reel_3",
        creatorName = "Kobe Acoustics",
        creatorHandle = "@kobeaudio",
        avatarSeed = 6,
        caption = "Unboxing wireless studio cans and checking earcup seal.",
        audioLabel = "Synth • Analog Pulse",
        durationLabel = "0:55",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.AUDIO_HEADPHONES,
            label = "Studio Sound Check",
            primaryHex = 0xFF4B3FD1,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFB8B2FF,
          ),
        likeCount = 95,
        isLiked = false,
        isSaved = true,
        comments = emptyList(),
      ),
    )

  val initialGroups =
    listOf(
      SocialGroup(
        id = "grp_design",
        name = "Mobile Craft & UI",
        category = "Design",
        memberCount = 1480,
        summary = "Weekly UI critiques, Material 3 patterns, and accessibility tips for builders.",
        isJoined = true,
        accentSeed = 1,
        channels =
          listOf(
            GroupChannel(
              id = "ch_general",
              name = "general",
              description = "Introductions and daily design questions",
              recentTopic = "Contrast ratios for amber accents on dark cards",
              unreadCount = 3,
            ),
            GroupChannel(
              id = "ch_critique",
              name = "screen-critiques",
              description = "Share work-in-progress layouts for feedback",
              recentTopic = "Bottom sheet spacing for mobile comments",
              unreadCount = 1,
            ),
            GroupChannel(
              id = "ch_resources",
              name = "typography-notes",
              description = "Font pairing and large-text scaling checklists",
              recentTopic = "Testing 200% font scale without clipped labels",
              unreadCount = 0,
            ),
          ),
      ),
      SocialGroup(
        id = "grp_audio",
        name = "Minimalist Desk & Audio",
        category = "Gear",
        memberCount = 924,
        summary = "Headphones, lighting, and compact workspace setups shared by members.",
        isJoined = false,
        accentSeed = 2,
        channels =
          listOf(
            GroupChannel(
              id = "ch_setups",
              name = "desk-showcase",
              description = "Clean cable-free desk builds",
              recentTopic = "Warm task lighting vs bias strips",
              unreadCount = 2,
            ),
            GroupChannel(
              id = "ch_deals",
              name = "verified-finds",
              description = "Member-tested gear notes",
              recentTopic = "Compact USB-C DAC comparisons",
              unreadCount = 0,
            ),
          ),
      ),
      SocialGroup(
        id = "grp_trail",
        name = "Weekend Trail Photographers",
        category = "Outdoors",
        memberCount = 2110,
        summary = "Sunrise hikes, lightweight camera packs, and trail conditions.",
        isJoined = false,
        accentSeed = 3,
        channels =
          listOf(
            GroupChannel(
              id = "ch_routes",
              name = "trail-reports",
              description = "Conditions and elevation notes",
              recentTopic = "Clear sky forecast along West Ridge",
              unreadCount = 4,
            ),
            GroupChannel(
              id = "ch_packs",
              name = "pack-lists",
              description = "Daypack essentials under 4 kg",
              recentTopic = "Waterproof pouches for mirrorless bodies",
              unreadCount = 0,
            ),
          ),
      ),
      SocialGroup(
        id = "grp_makers",
        name = "Indie Makers Market",
        category = "Shopping",
        memberCount = 765,
        summary = "Small-batch ceramics, canvas goods, and studio drops.",
        isJoined = true,
        accentSeed = 4,
        channels =
          listOf(
            GroupChannel(
              id = "ch_drops",
              name = "weekend-drops",
              description = "Upcoming small-batch releases",
              recentTopic = "Stoneware mug kiln opening Saturday",
              unreadCount = 2,
            ),
            GroupChannel(
              id = "ch_packaging",
              name = "eco-shipping",
              description = "Plastic-free mailer recommendations",
              recentTopic = "Molded pulp inserts for glassware",
              unreadCount = 0,
            ),
          ),
      ),
    )

  val initialConversations =
    listOf(
      Conversation(
        id = "conv_maya",
        participantName = "Maya Lin",
        participantHandle = "@mayalin",
        avatarSeed = 1,
        lastMessagePreview = "Let me know if you want the full ridge palette.",
        lastTimeLabel = "12m",
        messages =
          listOf(
            ChatMessage(
              id = "m1",
              senderName = "Maya Lin",
              text = "Hey! Loved your notes on the weekend journal layout.",
              timeLabel = "10:14 AM",
              isFromMe = false,
            ),
            ChatMessage(
              id = "m2",
              senderName = "You",
              text = "Thanks! The indigo and amber contrast feels super clear.",
              timeLabel = "10:16 AM",
              isFromMe = true,
            ),
            ChatMessage(
              id = "m3",
              senderName = "Maya Lin",
              text = "Let me know if you want the full ridge palette.",
              timeLabel = "10:18 AM",
              isFromMe = false,
            ),
          ),
      ),
      Conversation(
        id = "conv_sora",
        participantName = "Sora Creative",
        participantHandle = "@soracreative",
        avatarSeed = 3,
        lastMessagePreview = "The ceramic batch ships next month.",
        lastTimeLabel = "2h",
        messages =
          listOf(
            ChatMessage(
              id = "m4",
              senderName = "Sora Creative",
              text = "Thanks for checking out our Desk & Craft drop!",
              timeLabel = "8:40 AM",
              isFromMe = false,
            ),
            ChatMessage(
              id = "m5",
              senderName = "Sora Creative",
              text = "The ceramic batch ships next month.",
              timeLabel = "8:41 AM",
              isFromMe = false,
            ),
          ),
      ),
      Conversation(
        id = "conv_devon",
        participantName = "Devon Park",
        participantHandle = "@devonp",
        avatarSeed = 2,
        lastMessagePreview = "Catching up on the Mobile Craft channel tonight.",
        lastTimeLabel = "1d",
        messages =
          listOf(
            ChatMessage(
              id = "m6",
              senderName = "Devon Park",
              text = "Catching up on the Mobile Craft channel tonight.",
              timeLabel = "Yesterday",
              isFromMe = false,
            ),
          ),
      ),
    )

  val initialProducts =
    listOf(
      Product(
        id = "prod_1",
        title = "Studio ANC Headphones",
        seller = "Kobe Acoustics",
        category = ProductCategory.AUDIO,
        priceCents = 14900,
        rating = 4.8,
        description =
          "Lightweight over-ear wireless headphones tuned for balanced studio playback and all-day desk comfort.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.AUDIO_HEADPHONES,
            label = "Headphones",
            primaryHex = 0xFF4B3FD1,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFB5B0FF,
          ),
        isWishlisted = true,
      ),
      Product(
        id = "prod_2",
        title = "Halo Warm Desk Lamp",
        seller = "Lumen Craft",
        category = ProductCategory.HOME,
        priceCents = 6850,
        rating = 4.7,
        description =
          "Anodized aluminum task lamp with a glare-free amber diffuser and weighted solid base.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.DESK_LAMP,
            label = "Desk Lamp",
            primaryHex = 0xFF3A2FA8,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFFFE29E,
          ),
        isWishlisted = false,
      ),
      Product(
        id = "prod_3",
        title = "Ridge Runner Sneakers",
        seller = "Northward Co.",
        category = ProductCategory.APPAREL,
        priceCents = 11800,
        rating = 4.6,
        description =
          "Breathable knit uppers paired with responsive trail-ready cushioning for daily commutes.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.SNEAKER_DROP,
            label = "Sneakers",
            primaryHex = 0xFF2B4C7E,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFF7BE0E8,
          ),
        isWishlisted = false,
      ),
      Product(
        id = "prod_4",
        title = "Stoneware Pour-Over Mug",
        seller = "Sora Creative",
        category = ProductCategory.HOME,
        priceCents = 3200,
        rating = 4.9,
        description =
          "Wheel-thrown matte ceramic mug with thick heat-retaining walls and satin interior glaze.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.CERAMIC_BREW,
            label = "Ceramic Mug",
            primaryHex = 0xFF5A4BA8,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFF3D8B6,
          ),
        isWishlisted = true,
      ),
      Product(
        id = "prod_5",
        title = "Heavyweight Canvas Tote",
        seller = "Atelier North",
        category = ProductCategory.ACCESSORIES,
        priceCents = 4400,
        rating = 4.5,
        description =
          "18oz organic cotton tote with padded 14-inch laptop sleeve and reinforced stitched handles.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.CANVAS_TOTE,
            label = "Canvas Tote",
            primaryHex = 0xFF4240C8,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFFDAD7FF,
          ),
        isWishlisted = false,
      ),
      Product(
        id = "prod_6",
        title = "Chrono Minimal Watch",
        seller = "Pulse Studio",
        category = ProductCategory.TECH,
        priceCents = 18900,
        rating = 4.7,
        description =
          "Brushed steel fitness & notification watch with high-contrast always-on dial.",
        artwork =
          LocalArtworkSpec(
            motif = ArtworkMotif.SMART_WATCH,
            label = "Minimal Watch",
            primaryHex = 0xFF28207A,
            secondaryHex = 0xFFFFB020,
            accentHex = 0xFF8DE4CC,
          ),
        isWishlisted = false,
      ),
    )

  val initialProfile =
    UserProfile(
      displayName = "Alex Rivera",
      handle = "@alexrivera",
      bio = "Product designer & weekend trail photographer exploring small-batch makers.",
      followersCount = 642,
      followingCount = 184,
      posts =
        listOf(
          ProfilePostTile(
            id = "pp1",
            title = "Sunrise Overlook",
            caption = "First light along the ridge trail.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.SUNSET_HILLS,
                label = "Sunrise Overlook",
                primaryHex = 0xFF4B3FD1,
                secondaryHex = 0xFFFFB020,
                accentHex = 0xFF9E96FF,
              ),
          ),
          ProfilePostTile(
            id = "pp2",
            title = "Workspace Corner",
            caption = "Morning coffee and sketchpad.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.STUDIO_DESK,
                label = "Workspace Corner",
                primaryHex = 0xFF3E35A8,
                secondaryHex = 0xFFFFB020,
                accentHex = 0xFF72D6C9,
              ),
          ),
          ProfilePostTile(
            id = "pp3",
            title = "Coastal Walk",
            caption = "Tide pools after the rain.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.COASTAL_WAVES,
                label = "Coastal Walk",
                primaryHex = 0xFF1F5D8C,
                secondaryHex = 0xFFFFC95C,
                accentHex = 0xFF7BE0E8,
              ),
          ),
          ProfilePostTile(
            id = "pp4",
            title = "Evening City",
            caption = "Walking back past neon storefronts.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.NEON_CITY,
                label = "Evening City",
                primaryHex = 0xFF281E6E,
                secondaryHex = 0xFFFF9248,
                accentHex = 0xFF9C8CFF,
              ),
          ),
          ProfilePostTile(
            id = "pp5",
            title = "Pour-Over Ritual",
            caption = "Testing a new stoneware mug.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.CERAMIC_BREW,
                label = "Pour-Over Ritual",
                primaryHex = 0xFF5A4BA8,
                secondaryHex = 0xFFFFB020,
                accentHex = 0xFFF3D8B6,
              ),
          ),
          ProfilePostTile(
            id = "pp6",
            title = "Alpine Loop",
            caption = "High ridge views before dusk.",
            artwork =
              LocalArtworkSpec(
                motif = ArtworkMotif.MOUNTAIN_TRAIL,
                label = "Alpine Loop",
                primaryHex = 0xFF24497A,
                secondaryHex = 0xFFFFB020,
                accentHex = 0xFF7AD2B6,
              ),
          ),
        ),
    )

  val initialFaqs =
    listOf(
      FaqItem(
        id = "faq_1",
        category = "Preview",
        question = "Why do I see a Sample data label across screens?",
        answer =
          "This prototype uses local in-memory sample posts, groups, products, and messages so you can explore the full Spark interface offline before backend services are connected.",
      ),
      FaqItem(
        id = "faq_2",
        category = "Account",
        question = "Does Sign in or Sign up create a real account?",
        answer =
          "No. Form validation runs locally on your device, and submitting tells you clearly that authentication is not connected yet. Use Preview app on the sign-in screen to explore the app.",
      ),
      FaqItem(
        id = "faq_3",
        category = "Messages",
        question = "Are messages I type actually sent to other people?",
        answer =
          "No. Messages added in chat are stored only in local preview memory and are labeled \"Local preview, not sent\".",
      ),
      FaqItem(
        id = "faq_4",
        category = "Shopping",
        question = "Why is Checkout disabled in the Cart?",
        answer =
          "You can browse categories, search, manage your wishlist, and adjust cart quantities with live totals, while checkout remains disabled until payment processing is connected.",
      ),
      FaqItem(
        id = "faq_5",
        category = "Appearance",
        question = "How do I change between System, Light, and Dark themes?",
        answer =
          "Open the navigation menu from the top bar, choose Settings, and select System, Light, or Dark. Your choice is saved locally on your device and applied immediately.",
      ),
      FaqItem(
        id = "faq_6",
        category = "Reels",
        question = "Why don't Reels play video yet?",
        answer =
          "Reels currently demonstrate vertical swiping, drawn preview scenes, likes, saves, and comments. Video playback will be added in a later batch.",
      ),
    )
}
