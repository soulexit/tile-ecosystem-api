#!/usr/bin/env python3
"""Copies Candea's controls, icons, fonts and colours into TEA's library modules.

    python3 tools/sync_from_candea.py /path/to/candea

Candea is the source of truth: run this after its controls change, then build TEA (./gradlew build).
TEA's own files (the theme, CandeaLook, CandeaProgressBar) are not touched. Each copied file gets a
header saying where it came from. A replacement that no longer matches stops the script, so a changed
source is noticed instead of copied half-adapted.
"""
import re
import shutil
import sys
from pathlib import Path

TEA = Path(__file__).resolve().parent.parent
HEADER = "// Synced from Candea ({src}) by tools/sync_from_candea.py. Change it in Candea, not here.\n"

# Candea's controls that only make sense inside Candea (its reminders, profiles, action center).
SKIP_CONTROLS = {"CandeaProfileChooser.kt", "CandeaQuickReply.kt", "CandeaRemindMe.kt"}

CORE_FILES = ["CandeaColors.kt", "CandeaTypography.kt", "CandeaIcons.kt", "CandeaSearch.kt", "CandeaSlidingText.kt"]

# Candea's code calls its gradient accents "moods"; TEA calls them gradient accents.
WORDS = [
    (r"\bCandeaMoods\b", "CandeaGradients"),
    (r"\bCandeaMood\b", "CandeaGradient"),
    (r"\bhasMood\b", "hasGradient"),
    (r"\bmoodText\b", "gradientText"),
    (r"\bmoods\b", "gradient accents"),
    (r"\bmood\b", "gradient accent"),
    # TEA's public text doesn't name other companies' products.
    (r"\bas Windows Phone's ", "as the classic "),
    (r"\bWindows Phone's ", "The classic "),
    (r"\bA Windows Phone ", "A classic "),
    (r"\bas on Windows Phone\b", "as in the classic design"),
    (r"\blike Windows Phone\b", "like the classic design"),
    (r", not Windows' four panes", ""),
    (r"\bMetro's\b", "the design's"),
]

# Exact edits per file: (old, new). Each old text must be there.
EDITS = {
    "CandeaPanoramaBackdrop.kt": [(
        "    val settings = candea.core.CandeaTheme.settings\n"
        "    val still = !settings.skyAnimated || (candea.core.rememberSavingBattery(settings.saverMode) && settings.saverSkyStill)\n",
        "    val still = candea.core.CandeaTheme.look.stillTiles\n",
    )],
}


def adapt(name: str, text: str, src: str) -> str:
    for old, new in EDITS.get(name, []):
        if old not in text:
            sys.exit(f"{name}: the text to adapt has changed in Candea:\n{old}")
        text = text.replace(old, new)
    for pattern, new in WORDS:
        text = re.sub(pattern, new, text)
    leftover = re.search(r"Windows|Microsoft|Lumia|Metro|Zune", text)
    if leftover:
        sys.exit(f"{name}: names another company's product ({leftover.group(0)}); add a replacement to WORDS")
    package_end = text.index("\n") + 1
    return text[:package_end] + "\n" + HEADER.format(src=src) + text[package_end:]


def copy_kotlin(src: Path, dst_dir: Path, candea: Path):
    dst_dir.mkdir(parents=True, exist_ok=True)
    text = adapt(src.name, src.read_text(), src.relative_to(candea).as_posix())
    (dst_dir / src.name).write_text(text)


def level_bar(candea: Path) -> str:
    """CandeaLevelBar lives in Candea's volume bar file; TEA gets it on its own."""
    source = (candea / "candea-core/src/main/java/candea/core/CandeaVolumeBar.kt").read_text()
    start = source.index("/** A flat track with the accent filled up to")
    end = source.index("\n}\n", source.index("fun CandeaLevelBar")) + 3
    return (
        "package candea.core\n\n"
        + HEADER.format(src="candea-core/.../CandeaVolumeBar.kt")
        + "\nimport androidx.compose.foundation.gestures.detectHorizontalDragGestures\n"
        "import androidx.compose.foundation.gestures.detectTapGestures\n"
        "import androidx.compose.foundation.layout.Box\n"
        "import androidx.compose.foundation.layout.fillMaxWidth\n"
        "import androidx.compose.foundation.layout.height\n"
        "import androidx.compose.runtime.Composable\n"
        "import androidx.compose.runtime.getValue\n"
        "import androidx.compose.runtime.mutableIntStateOf\n"
        "import androidx.compose.runtime.remember\n"
        "import androidx.compose.runtime.rememberUpdatedState\n"
        "import androidx.compose.runtime.setValue\n"
        "import androidx.compose.ui.Modifier\n"
        "import androidx.compose.ui.draw.drawBehind\n"
        "import androidx.compose.ui.geometry.Size\n"
        "import androidx.compose.ui.input.pointer.pointerInput\n"
        "import androidx.compose.ui.layout.onSizeChanged\n"
        "import androidx.compose.ui.unit.dp\n\n"
        + source[start:end]
    )


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    candea = Path(sys.argv[1]).resolve()
    core_src = candea / "candea-core/src/main"
    controls_src = candea / "candea-controls/src/main"
    core = TEA / "tea-core/src/main"
    controls = TEA / "tea-controls/src/main"

    for name in CORE_FILES:
        copy_kotlin(core_src / "java/candea/core" / name, core / "java/candea/core", candea)
    (core / "java/candea/core/CandeaLevelBar.kt").write_text(level_bar(candea))

    for folder, pattern in (("drawable", "ic_candea_*.xml"), ("font", "*.ttf")):
        out = core / "res" / folder
        if out.exists():
            shutil.rmtree(out)
        out.mkdir(parents=True)
        for f in sorted((core_src / "res" / folder).glob(pattern)):
            shutil.copy2(f, out / f.name)

    out = controls / "java/candea/controls"
    if out.exists():
        shutil.rmtree(out)
    for f in sorted((controls_src / "java/candea/controls").glob("*.kt")):
        if f.name not in SKIP_CONTROLS:
            copy_kotlin(f, out, candea)
    for values in ("values", "values-tr"):
        (controls / "res" / values).mkdir(parents=True, exist_ok=True)
        shutil.copy2(controls_src / "res" / values / "strings.xml", controls / "res" / values / "strings.xml")

    for licence in ("FluentUI-System-Icons-MIT.txt", "Selawik-OFL.txt"):
        (TEA / "licenses").mkdir(exist_ok=True)
        shutil.copy2(candea / "licenses" / licence, TEA / "licenses" / licence)
    print("Synced from", candea)


if __name__ == "__main__":
    main()
