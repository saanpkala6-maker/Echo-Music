package echo.music.iad1tya.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.media3.common.Player
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi", sdk = [34])
class PremiumNowPlayingShotTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

  private fun shot(name: String, sleep: Boolean, playing: Boolean, shuffle: Boolean, repeat: Int) {
    rule.setContent {
      MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
          Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3B2A5A), Color(0xFF14111C))))
        ) {
          PremiumNowPlaying(
            title = "Sample Song Title",
            artist = "Sample Artist",
            thumbnailUrl = null,
            isPlaying = playing,
            positionMs = 84_000,
            durationMs = 212_000,
            shuffleEnabled = shuffle,
            repeatMode = repeat,
            canSkipPrevious = true,
            canSkipNext = true,
            sleepTimerActive = sleep,
            sleepTimerLabel = "28:41",
            textColor = Color.White,
            accentColor = Color.White,
            onAccentColor = Color.Black,
            onSeek = {},
            onSeekFinished = {},
            onPlayPause = {},
            onPrevious = {},
            onNext = {},
            onShuffle = {},
            onRepeat = {},
            onSleepTimer = {},
            onLyrics = {},
            modifier = Modifier.fillMaxSize(),
            artworkContent = {
              Box(
                Modifier.fillMaxSize()
                  .background(Brush.linearGradient(listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B), Color(0xFF6A82FB))))
              )
            },
          )
        }
      }
    }
    rule.waitForIdle()
    val view = rule.activity.window.decorView
    val w = 1080
    val h = 2340
    view.measure(
      android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
      android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY),
    )
    view.layout(0, 0, w, h)
    val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    view.draw(android.graphics.Canvas(bmp))
    val dir = File("build/shots").apply { mkdirs() }
    File(dir, "$name.png").outputStream().use {
      bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
    }
  }

  @Test
  fun playing() {
    shot("now_playing_playing", sleep = false, playing = true, shuffle = false, repeat = Player.REPEAT_MODE_OFF)
  }

  @Test
  fun pausedSleep() {
    shot("now_playing_paused_sleep", sleep = true, playing = false, shuffle = true, repeat = Player.REPEAT_MODE_ALL)
  }
}
