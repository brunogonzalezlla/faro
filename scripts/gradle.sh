#!/usr/bin/env bash
# Runs Gradle with the local toolchain (no system JDK/SDK needed).
set -euo pipefail
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android}"
JAVA_HOME="${JAVA_HOME_FARO:-$(ls -d "$HOME"/Android/jdk/jdk-21* 2>/dev/null | head -1)}"
export JAVA_HOME PATH="$JAVA_HOME/bin:$PATH"
cd "$(dirname "$0")/.."
exec ./gradlew --no-daemon \
  -Dorg.gradle.java.installations.paths="$JAVA_HOME" \
  -Dorg.gradle.java.installations.auto-detect=false "$@"
