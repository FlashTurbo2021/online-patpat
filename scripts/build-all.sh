#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${JAVA21_HOME:=/usr/lib/jvm/java-21-openjdk}"
: "${JAVA25_HOME:=/usr/lib/jvm/java-25-openjdk}"
python3 scripts/fetch-dependencies.py
JAVA_HOME="$JAVA21_HOME" ./gradlew --no-daemon build
for version in 26.1 26.1.1 26.1.2 26.2 26.3 26.4 26.4.1; do
    JAVA_HOME="$JAVA25_HOME" ./versions/gradlew --no-daemon -p "versions/$version" build
done
python3 scripts/build-backports.py
python3 scripts/package-builds.py
