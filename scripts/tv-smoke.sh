#!/usr/bin/env bash
# Installs a build on the TV, launches it and checks it advertises itself without crashing.
# Usage: scripts/tv-smoke.sh [apk]   env: TV=<tv-ip>:5555 (required), PKG, ADB
set -euo pipefail
cd "$(dirname "$0")/.."
ADB="${ADB:-$HOME/Android/platform-tools/adb}"
TV="${TV:?set TV to the TV address, e.g. TV=192.168.1.50:5555}"
APK="${1:-app/build/outputs/apk/debug/app-debug.apk}"
PKG="${PKG:-$(sed -n 's/.*applicationId *= *"\(.*\)".*/\1/p' app/build.gradle.kts | head -1)}"
a() { "$ADB" -s "$TV" "$@"; }

"$ADB" connect "$TV" >/dev/null
a install -r "$APK" >/dev/null
a shell am force-stop "$PKG"
a logcat -c
a shell monkey -p "$PKG" -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null 2>&1

for _ in $(seq 1 20); do
  sleep 1
  pid="$(a shell pidof "$PKG" | tr -d '\r' || true)"
  [ -n "$pid" ] || continue
  log="$(a logcat -d)"
  if grep -E "\(\s*$pid\)|\b$pid\b" <<<"$log" | grep -qE "FATAL|Fatal signal"; then
    echo "SMOKE FAIL: crash"; grep -E "FATAL|Fatal signal" <<<"$log" | tail -5; exit 1
  fi
  if grep -q "_airplay._tcp registered" <<<"$log" && grep -q "_raop._tcp registered" <<<"$log"; then
    grep "_airplay._tcp registered" <<<"$log" | tail -1
    echo "SMOKE OK ($PKG pid $pid)"; exit 0
  fi
done
echo "SMOKE FAIL: not advertised within 20 s"; exit 1
