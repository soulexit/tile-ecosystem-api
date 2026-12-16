package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaSoundPicker.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import androidx.compose.ui.res.stringResource
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import candea.core.CandeaFontFamily
import candea.core.CandeaIcons
import candea.core.CandeaTheme

/**
 * A full-screen list of sounds to listen to before choosing one: tapping a name selects it (in the
 * accent colour), the app bar plays or stops it, and saves or cancels. The caller holds [selected]
 * so it can handle special entries (such as "choose a file…") itself in [onSelect].
 * [previewUri] gives the sound to play for a value (null: nothing to play, e.g. "none");
 * [usage] is how it plays, e.g. [AudioAttributes.USAGE_ALARM] for alarm tones.
 */
@Composable
fun CandeaSoundPickerPage(
    appTitle: String,
    title: String,
    sounds: List<CandeaOption<String>>,
    selected: String,
    onSelect: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    previewUri: (String) -> Uri? = { value -> value.takeIf { it.isNotEmpty() }?.let(Uri::parse) },
    usage: Int = AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
    /** A first row that brings a sound from a file (e.g. cut from a song); null leaves it out. */
    onChooseFile: (() -> Unit)? = null,
    chooseFileLabel: String = "",
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // A media player of our own: opening a sound can be slow (Android's ringtone player does it on
    // the main thread, which froze the page), so it's opened in the background and starts when ready.
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    fun stop() {
        player?.let { p -> runCatching { p.stop() }; p.release() }
        player = null
    }
    fun play() {
        stop()
        val uri = previewUri(selected) ?: return
        val p = MediaPlayer()
        player = p
        p.setAudioAttributes(AudioAttributes.Builder().setUsage(usage).build())
        p.setOnPreparedListener { if (player === p) it.start() }
        p.setOnCompletionListener { if (player === p) stop() }
        p.setOnErrorListener { _, _, _ -> if (player === p) stop(); true }
        scope.launch(Dispatchers.IO) {
            runCatching {
                p.setDataSource(context, uri)
                p.prepareAsync()
            }.onFailure { withContext(Dispatchers.Main) { if (player === p) stop() } }
        }
    }
    DisposableEffect(Unit) { onDispose { player?.release() } }
    BackHandler { stop(); onCancel() }

    val accent = CandeaTheme.colors.accent
    CandeaPage(
        appTitle = appTitle,
        title = title,
        appBar = {
            if (player != null) {
                CandeaAppBarButton(CandeaIcons.Pause, stringResource(R.string.candea_stop)) { stop() }
            } else {
                CandeaAppBarButton(CandeaIcons.Play, stringResource(R.string.candea_play), enabled = previewUri(selected) != null) { play() }
            }
            CandeaAppBarButton(CandeaIcons.Check, stringResource(R.string.candea_save)) { stop(); onSave() }
            CandeaAppBarButton(CandeaIcons.Close, stringResource(R.string.candea_cancel)) { stop(); onCancel() }
        },
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            if (onChooseFile != null) {
                item {
                    Text(
                        text = chooseFileLabel,
                        fontFamily = CandeaFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 28.sp,
                        color = CandeaTheme.colors.textSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { stop(); onChooseFile() }
                            .padding(vertical = 10.dp),
                    )
                }
            }
            items(sounds) { option ->
                Text(
                    text = option.label,
                    fontFamily = CandeaFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 28.sp,
                    color = if (option.value == selected) accent else CandeaTheme.colors.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { stop(); onSelect(option.value) }
                        .padding(vertical = 10.dp),
                )
            }
        }
    }
}
