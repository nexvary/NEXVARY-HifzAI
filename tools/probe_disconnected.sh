#!/usr/bin/env bash
# Only for a dedicated, already disconnected test emulator with both test APKs.
set -euo pipefail
: "${ANDROID_SERIAL:?Select a disposable emulator}"
[[ "$ANDROID_SERIAL" == emulator-* ]]
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
pkg=com.nexvary.hifzai
check_offline() {
  [[ "$(adb shell settings get global airplane_mode_on | tr -d '\r')" == 1 ]]
  adb shell dumpsys connectivity | grep -F 'Active default network: none'
}
check_offline
adb shell pm grant "$pkg" android.permission.RECORD_AUDIO
adb shell dumpsys package "$pkg" | grep -F 'android.permission.RECORD_AUDIO: granted=true'
adb shell pm revoke "$pkg" android.permission.RECORD_AUDIO
mkdir -p build/disconnected
tests="$pkg.OfflineProbeTest#deniedMicrophoneFailsBeforeCapture,$pkg.RecitationPlaybackServiceTest#finiteRangeCompletionStopsServiceAndReleasesNotification"
adb shell am instrument -w -e revoked yes -e class "$tests" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee build/disconnected/result.txt
grep -Eq '^OK \(2 tests\)' build/disconnected/result.txt
check_offline
