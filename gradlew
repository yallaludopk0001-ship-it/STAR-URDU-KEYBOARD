#!/bin/sh

APP_HOME=$(cd "${0%/*}" && pwd)

if [ -z "$JAVA_HOME" ]; then
    JAVACMD=java
else
    JAVACMD="$JAVA_HOME/bin/java"
fi

GRADLE_VERSION=8.9
GRADLE_DIR="$HOME/.gradle/wrapper/dists/gradle-$GRADLE_VERSION-bin"

mkdir -p "$GRADLE_DIR"

if [ ! -d "$GRADLE_DIR/gradle-$GRADLE_VERSION" ]; then
    cd "$GRADLE_DIR" || exit 1

    curl -L -o gradle.zip \
      "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"

    unzip -q gradle.zip
    rm gradle.zip
fi

cd "$APP_HOME" || exit 1
exec "$GRADLE_DIR/gradle-$GRADLE_VERSION/bin/gradle" "$@"
