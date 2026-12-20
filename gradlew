#!/usr/bin/env sh
# KEZRO bootstrap for the pinned Gradle distribution.
# It downloads the official Gradle ZIP once and validates its SHA-256.
set -eu

GRADLE_VERSION='9.2.1'
GRADLE_SHA256='72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f'
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
CACHE_DIR="$GRADLE_USER_HOME/wrapper/dists/kezro-gradle-$GRADLE_VERSION"
GRADLE_HOME="$CACHE_DIR/gradle-$GRADLE_VERSION"
ZIP_FILE="$CACHE_DIR/gradle-$GRADLE_VERSION-bin.zip"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    mkdir -p "$CACHE_DIR"

    if [ ! -f "$ZIP_FILE" ]; then
        URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
        if command -v curl >/dev/null 2>&1; then
            curl --fail --location --retry 3 "$URL" --output "$ZIP_FILE"
        elif command -v wget >/dev/null 2>&1; then
            wget --tries=3 "$URL" --output-document="$ZIP_FILE"
        else
            echo 'KEZRO: install curl or wget to download Gradle.' >&2
            exit 1
        fi
    fi

    if command -v sha256sum >/dev/null 2>&1; then
        ACTUAL_SHA256=$(sha256sum "$ZIP_FILE" | awk '{print $1}')
    elif command -v shasum >/dev/null 2>&1; then
        ACTUAL_SHA256=$(shasum -a 256 "$ZIP_FILE" | awk '{print $1}')
    else
        echo 'KEZRO: sha256sum or shasum is required to verify Gradle.' >&2
        exit 1
    fi

    if [ "$ACTUAL_SHA256" != "$GRADLE_SHA256" ]; then
        rm -f "$ZIP_FILE"
        echo 'KEZRO: Gradle distribution SHA-256 verification failed.' >&2
        exit 1
    fi

    if command -v unzip >/dev/null 2>&1; then
        unzip -q -o "$ZIP_FILE" -d "$CACHE_DIR"
    elif command -v python3 >/dev/null 2>&1; then
        python3 -c 'import sys, zipfile; zipfile.ZipFile(sys.argv[1]).extractall(sys.argv[2])' "$ZIP_FILE" "$CACHE_DIR"
    else
        echo 'KEZRO: install unzip or Python 3 to extract Gradle.' >&2
        exit 1
    fi
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
