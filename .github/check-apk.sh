#!/usr/bin/env bash
# Checks that an APK is aligned, asks for no permissions and is smaller than 10 MB.
# Usage: check-apk.sh <file.apk>
set -euo pipefail

apk=$1
tools=$ANDROID_HOME/build-tools/37.0.0

"$tools/zipalign" -c -P 16 4 "$apk"
echo "aligned"

permissions=$("$tools/aapt2" dump permissions "$apk" | grep -c 'uses-permission' || true)
if [ "$permissions" -ne 0 ]; then
    echo "the app asks for permissions" >&2
    exit 1
fi
echo "no permissions"

size=$(stat -c %s "$apk")
echo "$size bytes"
if [ "$size" -ge 10000000 ]; then
    echo "the app is too large" >&2
    exit 1
fi
