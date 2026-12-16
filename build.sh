#!/bin/bash
set -e
export JAVA_HOME=$HOME/.jdks/jdk-17.0.20.1+1
export PATH=$JAVA_HOME/bin:$PATH
cd "$(dirname "$0")"
SDK=$HOME/Android/Sdk; BT=$SDK/build-tools/35.0.0; JAR=$SDK/platforms/android-35/android.jar
rm -rf out gen && mkdir -p out/classes gen
$BT/aapt2 compile --dir res -o out/res.zip
$BT/aapt2 link -I $JAR --manifest AndroidManifest.xml --min-sdk-version 30 --target-sdk-version 35 \
  --java gen -0 mp4 -o out/base.apk out/res.zip
"$JAVA_HOME/bin/javac" -source 17 -target 17 -cp $JAR -d out/classes gen/dev/clockhome/R.java src/dev/clockhome/*.java
$BT/d8 --lib $JAR --min-api 30 --output out out/classes/dev/clockhome/*.class
cp out/base.apk out/unsigned.apk && (cd out && zip -q -j unsigned.apk classes.dex)
$BT/zipalign -f -p 4 out/unsigned.apk out/aligned.apk
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=clockhome" >/dev/null 2>&1
$BT/apksigner sign --ks debug.keystore --ks-pass pass:android --out out/clockhome.apk out/aligned.apk
ls -l out/clockhome.apk
