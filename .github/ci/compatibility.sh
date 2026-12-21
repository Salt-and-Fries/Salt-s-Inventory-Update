#!/usr/bin/env bash
set -euo pipefail
# The 26.3 NeoForge project has no loader-specific JUnit sources. Its check task
# runs test, testCuriosLayout and verifyAe2NativeSymbols against real dependencies.
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.java.home="$JAVA_HOME" \
  :compatibility:26.3:fabric:test :compatibility:26.3:neoforge:check
python .github/ci/junit-summary.py
