"""Apply TURBO Launcher identity and a native home entry point to Horizon Android."""
from pathlib import Path
import re
import shutil

root = Path(__file__).resolve().parent
app = Path("android/app")
gradle = app / "build.gradle"
manifest = app / "src/main/AndroidManifest.xml"
strings = app / "src/main/res/values/strings.xml"

def replace_once(path, old, new):
    s = path.read_text(encoding="utf-8")
    if s.count(old) != 1:
        raise SystemExit(f"Unsafe patch: expected one match in {path}: {old!r}")
    path.write_text(s.replace(old, new), encoding="utf-8")

replace_once(gradle,
    "applicationId testBuild ? 'com.snowy.launcher.test' : 'com.snowy.launcher'",
    "applicationId testBuild ? 'com.turbo.launcher.test' : 'com.turbo.launcher'")
replace_once(strings, '<string name="app_name">Snowy Launcher</string>',
    '<string name="app_name">TURBO Launcher</string>')

src = manifest.read_text(encoding="utf-8")
app_match = re.search(r'<application\\b[^>]*>', src)
if not app_match:
    raise SystemExit("Application element not found.")
app_tag = app_match.group(0)
if 'android:icon=' in app_tag:
    app_tag = re.sub(r'android:icon="[^"]+"', 'android:icon="@drawable-nodpi/turbo_launcher"', app_tag)
else:
    app_tag = app_tag[:-1] + ' android:icon="@drawable-nodpi/turbo_launcher">'
src = src[:app_match.start()] + app_tag + src[app_match.end():]

if 'android:name=".HomeActivity"' in src:
    raise SystemExit("HomeActivity already installed; refusing to patch twice.")
m = re.search(r'(<activity\\b(?=[^>]*android:name="\\.HorizonActivity")[^>]*>)(.*?)(</activity>)', src, re.S)
if not m:
    raise SystemExit("HorizonActivity declaration not found.")
activity = m.group(0)
launcher = re.compile(r'\\s*<intent-filter>\\s*<action android:name="android.intent.action.MAIN"\\s*/>\\s*<category android:name="android.intent.category.LAUNCHER"\\s*/>\\s*</intent-filter>', re.S)
activity2, count = launcher.subn("", activity)
if count != 1:
    raise SystemExit(f"Expected one Horizon launcher filter, found {count}.")
src = src[:m.start()] + activity2 + src[m.end():]
home = '''
        <activity
            android:name=".HomeActivity"
            android:exported="true"
            android:screenOrientation="sensorLandscape"
            android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboard|keyboardHidden|uiMode">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
'''
p = re.search(r'\\s*<provider\\b', src)
if not p:
    raise SystemExit("Could not locate provider insertion point.")
src = src[:p.start()] + "\\n" + home + src[p.start():]
manifest.write_text(src, encoding="utf-8")

java = root / "java/HomeActivity.java"
dest = app / "src/main/java/com/lukagejak/horizon/HomeActivity.java"
dest.parent.mkdir(parents=True, exist_ok=True)
if not java.exists():
    raise SystemExit("Missing android-overlay/java/HomeActivity.java")
shutil.copy2(java, dest)
assets = root / "assets" / "snowy"
if assets.exists():
    shutil.copytree(assets, app / "src/main/assets/snowy", dirs_exist_ok=True)
icon = root / "assets" / "turbo_launcher.png"
if not icon.exists():
    raise SystemExit("Missing TURBO launcher icon.")
icon_dest = app / "src/main/res/drawable-nodpi/turbo_launcher.png"
icon_dest.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(icon, icon_dest)
print("TURBO Android launcher entry point and icon installed.")
