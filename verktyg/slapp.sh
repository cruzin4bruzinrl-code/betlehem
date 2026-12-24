#!/bin/bash
# Lägger ut spelet i ut/. Höj VER i kalla/index.html först. Skicka --app när även APK:n är ombyggd.
set -e; cd "$(dirname "$0")/.."
V=$(grep -oP 'const VER=\K\d+' kalla/index.html); A=$(grep -oP 'versionCode="\K\d+' app/AndroidManifest.xml)
cp /home/claude/apk/assets/index.html ut/spel-$V.html
grep -q "const VER=$V;" ut/spel-$V.html
[ "$1" = --app ] && cp "/home/claude/Vagen till Betlehem.apk" ut/Vagen-till-Betlehem.apk
printf '{"spel":%s,"fil":"spel-%s.html","sha256":"%s","app":%s,"apk":"Vagen-till-Betlehem.apk"}\n' $V $V $(sha256sum ut/spel-$V.html | cut -d' ' -f1) $A > ut/version.json
cat ut/version.json
