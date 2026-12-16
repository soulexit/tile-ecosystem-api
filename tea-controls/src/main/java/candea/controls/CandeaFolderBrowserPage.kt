package candea.controls

// Synced from Candea (candea-controls/src/main/java/candea/controls/CandeaFolderBrowserPage.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import candea.core.CandeaFontFamily
import candea.core.CandeaTheme

/**
 * Walks the phone's storage to pick a folder (for lists like "leave out" or "play from"). Shows
 * every folder, plus the [known] ones storage access can't list; folders holding [known] ones are
 * marked with [markIcon] (a note for music, a picture for photos). Folders already in the list, or
 * under one that is ([taken]), can't be picked again. Folders are paths like "Music/Daft Punk/",
 * as MediaStore's RELATIVE_PATH gives them.
 */
@Composable
fun CandeaFolderBrowserPage(
    appTitle: String,
    title: String,
    known: List<String>,
    taken: List<String>,
    @DrawableRes markIcon: Int,
    /** What choosing the open folder does, as the button under its path says it ("leave this folder out"). */
    pickLabel: String,
    onPick: (String) -> Unit,
    onClose: () -> Unit,
) {
    var path by remember { mutableStateOf("") }
    val knownWithParents = remember(known) { withParents(known) }
    BackHandler { if (path.isEmpty()) onClose() else path = parentOf(path) }

    val children by produceState<List<String>?>(null, path) {
        value = null
        value = withContext(Dispatchers.IO) { subfolders(path, known) }
    }
    val inList = path.isNotEmpty() && taken.any { path.startsWith(it) }

    CandeaPage(
        appTitle = appTitle,
        title = title,
    ) {
        Text(
            text = if (path.isEmpty()) stringResource(R.string.candea_phone_storage) else path.trimEnd('/'),
            fontFamily = CandeaFontFamily, fontSize = 18.sp, style = CandeaTheme.colors.gradientText(CandeaTheme.colors.accent),
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        // Said in words under the path, as an icon read as "make a folder". The top folder can't be
        // picked (it would be every folder), so it has none.
        if (path.isNotEmpty()) {
            CandeaButton(
                label = pickLabel,
                onClick = { onPick(path) },
                enabled = !inList,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        if (inList) {
            Text(
                text = stringResource(R.string.candea_folder_in_list),
                fontFamily = CandeaFontFamily, fontSize = 15.sp, color = CandeaTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        val list = children
        if (list != null && list.isEmpty()) {
            Text(
                text = stringResource(R.string.candea_no_subfolders),
                fontFamily = CandeaFontFamily, fontSize = 18.sp, color = CandeaTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(list.orEmpty(), key = { it }) { folder ->
                val marked = folder in knownWithParents
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { path = folder }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    // Marks folders that already hold what the list is about.
                    if (marked) {
                        Icon(painterResource(markIcon), null, tint = CandeaTheme.colors.accent, modifier = Modifier.size(20.dp))
                    } else {
                        Spacer(Modifier.width(20.dp))
                    }
                    Text(
                        text = folder.trimEnd('/').substringAfterLast('/'),
                        fontFamily = CandeaFontFamily, fontWeight = FontWeight.Light, fontSize = 22.sp,
                        color = CandeaTheme.colors.textPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 14.dp),
                    )
                }
            }
        }
    }
}

/** Every folder and the folders above it, like "Music/" for "Music/Daft Punk/". */
private fun withParents(folders: Collection<String>): Set<String> = folders.flatMapTo(HashSet()) { folder ->
    val parts = folder.trimEnd('/').split('/').filter { it.isNotEmpty() }
    parts.indices.map { parts.take(it + 1).joinToString("/") + "/" }
}

private fun parentOf(path: String): String =
    path.trimEnd('/').substringBeforeLast('/', "").let { if (it.isEmpty()) "" else "$it/" }

/** The folders right under [path]: from storage, and from songs' folders (some storage won't list). */
private fun subfolders(path: String, known: List<String>): List<String> {
    val onDisk = runCatching {
        File(Environment.getExternalStorageDirectory(), path).listFiles()
            ?.filter { it.isDirectory && !it.name.startsWith(".") && !(path.isEmpty() && it.name == "Android") }
            ?.map { "$path${it.name}/" }
    }.getOrNull().orEmpty()
    val fromKnown = withParents(known).filter { it != path && parentOf(it) == path }
    return (onDisk + fromKnown).distinct().sortedBy { it.lowercase(Locale.ROOT) }
}
