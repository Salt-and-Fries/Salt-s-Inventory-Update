#!/usr/bin/env bash
set -euo pipefail
python -B -m unittest discover -s qa
python tools/generate-api-reference.py --check
pwsh -NoProfile -File functional-tests/scripts/Test-SourceFeatureParity.ps1
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.java.home="$JAVA_HOME" :26.3:fabric:test :26.3:fabric:jar :26.3:neoforge:jar
python .github/ci/junit-summary.py
