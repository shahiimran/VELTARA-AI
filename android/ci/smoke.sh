#!/usr/bin/env bash
# Runs on the CI emulator. `am instrument` exits 0 even when tests fail, so check its output.
set -eu
./gradlew --no-daemon :app:installDebug :app:installDebugAndroidTest
adb shell am instrument -w com.veltara.app.test/androidx.test.runner.AndroidJUnitRunner | tee instrument.log
mkdir -p screenshots
adb pull /sdcard/Android/data/com.veltara.app/files/screenshots/. screenshots/ || true
grep -q '^OK (' instrument.log
