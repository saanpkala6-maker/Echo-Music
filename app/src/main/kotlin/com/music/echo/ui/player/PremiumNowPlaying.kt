package echo.music.iad1tya.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import echo.music.iad1tya.R

private fun premiumTime(ms: Long): String {
  val total = (ms.coerceAtLeast(0L) / 1000L).toInt()
  val h = total / 3600
  val m = (total % 3600) / 60
  val s = total % 60
  return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/**
 * SHOR MUSIC premium Now Playing layout, styled after the reference screenshot. Stateless: all
 * state and actions come in as parameters. Big rounded artwork, left-aligned title and artist with
 * star and more buttons, thin seek bar with times, large rewind / play / forward, and a small
 * bottom row (lyrics, shuffle and repeat pill, queue). No volume slider.
 */
@Composable
fun PremiumNowPlaying(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  positionMs: Long,
  durationMs: Long,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  canSkipPrevious: Boolean,
  canSkipNext: Boolean,
  sleepTimerActive: Boolean,
  sleepTimerLabel: String,
  liked: Boolean,
  textColor: Color,
  accentColor: Color,
  onAccentColor: Color,
  onSeek: (Long) -> Unit,
  onSeekFinished: () -> Unit,
  onPlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onShuffle: () -> Unit,
  onRepeat: () -> Unit,
  onSleepTimer: () -> Unit,
  onLyrics: () -> Unit,
  onToggleLike: () -> Unit,
  onShare: () -> Unit,
  modifier: Modifier = Modifier,
  onMore: () -> Unit = {},
  onQueue: () -> Unit = {},
  artworkContent: (@Composable () -> Unit)? = null,
) {
  val dim = textColor.copy(alpha = 0.6f)
  val safeDuration = if (durationMs > 0L) durationMs else 0L
  val chipBg = textColor.copy(alpha = 0.16f)
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.statusBarsPadding().fillMaxWidth().padding(horizontal = 24.dp),
  ) {
    Spacer(Modifier.height(20.dp))

    Box(
      modifier =
        Modifier.weight(1f, fill = false)
          .fillMaxWidth()
          .aspectRatio(1f)
          .clip(RoundedCornerShape(14.dp))
          .background(textColor.copy(alpha = 0.08f)),
    ) {
      if (artworkContent != null) {
        artworkContent()
      } else {
        AsyncImage(
          model = thumbnailUrl,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    Spacer(Modifier.height(26.dp))

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = textColor,
          fontSize = 21.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = artist,
          color = dim,
          fontSize = 20.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(12.dp))
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(34.dp).clip(CircleShape).background(chipBg).clickable(onClick = onToggleLike),
      ) {
        Icon(
          painter = painterResource(R.drawable.star),
          contentDescription = null,
          tint = if (liked) accentColor else textColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(34.dp).clip(CircleShape).background(chipBg).clickable(onClick = onMore),
      ) {
        Icon(
          painter = painterResource(R.drawable.more_horiz),
          contentDescription = null,
          tint = textColor,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    Spacer(Modifier.height(18.dp))

    // Thin seek bar (custom so the track stays slim like the reference).
    var barWidthPx by remember { mutableIntStateOf(1) }
    val fraction =
      if (safeDuration > 0L) (positionMs.coerceIn(0L, safeDuration).toFloat() / safeDuration) else 0f
    Box(
      contentAlignment = Alignment.CenterStart,
      modifier =
        Modifier.fillMaxWidth()
          .height(24.dp)
          .pointerInput(safeDuration) {
            if (safeDuration > 0L) {
              detectTapGestures { offset ->
                onSeek((offset.x / barWidthPx * safeDuration).toLong().coerceIn(0L, safeDuration))
                onSeekFinished()
              }
            }
          }
          .pointerInput(safeDuration) {
            if (safeDuration > 0L) {
              detectHorizontalDragGestures(
                onDragEnd = { onSeekFinished() },
                onDragCancel = { onSeekFinished() },
              ) { change, _ ->
                onSeek((change.position.x / barWidthPx * safeDuration).toLong().coerceIn(0L, safeDuration))
              }
            }
          }
          .onSizeChanged { barWidthPx = it.width.coerceAtLeast(1) },
    ) {
      Box(
        Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)).background(textColor.copy(alpha = 0.22f)),
      )
      Box(
        Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(5.dp).clip(RoundedCornerShape(50)).background(textColor.copy(alpha = 0.85f)),
      )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(premiumTime(positionMs), color = dim, fontSize = 12.sp)
      Text(
        if (safeDuration > 0L) "-" + premiumTime(safeDuration - positionMs) else "--:--",
        color = dim,
        fontSize = 12.sp,
      )
    }

    Spacer(Modifier.height(18.dp))

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onPrevious, enabled = canSkipPrevious, modifier = Modifier.size(72.dp)) {
        Icon(
          painter = painterResource(R.drawable.fast_forward_solid),
          contentDescription = null,
          tint = if (canSkipPrevious) textColor else dim.copy(alpha = 0.4f),
          modifier = Modifier.size(48.dp).graphicsLayer(scaleX = -1f),
        )
      }
      IconButton(onClick = onPlayPause, modifier = Modifier.size(84.dp)) {
        Icon(
          painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
          contentDescription = null,
          tint = textColor,
          modifier = Modifier.size(64.dp),
        )
      }
      IconButton(onClick = onNext, enabled = canSkipNext, modifier = Modifier.size(72.dp)) {
        Icon(
          painter = painterResource(R.drawable.fast_forward_solid),
          contentDescription = null,
          tint = if (canSkipNext) textColor else dim.copy(alpha = 0.4f),
          modifier = Modifier.size(48.dp),
        )
      }
    }

    Spacer(Modifier.height(22.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onLyrics) {
        Icon(
          painter = painterResource(R.drawable.lyrics),
          contentDescription = null,
          tint = dim,
          modifier = Modifier.size(24.dp),
        )
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(chipBg).padding(horizontal = 6.dp),
      ) {
        IconButton(onClick = onShuffle) {
          Icon(
            painter = painterResource(if (shuffleEnabled) R.drawable.shuffle_on else R.drawable.shuffle),
            contentDescription = null,
            tint = if (shuffleEnabled) accentColor else textColor,
            modifier = Modifier.size(22.dp),
          )
        }
        IconButton(onClick = onRepeat) {
          Icon(
            painter =
              painterResource(
                when (repeatMode) {
                  Player.REPEAT_MODE_ONE -> R.drawable.repeat_one_on
                  Player.REPEAT_MODE_ALL -> R.drawable.repeat_on
                  else -> R.drawable.repeat
                },
              ),
            contentDescription = null,
            tint = if (repeatMode == Player.REPEAT_MODE_OFF) textColor else accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      IconButton(onClick = onQueue) {
        Icon(
          painter = painterResource(R.drawable.list),
          contentDescription = null,
          tint = dim,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(Modifier.height(8.dp))
  }
}
