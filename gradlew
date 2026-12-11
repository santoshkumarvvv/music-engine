#!/usr/bin/env bash
set -e
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
GRADLE_VER="8.14.3"
GRADLE_DIR="$DIR/.gradle-dist/gradle-$GRADLE_VER"

if [ ! -x "$GRADLE_DIR/bin/gradle" ]; then
  mkdir -p "$DIR/.gradle-dist"
  curl -sSL "https://services.gradle.org/distributions/gradle-${GRADLE_VER}-bin.zip" -o "$DIR/.gradle-dist/gradle.zip"
  unzip -q -o "$DIR/.gradle-dist/gradle.zip" -d "$DIR/.gradle-dist"
  rm -f "$DIR/.gradle-dist/gradle.zip"
fi

exec "$GRADLE_DIR/bin/gradle" "$@"
