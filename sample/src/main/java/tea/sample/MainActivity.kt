package tea.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import candea.controls.CandeaAppBarButton
import candea.controls.CandeaButton
import candea.controls.CandeaCheckBox
import candea.controls.CandeaDropdown
import candea.controls.CandeaMessageBox
import candea.controls.CandeaOption
import candea.controls.CandeaPivot
import candea.controls.CandeaTextField
import candea.controls.CandeaToggleSwitch
import candea.core.CandeaAccents
import candea.core.CandeaIcons
import candea.core.CandeaLevelBar
import candea.core.CandeaProgressBar
import candea.core.CandeaTheme

// A small app built only from TEA: the theme follows Candea when it's installed.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CandeaTheme {
                Box(Modifier.fillMaxSize().background(CandeaTheme.colors.background).padding(top = 24.dp)) {
                    Sample()
                }
            }
        }
    }
}

@Composable
private fun Sample() {
    var asking by remember { mutableStateOf(false) }
    CandeaPivot(
        appTitle = stringResource(R.string.app_title),
        titles = listOf(stringResource(R.string.page_controls), stringResource(R.string.page_accent)),
        appBar = {
            CandeaAppBarButton(CandeaIcons.Add, stringResource(R.string.add)) {}
            CandeaAppBarButton(CandeaIcons.Delete, stringResource(R.string.delete)) { asking = true }
        },
    ) { page ->
        if (page == 0) Controls() else Accent()
    }
    if (asking) {
        CandeaMessageBox(
            title = stringResource(R.string.delete_title),
            message = stringResource(R.string.delete_message),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = { asking = false },
            onCancel = { asking = false },
        )
    }
}

@Composable
private fun Label(text: String) =
    Text(text, style = CandeaTheme.typography.body, color = CandeaTheme.colors.textSecondary, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))

@Composable
private fun Controls() {
    var wifi by remember { mutableStateOf(true) }
    var remember by remember { mutableStateOf(false) }
    var volume by remember { mutableIntStateOf(6) }
    var name by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("medium") }
    val progress by remember { mutableFloatStateOf(0.62f) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Label(stringResource(R.string.wifi))
        CandeaToggleSwitch(wifi, { wifi = it })
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            CandeaCheckBox(remember, { remember = it })
            Text(stringResource(R.string.remember), style = CandeaTheme.typography.body, color = CandeaTheme.colors.textPrimary,
                modifier = Modifier.padding(start = 12.dp))
        }
        Label(stringResource(R.string.name_hint))
        CandeaTextField(name, { name = it }, placeholder = stringResource(R.string.name_hint))
        Label(stringResource(R.string.size))
        CandeaDropdown(
            options = listOf(
                CandeaOption(stringResource(R.string.small), "small"),
                CandeaOption(stringResource(R.string.medium), "medium"),
                CandeaOption(stringResource(R.string.large), "large"),
            ),
            selected = size,
            onSelect = { size = it },
        )
        Label(stringResource(R.string.volume))
        CandeaLevelBar(volume, 10, { volume = it })
        Label(stringResource(R.string.downloading))
        CandeaProgressBar(progress)
        Label(stringResource(R.string.waiting))
        CandeaProgressBar(null)
        Spacer(Modifier.height(24.dp))
        CandeaButton(stringResource(R.string.button), onClick = {}, compact = true)
        Spacer(Modifier.height(120.dp))
    }
}

@Composable
private fun Accent() {
    val look = CandeaTheme.look
    Column(Modifier.padding(horizontal = 24.dp)) {
        Text(
            if (look.accentName.isNotEmpty()) stringResource(R.string.following_candea, look.accentName) else stringResource(R.string.not_following),
            style = CandeaTheme.typography.body, color = CandeaTheme.colors.textPrimary,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CandeaAccents.classic.take(6).forEach { Box(Modifier.size(40.dp).background(it.color)) }
        }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(width = 200.dp, height = 100.dp).background(CandeaTheme.colors.accentBrush))
    }
}
