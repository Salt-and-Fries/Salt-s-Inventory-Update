#!/usr/bin/env bash
set -euo pipefail
target=$(jq -er '.inputs.profile | select(type == "string" and length > 0)' "$GITHUB_EVENT_PATH")
[[ $target =~ ^[0-9.]+:(fabric|forge|neoforge)$ ]] || exit 2
export GRADLE_OPTS="${GRADLE_OPTS:-} -Dorg.gradle.workers.max=2"
bash .github/ci/with-display.sh pwsh -NoProfile -File functional-tests/scripts/Run-FunctionalMatrix.ps1 -Target "$target" -Runtime -TimeoutSeconds 900 -ResultsDir build/ci-reports/startup
