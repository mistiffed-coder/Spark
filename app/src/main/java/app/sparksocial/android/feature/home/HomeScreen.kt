package app.sparksocial.android.feature.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.FeedPost
import app.sparksocial.android.core.data.model.PostType
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkCommentsSheet
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  modifier: Modifier = Modifier,
) {
  val posts by viewModel.posts.collectAsStateWithLifecycle()
  var activeCommentPostId by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = SparkSpacing.md, vertical = SparkSpacing.md),
      verticalArrangement = Arrangement.spacedBy(SparkSpacing.md),
    ) {
      item(key = "sample_badge") {
        SampleDataBadge()
      }

      items(posts, key = { it.id }) { post ->
        FeedPostCard(
          post = post,
          onToggleLike = { viewModel.toggleLike(post.id) },
          onToggleSave = { viewModel.toggleSave(post.id) },
          onOpenComments = { activeCommentPostId = post.id },
        )
      }
    }
  }

  val commentPost = posts.firstOrNull { it.id == activeCommentPostId }
  if (commentPost != null) {
    SparkCommentsSheet(
      comments = commentPost.comments,
      onDismiss = { activeCommentPostId = null },
      onAddComment = { text -> viewModel.addComment(commentPost.id, text) },
    )
  }
}

@Composable
private fun FeedPostCard(
  post: FeedPost,
  onToggleLike: () -> Unit,
  onToggleSave: () -> Unit,
  onOpenComments: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("post_card_${post.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(SparkSpacing.md)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SparkAvatar(name = post.authorName, seed = post.avatarSeed)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${post.authorHandle} · ${post.timestampLabel}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      Text(
        text = post.bodyText,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (post.type == PostType.PHOTO && post.mediaSlides.isNotEmpty()) {
        Spacer(modifier = Modifier.height(SparkSpacing.sm))
        SparkLocalIllustration(
          spec = post.mediaSlides.first(),
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 10f)
              .clip(MaterialTheme.shapes.small),
        )
      } else if (post.type == PostType.CAROUSEL && post.mediaSlides.isNotEmpty()) {
        Spacer(modifier = Modifier.height(SparkSpacing.sm))
        val pagerState = rememberPagerState(pageCount = { post.mediaSlides.size })
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 10f)
              .clip(MaterialTheme.shapes.small),
        ) {
          HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
          ) { page ->
            SparkLocalIllustration(
              spec = post.mediaSlides[page],
              modifier = Modifier.fillMaxSize(),
            )
          }
          Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(SparkSpacing.xs),
            shape = MaterialTheme.shapes.extraSmall,
            color = Color.Black.copy(alpha = 0.6f),
            contentColor = Color.White,
          ) {
            Text(
              text =
                stringResource(
                  R.string.carousel_page_indicator,
                  pagerState.currentPage + 1,
                  post.mediaSlides.size,
                ),
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = SparkSpacing.xs, vertical = SparkSpacing.xxs),
            )
          }
        }
        Spacer(modifier = Modifier.height(SparkSpacing.xs))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(post.mediaSlides.size) { idx ->
            val selected = idx == pagerState.currentPage
            Box(
              modifier =
                Modifier
                  .padding(horizontal = 3.dp)
                  .size(if (selected) 8.dp else 6.dp)
                  .clip(CircleShape)
                  .background(
                    if (selected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.outlineVariant
                    },
                  ),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.xs))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleLike,
            modifier = Modifier.testTag("like_button_${post.id}"),
          ) {
            Icon(
              imageVector =
                if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                stringResource(
                  if (post.isLiked) R.string.cd_unlike_post else R.string.cd_like_post,
                ),
              tint =
                if (post.isLiked) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
          }
          Text(
            text = post.likeCount.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.size(SparkSpacing.sm))

          IconButton(
            onClick = onOpenComments,
            modifier = Modifier.testTag("comment_button_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ChatBubbleOutline,
              contentDescription = stringResource(R.string.cd_open_comments),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = post.comments.size.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = onToggleSave,
          modifier = Modifier.testTag("save_button_${post.id}"),
        ) {
          Icon(
            imageVector =
              if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription =
              stringResource(
                if (post.isSaved) R.string.cd_unsave_post else R.string.cd_save_post,
              ),
            tint =
              if (post.isSaved) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
          )
        }
      }
    }
  }
}
