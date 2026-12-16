#!/usr/bin/env bash
# Starts the Appium server for the tests and writes its log to target/appium.log.
# chromedriver_autodownload: for Chrome tests and WebViews on Android Appium downloads the Chromedriver
# that matches the Chrome version on the emulator. It is an "insecure" feature, so it is enabled explicitly.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p target

# The Android driver needs the SDK (adb, emulator) and Java (to sign and install its helper apps).
# Taken from the environment if set (~/.zshrc, CI), otherwise the default locations on a Mac.
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
if [[ "${PLATFORM:-both}" != ios && ! -x "$ANDROID_HOME/platform-tools/adb" ]]; then
  echo "Android SDK not found in $ANDROID_HOME — install it in Android Studio or set ANDROID_HOME" >&2
  exit 1
fi
echo "ANDROID_HOME=$ANDROID_HOME"
echo "JAVA_HOME=$JAVA_HOME"
exec appium --address 127.0.0.1 --port 4723 \
  --allow-insecure=uiautomator2:chromedriver_autodownload \
  --log target/appium.log --log-timestamp "$@"
