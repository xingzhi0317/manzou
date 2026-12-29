# 需要：javac、dalvik-exchange、aapt、zipalign、apksigner，以及 android-23 的 android.jar
# Ubuntu: apt install openjdk-17-jdk-headless dalvik-exchange aapt zipalign apksigner libandroid-23-java
# 签名密钥第一次会自动生成，请自己保管好，不要上传。
set -e
: "${KEYPASS:?请先设置签名密码，例如 KEYPASS=你自己的密码 bash build.sh}"
J=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar};rm -rf out;mkdir -p out/c
javac -nowarn -source 8 -target 8 -bootclasspath $J -d out/c $(find src -name '*.java') 2>&1 > out/j.txt || { cat out/j.txt; exit 1; }
dalvik-exchange --dex --min-sdk-version=24 --output=out/classes.dex out/c 2>&1 | grep -v Picked || true
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F out/u.apk
(cd out && aapt add u.apk classes.dex >/dev/null);zipalign -f 4 out/u.apk out/a.apk
[ -f key.jks ]||keytool -genkeypair -keystore key.jks -storepass $KEYPASS -keypass $KEYPASS -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=manzou" 2>/dev/null
apksigner sign --ks key.jks --ks-pass pass:$KEYPASS --out manzou.apk out/a.apk 2>&1 | grep -v Picked||true
apksigner verify --verbose --min-sdk-version 24 manzou.apk 2>&1 | grep -i 'verif' | head -5;aapt dump badging manzou.apk | grep -E "package|sdkV|targetS|launchable|permission";ls -l manzou.apk
