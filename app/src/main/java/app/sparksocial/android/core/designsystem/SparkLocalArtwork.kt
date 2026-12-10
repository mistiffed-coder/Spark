package app.sparksocial.android.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.sparksocial.android.R
import app.sparksocial.android.core.data.model.ArtworkMotif
import app.sparksocial.android.core.data.model.LocalArtworkSpec
import kotlin.math.abs

private val AvatarPalette =
  listOf(
    Color(0xFF4B3FD1) to Color(0xFFFFFFFF),
    Color(0xFFD97706) to Color(0xFFFFFFFF),
    Color(0xFF1F6E8C) to Color(0xFFFFFFFF),
    Color(0xFF6B538C) to Color(0xFFFFFFFF),
    Color(0xFF2B6E4F) to Color(0xFFFFFFFF),
    Color(0xFF8C3B5E) to Color(0xFFFFFFFF),
  )

@Composable
fun SparkAvatar(
  name: String,
  seed: Int,
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  val palette = AvatarPalette[abs(seed) % AvatarPalette.size]
  val initials =
    name
      .trim()
      .split(" ")
      .filter { it.isNotEmpty() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifEmpty { "S" }
  val cd = stringResource(R.string.cd_user_avatar, name)

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(palette.first)
        .semantics { contentDescription = cd },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style =
        if (size >= 64.dp) {
          MaterialTheme.typography.titleLarge
        } else {
          MaterialTheme.typography.labelLarge
        },
      fontWeight = FontWeight.SemiBold,
      color = palette.second,
    )
  }
}

