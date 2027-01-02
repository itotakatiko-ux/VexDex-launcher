"""Apply TURBO Launcher identity and native Android home to the pinned game runtime."""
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
    "applicationId testBuild ? 'com.lukagejak.horizon.test' : 'com.lukagejak.horizon'",
    "applicationId testBuild ? 'com.turbo.launcher.test' : 'com.turbo.launcher'")
replace_once(strings, '<string name="app_name">Horizon</string>',
    '<string name="app_name">TURBO Launcher</string>')

# Bind the selected Guest profile to Horizon's actual offline player name.
launch_options = Path("crates/horizon-client/src/game/runtime/launch_options.rs")
replace_once(launch_options,
    'player_name: std::env::var("HORIZON_PLAYER_NAME")\\n                .ok()\\n                .filter(|n| !n.is_empty()),',
    'player_name: std::env::var("HORIZON_PLAYER_NAME")\\n                .ok()\\n                .filter(|n| !n.is_empty())\\n                .or_else(|| {\\n                    let path = horizon_client::android::backend::data_dir().join("turbo_guest_name.txt");\\n                    std::fs::read_to_string(path).ok().map(|name| name.trim().to_owned())\\n                        .filter(|name| horizon_client::offline_name::is_valid(name))\\n                }),')

src = manifest.read_text(encoding="utf-8")
app_start = src.index("<application")
app_end = src.index(">", app_start)
app_tag = src[app_start:app_end + 1]
for attr in ("icon", "roundIcon"):
    if f'android:{attr}=' in app_tag:
        app_tag = re.sub(rf'android:{attr}="[^"]+"', f'android:{attr}="@drawable/turbo_launcher"', app_tag)
    else:
        app_tag = app_tag[:-1] + f' android:{attr}="@drawable/turbo_launcher">'
src = src[:app_start] + app_tag + src[app_end + 1:]

if 'android:name=".HomeActivity"' not in src:
    m = re.search(r'<activity[^>]*android:name="\.HorizonActivity"[^>]*>.*?</activity>', src, re.S)
    if not m:
        raise SystemExit("Game runtime activity declaration not found.")
    activity = m.group(0)
    launcher = re.compile(r'<intent-filter>\s*<action android:name="android.intent.action.MAIN"\s*/>\s*<category android:name="android.intent.category.LAUNCHER"\s*/>\s*</intent-filter>', re.S)
    activity2, count = launcher.subn("", activity)
    if count != 1:
        raise SystemExit(f"Expected one runtime launcher filter, found {count}.")
    src = src[:m.start()] + activity2 + src[m.end():]
    home = '''
        <activity
            android:name=".HomeActivity"
            android:exported="true"
            android:screenOrientation="landscape"
            android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboard|keyboardHidden|uiMode">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
'''
    provider_at = src.index("<provider")
    src = src[:provider_at] + home + src[provider_at:]
manifest.write_text(src, encoding="utf-8")

java = root / "java/HomeActivity.java"
dest = app / "src/main/java/com/lukagejak/horizon/HomeActivity.java"
dest.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(java, dest)

update_manager = root / "java/UpdateManager.java"
update_dest = app / "src/main/java/com/lukagejak/horizon/UpdateManager.java"
if not update_manager.exists():
    raise SystemExit("Missing UpdateManager.java")
shutil.copy2(update_manager, update_dest)

steve = root / "java/Steve3DView.java"
steve_dest = app / "src/main/java/com/lukagejak/horizon/Steve3DView.java"
if not steve.exists():
    raise SystemExit("Missing Steve3DView.java")
shutil.copy2(steve, steve_dest)

# Remove the previously shipped but unreachable clothing editor.
clothing_dest = app / "src/main/java/com/lukagejak/horizon/ClothingStoreActivity.java"
if clothing_dest.exists():
    clothing_dest.unlink()
manifest_text = manifest.read_text(encoding="utf-8")
manifest_text = re.sub(r'\s*<activity\s+android:name="\.ClothingStoreActivity".*?</activity>\s*', '\n', manifest_text, flags=re.S)
manifest.write_text(manifest_text, encoding="utf-8")

# Use the exact user-provided TURBO logo and winter video from the repository.
icon = root / "assets" / "Main2x.png"
if not icon.exists():
    raise SystemExit("Missing uploaded TURBO logo: android-overlay/assets/Main2x.png")
icon_dest = app / "src/main/res/drawable-nodpi/turbo_launcher.png"
icon_dest.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(icon, icon_dest)

videos = list((root / "assets").glob("*.mp4"))
if len(videos) != 1:
    raise SystemExit(f"Expected exactly one uploaded MP4 background, found {len(videos)}.")
assets_dest = app / "src/main/assets"
assets_dest.mkdir(parents=True, exist_ok=True)
shutil.copy2(videos[0], assets_dest / "turbo_background.mp4")
print("TURBO branding, uploaded PNG icon, and silent looping winter video installed.")
