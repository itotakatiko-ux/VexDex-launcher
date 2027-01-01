#!/usr/bin/env python3
"""Apply TURBO Launcher Classic branding to a clean PojavLauncher checkout."""
from pathlib import Path
import sys

root = Path(sys.argv[1] if len(sys.argv) > 1 else "classic-source")
app = root / "app_pojavlauncher"
required = [
    app / "src/main/res/values/colors.xml",
    app / "src/main/res/values/strings.xml",
    app / "src/main/AndroidManifest.xml",
    app / "build.gradle",
]
missing = [str(p) for p in required if not p.is_file()]
if missing:
    raise SystemExit("Pojav source layout not found: " + ", ".join(missing))

colors = app / "src/main/res/values/colors.xml"
lines = colors.read_text(encoding="utf-8").splitlines()
palette = {
    "minebutton_color": "#FFFF7A1A",
    "background_app": "#FF15110F",
    "background_overlay": "#FF35251D",
    "background_status_bar": "#FF8A3500",
    "background_bottom_bar": "#FF5B2600",
    "primary_text": "#FFFFFFFF",
    "secondary_text": "#FFFFC49A",
    "control_button_color": "#66FF9A52",
    "control_button_pressed_color": "#99FF7A1A",
}
seen = set()
for i, line in enumerate(lines):
    for name, value in palette.items():
        marker = '<color name="' + name + '">'
        if marker in line:
            before, rest = line.split(marker, 1)
            _, after = rest.split("</color>", 1)
            lines[i] = before + marker + value + "</color>" + after
            seen.add(name)
for name, value in palette.items():
    if name not in seen:
        lines.insert(-1, '    <color name="' + name + '">' + value + '</color>')
colors.write_text("\n".join(lines) + "\n", encoding="utf-8")

strings = app / "src/main/res/values/strings.xml"
s = strings.read_text(encoding="utf-8")
s = s.replace('<string name="app_name">PojavLauncher (Minecraft: Java Edition for Android)</string>',
              '<string name="app_name">TURBO Launcher Classic</string>')
s = s.replace('<string name="app_short_name">PojavLauncher</string>',
              '<string name="app_short_name">TURBO Classic</string>')
strings.write_text(s, encoding="utf-8")

gradle = app / "build.gradle"
s = gradle.read_text(encoding="utf-8")
old = 'applicationId "net.kdt.pojavlaunch"'
if old not in s:
    raise SystemExit("Could not safely change applicationId")
s = s.replace(old, 'applicationId "com.turbo.launcher.classic"', 1)
s = s.replace("'net.kdt.pojavlaunch.debug'", "'com.turbo.launcher.classic.debug'")
s = s.replace("'net.kdt.pojavlaunch.scoped.gamefolder.debug'", "'com.turbo.launcher.classic.scoped.gamefolder.debug'")
s = s.replace("'net.kdt.pojavlaunch.scoped.controlfolder.debug'", "'com.turbo.launcher.classic.scoped.controlfolder.debug'")
s = s.replace("'net.kdt.pojavlaunch.scoped.gamefolder'", "'com.turbo.launcher.classic.scoped.gamefolder'")
s = s.replace("'net.kdt.pojavlaunch.scoped.controlfolder'", "'com.turbo.launcher.classic.scoped.controlfolder'")
gradle.write_text(s, encoding="utf-8")

manifest = app / "src/main/AndroidManifest.xml"
s = manifest.read_text(encoding="utf-8")
s = s.replace('android:icon="@mipmap/ic_launcher"', 'android:icon="@drawable/ic_turbo_classic"')
s = s.replace('android:roundIcon="@mipmap/ic_launcher_round"', 'android:roundIcon="@drawable/ic_turbo_classic"')
manifest.write_text(s, encoding="utf-8")

icon = app / "src/main/res/drawable/ic_turbo_classic.xml"
icon.parent.mkdir(parents=True, exist_ok=True)
icon.write_text('''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#15110F" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#FF7A1A" android:pathData="M54,5L99,31L99,77L54,103L9,77L9,31z"/>
    <path android:fillColor="#24150E" android:pathData="M54,12L92,34L92,74L54,96L16,74L16,34z"/>
    <path android:fillColor="#FF7A1A" android:pathData="M54,22L69,52L60,50L60,71L48,71L48,50L39,52z"/>
    <path android:fillColor="#FFFFFF" android:pathData="M54,31L61,49L54,46L47,49z"/>
    <path android:fillColor="#FFB36B" android:pathData="M43,62L34,78L47,72zM65,62L74,78L61,72z"/>
    <path android:fillColor="#31C8FF" android:pathData="M50,77L54,88L58,77z"/>
</vector>
''', encoding="utf-8")
print("TURBO Launcher Classic branding applied.")
