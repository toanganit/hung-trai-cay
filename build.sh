#!/usr/bin/env bash
set -euo pipefail
ROOT="$HOME/workspace/catch-the-fruit"
TOOLS="$HOME/workspace/cuu-thien-quy-dao/apk/tools"
APP="$ROOT/app"; OUT="$ROOT/out"
export JAVA_HOME="$TOOLS/jdk"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="$TOOLS/sdk"; BT="$SDK/build-tools/34.0.0"; AJAR="$SDK/platforms/android-34/android.jar"
rm -rf "$APP/classes" "$APP/dex"; mkdir -p "$APP/classes" "$APP/dex" "$OUT"
javac -encoding UTF-8 --release 8 -cp "$AJAR" -d "$APP/classes" $(find "$APP/src" -name '*.java')
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$APP/dex" $(find "$APP/classes" -name '*.class')
"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$AJAR" --manifest "$APP/AndroidManifest.xml" -A "$APP/assets" "$OUT/res.zip"
(cd "$APP/dex" && zip -q "$OUT/unsigned.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
APK="$ROOT/Hung-Trai-Cay-CatchTheFruit.apk"
"$BT/apksigner" sign --ks "$HOME/workspace/cuu-thien-quy-dao/apk/debug.keystore" --ks-pass pass:android --key-pass pass:android --out "$APK" "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose "$APK" | head -4
"$BT/aapt2" dump badging "$APK" | head -6
ls -l "$APK"; sha256sum "$APK"
