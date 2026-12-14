#!/usr/bin/env bash
# build_offline.sh — ساخت کامل RayaDent Offline از صفر (بدون Gradle، بدون AndroidX)
set -e
P=/home/z/my-project/offline-app
APP=$P/app
SDK=/home/z/my-project/sdk
BT=$SDK/bt/android-14
AJ=$SDK/android-34/android.jar
OUT=$P/out
SRC=$APP/src
KS=/home/z/my-project/app-review/keystore/rayadent-patch.keystore

rm -rf $OUT && mkdir -p $OUT/classes $OUT/dex $OUT/flat

echo "== 1) aapt2 compile =="
$BT/aapt2 compile --dir $APP/res -o $OUT/flat/res.zip 2>&1 | grep -v "^$" || true
ls -la $OUT/flat/res.zip

echo "== 2) aapt2 link =="
$BT/aapt2 link -o $OUT/base.apk \
  -I $AJ \
  --manifest $APP/AndroidManifest.xml \
  --min-sdk-version 23 --target-sdk-version 34 \
  --version-code 110 --version-name 3.0.0 \
  --auto-add-overlay \
  $OUT/flat/res.zip
echo "   base.apk: $(du -h $OUT/base.apk | cut -f1)"

echo "== 3) assets =="
cd $APP && zip -q -r $OUT/base.apk assets -x "*.DS_Store"

echo "== 4) ecj compile =="
java -jar /tmp/my-project/tools/ecj.jar \
  -source 8 -target 8 -nowarn -encoding UTF-8 \
  -classpath $AJ \
  -d $OUT/classes \
  $(find $SRC -name "*.java") 2>&1 | tail -5
echo "   classes: $(find $OUT/classes -name '*.class' | wc -l)"

echo "== 5) d8 dex =="
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 \
  --release --lib $AJ --min-api 23 \
  --output $OUT/dex \
  $(find $OUT/classes -name "*.class")
ls -la $OUT/dex/

echo "== 6) pack dex =="
cd $OUT/dex && zip -q -j $OUT/base.apk classes.dex

echo "== 7) zipalign =="
$BT/zipalign -f 4 $OUT/base.apk $OUT/aligned.apk

echo "== 8) sign =="
java -jar /tmp/my-project/tools/uber-apk-signer.jar \
  -a $OUT/aligned.apk \
  --ks $KS --ksAlias rayadent --ksPass RayadenT2026! --ksKeyPass RayadenT2026! \
  --out $OUT 2>&1 | tail -6

FINAL=$OUT/aligned-aligned.apk
[ -f "$FINAL" ] || FINAL=$(ls $OUT/*aligned*.apk | grep -v "^$OUT/aligned.apk$" | head -1)
cp "$FINAL" /home/z/my-project/download/RayaDent-Offline-v3.0.0.apk
echo "== DONE =="
ls -la /home/z/my-project/download/RayaDent-Offline-v3.0.0.apk
