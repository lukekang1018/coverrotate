set -e
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out && mkdir -p out/gen out/cls
aapt package -f -m -J out/gen -M AndroidManifest.xml -S res -I $J --min-sdk-version 30 --target-sdk-version 33
javac -nowarn --release 8 -encoding utf-8 -cp $J -d out/cls $(find src out/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/cls
aapt package -f -M AndroidManifest.xml -S res -I $J --min-sdk-version 30 --target-sdk-version 33 -F out/u.apk
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -f -p 4 out/u.apk out/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass android -keypass android -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname CN=CoverRotate
apksigner sign --min-sdk-version 23 --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --ks key.jks --ks-pass pass:android --out CoverRotate.apk out/a.apk
apksigner verify -v CoverRotate.apk | head -5
aapt dump badging CoverRotate.apk | grep -Ei 'package|sdkVersion|targetSdk|launchable'
