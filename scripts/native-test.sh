#!/usr/bin/env bash
# Compiles and runs the host-side tests for our UxPlay patches.
# Applies all patches to a temporary copy of UxPlay's lib/ so the submodule is untouched.
set -euo pipefail
cd "$(dirname "$0")/.."
UX=app/src/main/cpp/third_party/UxPlay
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
git -C "$UX" archive HEAD lib | tar -x -C "$TMP"
for p in app/src/main/cpp/patches/UxPlay/*.patch; do
  (cd "$TMP" && git apply --unidiff-zero "$OLDPWD/$p")
done
for t in tests/native/test_*.c; do
  cc -std=c99 -Wall -Werror -I"$TMP/lib" "$t" -o "$TMP/test"
  "$TMP/test"
done
