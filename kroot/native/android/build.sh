set -e; cd "$(dirname "$0")"; J=/usr/lib/android-sdk/platforms/android-23/android.jar; export JAVA_TOOL_OPTIONS=
rm -rf obj; mkdir -p obj/c
aapt package $DBG -f -m -J src -M AndroidManifest.xml -S res -A assets -I $J -0 arsc -F obj/u.apk
javac -encoding UTF-8 -nowarn -source 8 -target 8 -bootclasspath $J -d obj/c $(find src -name '*.java') 2>&1 | grep -v -i warning || true
dalvik-exchange --dex --min-sdk-version=21 --output=obj/classes.dex obj/c
(cd obj && aapt add u.apk classes.dex)
zipalign -f -p 4 obj/u.apk obj/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storetype JKS -alias kroot -keyalg RSA -keysize 2048 -validity 12000 -storepass kroot-msaeed -keypass kroot-msaeed -dname "CN=M Saeed"
apksigner sign --ks key.jks --ks-pass pass:kroot-msaeed --out ${OUT:-../kroot-net.apk} obj/a.apk
