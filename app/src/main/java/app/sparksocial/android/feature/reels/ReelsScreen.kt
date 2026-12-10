package app.sparksocial.android.feature.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SmartDisplay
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.ReelItem
import app.sparksocial.android.core.designsystem.SampleDataBadge
import app.sparksocial.android.core.designsystem.SparkAmber
import app.sparksocial.android.core.designsystem.SparkAvatar
import app.sparksocial.android.core.designsystem.SparkCommentsSheet
import app.sparksocial.android.core.designsystem.SparkLocalIllustration
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun ReelsScreen(
  viewModel: ReelsViewModel,
  modifier: Modifier = Modifier,
) {
  val reels by viewModel.reels.collectAsStateWithLifecycle()
  var activeCommentReelId by rememberSaveable { mutableStateOf<String?>(null) }

  if (reels.isEmpty()) return

  val pagerState = rememberPagerState(pageCount = { reels.size })

  VerticalPager(
    state = pagerState,
    modifier = modifier.fillMaxSize().testTag("reels_vertical_pager"),
  ) { page ->
    val reel = reels[page]
    ReelPage(
      reel = reel,
      onToggleLike = { viewModel.toggleLike(reel.id) },
      onToggleSave = { viewModel.toggleSave(reel.id) },
      onOpenComments = { activeCommentReelId = reel.id },
    )
  }

  val commentReel = reels.firstOrNull { it.id == activeCommentReelId }
  if (commentReel != null) {
    SparkCommentsSheet(
      comments = commentReel.comments,
      onDismiss = { activeCommentReelId = null },
      onAddComment = { text -> viewModel.addComment(commentReel.id, text) },
    )
  }
}

@Composable
private fun ReelPage(
  reel: ReelItem,
  onToggleLike: () -> Unit,
  onToggleSave: () -> Unit,
  onOpenComments: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    SparkLocalIllustration(
      spec = reel.artwork,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Black.copy(alpha = 0.45f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.72f),
                ),
            ),
          ),
    )

    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .align(Alignment.TopStart)
          .padding(SparkSpacing.md),
      horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xs),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SampleDataBadge()
      Surface(
        shape = MaterialTheme.shapes.small,
        color = Color.Black.copy(alpha = 0.65f),
        contentColor = Color.White,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = SparkSpacing.sm, vertical = SparkSpacing.xxs),
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xxs),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.SmartDisplay,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.reels_video_later),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }

    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .align(Alignment.BottomStart)
          .padding(SparkSpacing.md),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(SparkSpacing.md),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SparkAvatar(name = reel.creatorName, seed = reel.avatarSeed, size = 36.dp)
          Column {
            Text(
              text = reel.creatorName,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
            Text(
              text = "${reel.creatorHandle} · ${reel.durationLabel}",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.85f),
            )
          }
        }

        Spacer(modifier = Modifier.height(SparkSpacing.sm))

        Text(
          text = reel.caption,
          style = MaterialTheme.typography.bodyLarge,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(SparkSpacing.xs))

        Row(
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.xxs),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.MusicNote,
            contentDescription = null,
            tint = SparkAmber,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = reel.audioLabel,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(
            onClick = onToggleLike,
            modifier = Modifier.testTag("reel_like_${reel.id}"),
          ) {
            Icon(
              imageVector =
                if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                stringResource(
                  if (reel.isLiked) R.string.cd_unlike_post else R.string.cd_like_post,
                ),
              tint = if (reel.isLiked) SparkAmber else Color.White,
            )
          }
          Text(
            text = reel.likeCount.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(
            onClick = onOpenComments,
            modifier = Modifier.testTag("reel_comment_${reel.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ChatBubbleOutline,
              contentDescription = stringResource(R.string.cd_open_comments),
              tint = Color.White,
            )
          }
          Text(
            text = reel.comments.size.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
          )
        }

        IconButton(
          onClick = onToggleSave,
          modifier = Modifier.testTag("reel_save_${reel.id}"),
        ) {
          Icon(
            imageVector =
              if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription =
              stringResource(
                if (reel.isSaved) R.string.cd_unsave_post else R.string.cd_save_post,
              ),
            tint = if (reel.isSaved) SparkAmber else Color.White,
          )
        }
      }
    }
  }
}
