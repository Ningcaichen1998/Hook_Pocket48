#!/bin/sh
# 口袋48 极简观看 —— 无 Gradle 构建脚本（Debian aapt + javac + d8.jar + zipalign + apksigner）
set -e

BT=/workspace/sdk/android-14
D8JAR=$BT/lib/d8.jar
AJAR=/workspace/sdk/android-34/android.jar
SRC=/workspace/p48clean
OUT=$SRC/build

rm -rf "$OUT"
mkdir -p "$OUT/stubs" "$OUT/classes" "$OUT/dex"

echo "== 1/6 aapt (资源 + manifest)"
aapt package -f \
    -M "$SRC/AndroidManifest.xml" \
    -S "$SRC/res" \
    -A "$SRC/assets" \
    -I "$AJAR" \
    --min-sdk-version 26 --target-sdk-version 34 \
    -F "$OUT/base.apk"

echo "== 2/6 javac stubs"
javac -nowarn -encoding UTF-8 --release 11 -d "$OUT/stubs" -classpath "$AJAR" \
    $(find "$SRC/stubs" -name '*.java')

echo "== 3/6 javac module"
javac -nowarn -parameters -encoding UTF-8 --release 11 -d "$OUT/classes" -classpath "$AJAR:$OUT/stubs" \
    $(find "$SRC/src" -name '*.java')

echo "== 4/6 d8"
java -cp "$D8JAR" com.android.tools.r8.D8 --lib "$AJAR" --min-api 26 --output "$OUT/dex" \
    $(find "$OUT/classes" -name '*.class')

echo "== 5/6 打包 classes.dex"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT" && zip -j unsigned.apk dex/classes.dex >/dev/null)
zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

echo "== 6/6 签名"
if [ ! -f "$SRC/debug.keystore" ]; then
    keytool -genkeypair -keystore "$SRC/debug.keystore" -alias p48clean \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -storepass android -keypass android -dname "CN=P48Clean" >/dev/null 2>&1
fi

apksigner sign --ks "$SRC/debug.keystore" --ks-pass pass:android \
    --key-pass pass:android --out "$OUT/P48Clean-1.0.apk" "$OUT/aligned.apk"

apksigner verify --print-certs "$OUT/P48Clean-1.0.apk" | head -4
ls -l "$OUT/P48Clean-1.0.apk"
echo "OK: $OUT/P48Clean-1.0.apk"
