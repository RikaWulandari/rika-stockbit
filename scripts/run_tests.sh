#!/bin/bash
# rika-stockbit | macOS test runner
# Usage: ./scripts/run_tests.sh [api|web|android|all]

set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MODE="${1:-api}"
APK_URL="https://github.com/saucelabs/my-demo-app-android/releases/download/2.2.0/mda-2.2.0-25.apk"
APK_DEST="$ROOT/src/test/resources/apps/mda-2.2.0-25.apk"

echo ""
echo "╔════════════════════════════════╗"
echo "║   rika-stockbit test runner    ║"
echo "║   mode: $MODE                  "
echo "╚════════════════════════════════╝"

need() { command -v "$1" &>/dev/null || { echo "❌ Missing: $1"; exit 1; }; }

fetch_apk() {
    [ -f "$APK_DEST" ] && { echo "APK already present."; return; }
    mkdir -p "$(dirname "$APK_DEST")"
    echo "Downloading APK..."
    curl -L -o "$APK_DEST" "$APK_URL"
    echo "APK saved."
}

boot_emulator() {
    need emulator; need adb
    AVDS=$(emulator -list-avds)
    [ -z "$AVDS" ] && { echo "No AVD found — create one in Android Studio."; exit 1; }
    AVD=$(echo "$AVDS" | head -1)
    LIVE=$(adb devices | grep -c "emulator.*device" || true)
    if [ "$LIVE" -gt 0 ]; then
        echo "Emulator already running."
    else
        echo "Booting AVD: $AVD"
        emulator -avd "$AVD" -no-snapshot-load &
        adb wait-for-device
        until adb shell getprop sys.boot_completed 2>/dev/null | grep -q "1"; do
            echo "  still booting..."; sleep 5
        done
        echo "Emulator ready."
    fi
}

start_appium() {
    need appium
    pgrep -f appium &>/dev/null && { echo "Appium already running."; return; }
    echo "Starting Appium on :4723..."
    appium --address 127.0.0.1 --port 4723 &
    sleep 3
    echo "Appium started."
}

run() {
    cd "$ROOT"
    echo "Running: $1"
    mvn test -Dcucumber.filter.tags="$1" -Dsurefire.failIfNoSpecifiedTests=false
}

need java; need mvn

case "$MODE" in
    api)     run "@api" ;;
    web)     run "@web" ;;
    android) fetch_apk; boot_emulator; start_appium; run "@android" ;;
    all)     fetch_apk; boot_emulator; start_appium; run "@api or @web or @android" ;;
    *)       echo "Usage: $0 [api|web|android|all]"; exit 1 ;;
esac

echo ""
echo "Reports → target/cucumber-reports/"
