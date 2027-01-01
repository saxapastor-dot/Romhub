#!/usr/bin/env python3
from pathlib import Path
import re, shutil, zipfile
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
qube = root / "vendor" / "QubeVM" / "qubevm"
apk = Path("/tmp/qubevm-arm64.apk")
if not (qube / "src/main/java/com/max2idea/android/qube/main/QubeActivity.java").is_file():
    raise SystemExit("QubeVM source checkout is missing.")
if not apk.is_file():
    raise SystemExit("Official QubeVM ARM64 release APK is missing.")

build_file = qube / "build.gradle"
text = build_file.read_text()
text = text.replace("apply plugin: 'com.android.application'", "apply plugin: 'com.android.library'")
text = re.sub(r'^\s*applicationId\s*=\s*["\'][^"\']+["\']\s*\n', '', text, flags=re.M)
marker = "androidComponents {"
start = text.find(marker)
if start >= 0:
    brace, depth, end = text.find("{", start), 0, None
    for i in range(brace, len(text)):
        if text[i] == "{": depth += 1
        elif text[i] == "}":
            depth -= 1
            if depth == 0:
                end = i + 1
                break
    if end is None: raise SystemExit("Could not remove APK-only output block.")
    text = text[:start] + text[end:]
text = text.replace("compileSdk = 37", "compileSdk = 36")
text = text.replace("targetSdk = 37", "targetSdk = 35")
build_file.write_text(text)

manifest_path = qube / "src/main/AndroidManifest.xml"
tree = ET.parse(manifest_path)
manifest = tree.getroot()
android = "{http://schemas.android.com/apk/res/android}"
for attr in (android+"versionCode", android+"versionName", android+"installLocation"):
    manifest.attrib.pop(attr, None)
for app in manifest.findall("application"):
    for activity in app.findall("activity"):
        if activity.attrib.get(android+"name", "").endswith(".QubeActivity"):
            for intent_filter in list(activity.findall("intent-filter")):
                actions = [x.attrib.get(android+"name", "") for x in intent_filter.findall("action")]
                cats = [x.attrib.get(android+"name", "") for x in intent_filter.findall("category")]
                if "android.intent.action.MAIN" in actions and "android.intent.category.LAUNCHER" in cats:
                    activity.remove(intent_filter)
ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
ET.register_namespace("tools", "http://schemas.android.com/tools")
tree.write(manifest_path, encoding="utf-8", xml_declaration=True)

jni = qube / "src/main/jniLibs/arm64-v8a"
jni.mkdir(parents=True, exist_ok=True)
required = {"libcompat-qube.so","libcompat-musl.so","libglib-2.0.so","libpixman-1.so","libqube.so","libqemu-system-x86_64.so"}
with zipfile.ZipFile(apk) as archive:
    entries = [n for n in archive.namelist() if n.startswith("lib/arm64-v8a/") and n.endswith(".so")]
    if not entries: raise SystemExit("No ARM64 native libraries in official QubeVM APK.")
    for name in entries:
        (jni / Path(name).name).write_bytes(archive.read(name))
present = {p.name for p in jni.glob("*.so")}
missing = required - present
if missing: raise SystemExit("Missing required QEMU libraries: " + ", ".join(sorted(missing)))

license_dir = root / "app/src/main/assets/third_party"
license_dir.mkdir(parents=True, exist_ok=True)
shutil.copy2(root / "vendor/QubeVM/COPYING", license_dir / "QubeVM-GPL-3.0.txt")
(license_dir / "QubeVM-NOTICE.txt").write_text(
    "ROM-HUB incorporates QubeVM 7.1.9 source and ARM64 native libraries.\n"
    "Upstream: https://github.com/rhn-1k/QubeVM (tag 7.1.9).\n"
    "QubeVM is licensed under GNU GPL version 3. See QubeVM-GPL-3.0.txt.\n",
    encoding="utf-8")
print("Prepared QubeVM with " + str(len(present)) + " ARM64 native libraries.")
