package echo.music.iad1tya.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
 * SHOR MUSIC premium Now Playing layout. Stateless on purpose: all state and actions come in as
 * parameters, so the player screen keeps owning playback logic.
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
  modifier: Modifier = Modifier,
  artworkContent: (@Composable () -> Unit)? = null,
) {
  val dim = textColor.copy(alpha = 0.65f)
  val safeDuration = if (durationMs > 0L) durationMs else 0L
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp),
  ) {
    Spacer(Modifier.height(72.dp))

    // Artwork
    Box(
      modifier =
        Modifier.weight(1f, fill = false)
          .fillMaxWidth()
          .aspectRatio(1f)
          .shadow(28.dp, RoundedCornerShape(28.dp), clip = false)
          .clip(RoundedCornerShape(28.dp))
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

    Spacer(Modifier.height(28.dp))

    Text(
      text = title,
      color = textColor,
      fontSize = 26.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(4.dp))
    Text(
      text = artist,
      color = dim,
      fontSize = 16.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(20.dp))

    Slider(
      value = positionMs.coerceIn(0L, if (safeDuration > 0L) safeDuration else 0L).toFloat(),
      onValueChange = { onSeek(it.toLong()) },
      onValueChangeFinished = onSeekFinished,
      valueRange = 0f..(if (safeDuration > 0L) safeDuration.toFloat() else 1f),
      enabled = safeDuration > 0L,
      colors =
        SliderDefaults.colors(
          thumbColor = accentColor,
          activeTrackColor = accentColor,
          inactiveTrackColor = textColor.copy(alpha = 0.2f),
          disabledThumbColor = accentColor.copy(alpha = 0.4f),
          disabledActiveTrackColor = accentColor.copy(alpha = 0.4f),
          disabledInactiveTrackColor = textColor.copy(alpha = 0.2f),
        ),
      modifier = Modifier.fillMaxWidth(),
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(premiumTime(positionMs), color = dim, fontSize = 12.sp)
      Text(
        if (safeDuration > 0L) "-" + premiumTime(safeDuration - positionMs) else "--:--",
        color = dim,
        fontSize = 12.sp,
      )
    }

    Spacer(Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onShuffle) {
        Icon(
          painter = painterResource(if (shuffleEnabled) R.drawable.shuffle_on else R.drawable.shuffle),
          contentDescription = null,
          tint = if (shuffleEnabled) accentColor else dim,
        )
      }
      IconButton(onClick = onPrevious, enabled = canSkipPrevious, modifier = Modifier.size(56.dp)) {
        Icon(
          painter = painterResource(R.drawable.skip_previous),
          contentDescription = null,
          tint = if (canSkipPrevious) textColor else dim.copy(alpha = 0.4f),
          modifier = Modifier.size(36.dp),
        )
      }
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(76.dp)
            .shadow(12.dp, CircleShape)
            .clip(CircleShape)
            .background(accentColor)
            .clickable(onClick = onPlayPause),
      ) {
        Icon(
          painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
          contentDescription = null,
          tint = onAccentColor,
          modifier = Modifier.size(38.dp),
        )
      }
      IconButton(onClick = onNext, enabled = canSkipNext, modifier = Modifier.size(56.dp)) {
        Icon(
          painter = painterResource(R.drawable.skip_next),
          contentDescription = null,
          tint = if (canSkipNext) textColor else dim.copy(alpha = 0.4f),
          modifier = Modifier.size(36.dp),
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
          tint = if (repeatMode == Player.REPEAT_MODE_OFF) dim else accentColor,
        )
      }
    }

    Spacer(Modifier.height(16.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PremiumChip(
        iconRes = R.drawable.bedtime,
        label = if (sleepTimerActive) sleepTimerLabel else "Sleep",
        active = sleepTimerActive,
        textColor = textColor,
        accentColor = accentColor,
        onClick = onSleepTimer,
      )
      PremiumChip(
        iconRes = R.drawable.lyrics,
        label = "Lyrics",
        active = false,
        textColor = textColor,
        accentColor = accentColor,
        onClick = onLyrics,
      )
    }
    Spacer(Modifier.height(16.dp))
  }
}

@Composable
private fun PremiumChip(
  iconRes: Int,
  label: String,
  active: Boolean,
  textColor: Color,
  accentColor: Color,
  onClick: () -> Unit,
) {
  val bg = if (active) accentColor.copy(alpha = 0.22f) else textColor.copy(alpha = 0.1f)
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      Modifier.clip(RoundedCornerShape(50)).background(bg).clickable(onClick = onClick).padding(
        horizontal = 16.dp,
        vertical = 10.dp,
      ),
  ) {
    Icon(
      painter = painterResource(iconRes),
      contentDescription = null,
      tint = if (active) accentColor else textColor.copy(alpha = 0.85f),
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.size(8.dp))
    Text(label, color = textColor.copy(alpha = 0.9f), fontSize = 13.sp)
  }
}

