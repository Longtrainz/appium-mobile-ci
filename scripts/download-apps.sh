#!/usr/bin/env bash
# Downloads the Sauce Labs My Demo App builds into apps/ (not committed to git: binaries do not belong there).
#   Android: the .apk for the emulator
#   iOS:     the simulator build (.app inside a zip). The .ipa assets are for real iPhones only.
set -euo pipefail

VERSION="2.3.0"
ANDROID_URL="https://github.com/saucelabs/my-demo-app-android/releases/download/${VERSION}/mda-${VERSION}-27.apk"
IOS_URL="https://github.com/saucelabs/my-demo-app-ios/releases/download/${VERSION}/SauceLabs-Demo-App.Simulator.zip"

cd "$(dirname "$0")/.."
mkdir -p apps/android apps/ios

if [[ "${1:-all}" != "ios" ]]; then
  echo "Android: ${ANDROID_URL}"
  curl -fL --progress-bar "$ANDROID_URL" -o "apps/android/mda-${VERSION}-27.apk"
fi

if [[ "${1:-all}" != "android" ]]; then
  echo "iOS: ${IOS_URL}"
  tmp="$(mktemp -d)"
  curl -fL --progress-bar "$IOS_URL" -o "$tmp/app.zip"
  unzip -q "$tmp/app.zip" -d "$tmp/unzipped"
  # The zip contains Payload/My Demo App.app
  rm -rf "apps/ios/My Demo App.app"
  mv "$tmp/unzipped/Payload/My Demo App.app" "apps/ios/"
  rm -rf "$tmp"
fi

ls -la apps/android apps/ios
