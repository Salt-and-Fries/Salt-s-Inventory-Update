#!/usr/bin/env bash
set -euo pipefail
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.java.home="$JAVA_HOME" :compatibility:26.3:fabric:test :compatibility:26.3:neoforge:test
