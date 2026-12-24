set -e
cd /home/claude/apk; S=/home/claude/sdk; B=$(dirname $(find $S -name aapt2 | head -1)); J=$(find $S -name android.jar | head -1)
rm -rf out; mkdir -p out/c
$B/aapt2 compile --dir res -o out/r.zip
$B/aapt2 link -o out/u.apk -I $J --manifest AndroidManifest.xml -A assets out/r.zip
javac --release 11 -cp $J -d out/c $(find src -name '*.java')
$B/d8 --release --min-api 28 --lib $J --output out $(find out/c -name '*.class')
(cd out && zip -q u.apk classes.dex)
$B/zipalign -f 4 out/u.apk out/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass "$NYCKEL_LOSEN" -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Rob
$B/apksigner sign --ks key.jks --ks-pass pass:$NYCKEL_LOSEN --out "/home/claude/Vagen till Betlehem.apk" out/a.apk
$B/apksigner verify --print-certs -v "/home/claude/Vagen till Betlehem.apk" | head -6
$B/aapt2 dump badging "/home/claude/Vagen till Betlehem.apk" | head -8