@Composable
fun SparkLocalIllustration(
  spec: LocalArtworkSpec,
  modifier: Modifier = Modifier,
) {
  val cd = stringResource(R.string.cd_artwork_preview, spec.label)
  val primary = Color(spec.primaryHex)
  val secondary = Color(spec.secondaryHex)
  val accent = Color(spec.accentHex)

  Box(modifier = modifier.semantics { contentDescription = cd }) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush =
          Brush.linearGradient(
            colors = listOf(primary, primary.copy(alpha = 0.82f), accent.copy(alpha = 0.45f)),
            start = Offset.Zero,
            end = Offset(w, h),
          ),
      )

      when (spec.motif) {
        ArtworkMotif.SUNSET_HILLS -> {
          drawCircle(
            color = secondary,
            radius = w.coerceAtMost(h) * 0.17f,
            center = Offset(w * 0.74f, h * 0.28f),
          )
          val backHill =
            Path().apply {
              moveTo(0f, h * 0.72f)
              quadraticTo(w * 0.35f, h * 0.46f, w * 0.72f, h * 0.68f)
              lineTo(w, h * 0.56f)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }
          drawPath(backHill, color = accent.copy(alpha = 0.65f))
          val frontHill =
            Path().apply {
              moveTo(0f, h * 0.82f)
              quadraticTo(w * 0.5f, h * 0.58f, w, h * 0.78f)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }
          drawPath(frontHill, color = Color(0xFF1D185E).copy(alpha = 0.85f))
        }
        ArtworkMotif.NEON_CITY -> {
          drawCircle(
            color = secondary.copy(alpha = 0.85f),
            radius = w * 0.14f,
            center = Offset(w * 0.22f, h * 0.26f),
          )
          val widths = listOf(0.16f, 0.2f, 0.15f, 0.22f, 0.17f)
          val heights = listOf(0.45f, 0.68f, 0.52f, 0.76f, 0.40f)
          var x = w * 0.05f
          widths.forEachIndexed { i, wf ->
            val bw = w * wf
            val bh = h * heights[i]
            drawRoundRect(
              color = if (i % 2 == 0) Color(0xFF161144) else Color(0xFF231C68),
              topLeft = Offset(x, h - bh),
              size = Size(bw * 0.9f, bh),
              cornerRadius = CornerRadius(6f, 6f),
            )
            drawRect(
              color = if (i % 2 == 0) secondary else accent,
              topLeft = Offset(x + bw * 0.2f, h - bh + 20f),
              size = Size(bw * 0.5f, 8f),
            )
            x += bw
          }
        }
        ArtworkMotif.COASTAL_WAVES -> {
          drawCircle(
            color = secondary,
            radius = w * 0.12f,
            center = Offset(w * 0.26f, h * 0.26f),
          )
          listOf(0.55f, 0.68f, 0.81f).forEachIndexed { idx, yf ->
            val wave =
              Path().apply {
                moveTo(0f, h * yf)
                cubicTo(w * 0.25f, h * (yf - 0.08f), w * 0.55f, h * (yf + 0.08f), w, h * (yf - 0.03f))
                lineTo(w, h)
                lineTo(0f, h)
                close()
              }
            drawPath(
              wave,
              color = if (idx == 1) accent.copy(alpha = 0.6f) else Color(0xFF0E3454).copy(alpha = 0.5f + idx * 0.15f),
            )
          }
        }
        ArtworkMotif.STUDIO_DESK -> {
          drawRoundRect(
            color = Color(0xFF1C174E),
            topLeft = Offset(w * 0.22f, h * 0.22f),
            size = Size(w * 0.56f, h * 0.42f),
            cornerRadius = CornerRadius(18f, 18f),
          )
          drawRoundRect(
            color = secondary.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.26f, h * 0.27f),
            size = Size(w * 0.28f, h * 0.28f),
            cornerRadius = CornerRadius(10f, 10f),
          )
          drawRoundRect(
            color = accent,
            topLeft = Offset(w * 0.57f, h * 0.27f),
            size = Size(w * 0.17f, h * 0.12f),
            cornerRadius = CornerRadius(8f, 8f),
          )
          drawRect(
            color = Color(0xFF14103B),
            topLeft = Offset(w * 0.08f, h * 0.72f),
            size = Size(w * 0.84f, h * 0.1f),
          )
        }
        ArtworkMotif.MOUNTAIN_TRAIL -> {
          drawCircle(
            color = secondary,
            radius = w * 0.11f,
            center = Offset(w * 0.8f, h * 0.22f),
          )
          val peak1 =
            Path().apply {
              moveTo(0f, h * 0.82f)
              lineTo(w * 0.34f, h * 0.3f)
              lineTo(w * 0.7f, h * 0.82f)
              close()
            }
          val peak2 =
            Path().apply {
              moveTo(w * 0.38f, h * 0.86f)
              lineTo(w * 0.74f, h * 0.38f)
              lineTo(w, h * 0.86f)
              close()
            }
          drawPath(peak1, color = Color(0xFF173157))
          drawPath(peak2, color = accent.copy(alpha = 0.7f))
          drawRect(color = Color(0xFF122742), topLeft = Offset(0f, h * 0.78f), size = Size(w, h * 0.22f))
        }
        ArtworkMotif.SNEAKER_DROP -> {
          drawCircle(
            color = secondary.copy(alpha = 0.25f),
            radius = w.coerceAtMost(h) * 0.34f,
            center = Offset(w * 0.5f, h * 0.5f),
          )
          val shoe =
            Path().apply {
              moveTo(w * 0.2f, h * 0.64f)
              lineTo(w * 0.32f, h * 0.38f)
              lineTo(w * 0.54f, h * 0.44f)
              quadraticTo(w * 0.72f, h * 0.54f, w * 0.82f, h * 0.62f)
              lineTo(w * 0.82f, h * 0.72f)
              lineTo(w * 0.2f, h * 0.72f)
              close()
            }
          drawPath(shoe, color = Color.White.copy(alpha = 0.92f))
          drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.2f, h * 0.68f),
            size = Size(w * 0.62f, h * 0.07f),
            cornerRadius = CornerRadius(12f, 12f),
          )
        }
        ArtworkMotif.AUDIO_HEADPHONES -> {
          val radius = w.coerceAtMost(h) * 0.26f
          drawArc(
            color = Color.White.copy(alpha = 0.92f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.5f - radius, h * 0.24f),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round),
          )
          drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.5f - radius - w * 0.05f, h * 0.48f),
            size = Size(w * 0.12f, h * 0.24f),
            cornerRadius = CornerRadius(18f, 18f),
          )
          drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.5f + radius - w * 0.07f, h * 0.48f),
            size = Size(w * 0.12f, h * 0.24f),
            cornerRadius = CornerRadius(18f, 18f),
          )
        }
        ArtworkMotif.CERAMIC_BREW -> {
          drawCircle(
            color = secondary.copy(alpha = 0.28f),
            radius = w.coerceAtMost(h) * 0.34f,
            center = Offset(w * 0.5f, h * 0.5f),
          )
          drawRoundRect(
            color = Color(0xFFFFF4E6),
            topLeft = Offset(w * 0.32f, h * 0.35f),
            size = Size(w * 0.32f, h * 0.36f),
            cornerRadius = CornerRadius(24f, 24f),
          )
          drawArc(
            color = Color(0xFFFFF4E6),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.58f, h * 0.42f),
            size = Size(w * 0.14f, h * 0.2f),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
          )
          drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.26f, h * 0.72f),
            size = Size(w * 0.46f, h * 0.05f),
            cornerRadius = CornerRadius(10f, 10f),
          )
        }
        ArtworkMotif.CANVAS_TOTE -> {
          drawArc(
            color = secondary,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.36f, h * 0.2f),
            size = Size(w * 0.28f, h * 0.22f),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
          )
          drawRoundRect(
            color = Color(0xFFF6F4FF),
            topLeft = Offset(w * 0.28f, h * 0.34f),
            size = Size(w * 0.44f, h * 0.44f),
            cornerRadius = CornerRadius(14f, 14f),
          )
          drawCircle(
            color = primary,
            radius = w * 0.07f,
            center = Offset(w * 0.5f, h * 0.55f),
          )
        }
        ArtworkMotif.DESK_LAMP -> {
          drawCircle(
            color = secondary.copy(alpha = 0.35f),
            radius = w.coerceAtMost(h) * 0.3f,
            center = Offset(w * 0.52f, h * 0.42f),
          )
          val shade =
            Path().apply {
              moveTo(w * 0.36f, h * 0.42f)
              lineTo(w * 0.44f, h * 0.24f)
              lineTo(w * 0.62f, h * 0.24f)
              lineTo(w * 0.70f, h * 0.42f)
              close()
            }
          drawPath(shade, color = secondary)
          drawLine(
            color = Color.White,
            start = Offset(w * 0.53f, h * 0.42f),
            end = Offset(w * 0.53f, h * 0.74f),
            strokeWidth = w * 0.035f,
            cap = StrokeCap.Round,
          )
          drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.38f, h * 0.72f),
            size = Size(w * 0.3f, h * 0.06f),
            cornerRadius = CornerRadius(12f, 12f),
          )
        }
        ArtworkMotif.SMART_WATCH -> {
          drawRoundRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.41f, h * 0.18f),
            size = Size(w * 0.18f, h * 0.64f),
            cornerRadius = CornerRadius(14f, 14f),
          )
          drawCircle(
            color = Color(0xFF151238),
            radius = w.coerceAtMost(h) * 0.2f,
            center = Offset(w * 0.5f, h * 0.5f),
          )
          drawCircle(
            color = secondary,
            radius = w.coerceAtMost(h) * 0.16f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.025f),
          )
          drawLine(
            color = Color.White,
            start = Offset(w * 0.5f, h * 0.5f),
            end = Offset(w * 0.5f, h * 0.39f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = secondary,
            start = Offset(w * 0.5f, h * 0.5f),
            end = Offset(w * 0.59f, h * 0.53f),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }
}
