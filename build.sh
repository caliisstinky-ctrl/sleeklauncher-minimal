#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="$HOME/workspace/jdk/current"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/workspace/android-sdk"
BT="$SDK/build-tools/34.0.0"
JAR="$SDK/platforms/android-34/android.jar"
OUT=build
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$JAR" --manifest AndroidManifest.xml \
  --java "$OUT/gen" -A assets "$OUT/res.zip" --min-sdk-version 26 --target-sdk-version 34
find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 17 -target 17 -cp "$JAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$JAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cp "$OUT/unsigned.apk" "$OUT/with-dex.apk"
(cd "$OUT/dex" && zip -q ../with-dex.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/with-dex.apk" "$OUT/aligned.apk"
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Cali,C=US"
fi
mkdir -p "$HOME/workspace/your_files"
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out "$HOME/workspace/your_files/sleek-launcher-minimal-v8.0.0.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose "$HOME/workspace/your_files/sleek-launcher-minimal-v8.0.0.apk"
"$BT/aapt2" dump badging "$HOME/workspace/your_files/sleek-launcher-minimal-v8.0.0.apk" | head -8
ls -l "$HOME/workspace/your_files/sleek-launcher-minimal-v8.0.0.apk"
