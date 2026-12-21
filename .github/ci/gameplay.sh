#!/usr/bin/env bash
set -euo pipefail
# Read the caller's profile as data. Only a case from the checked-in catalog can run.
profile=$(jq -er '.inputs.profile | select(type == "string" and length > 0)' "$GITHUB_EVENT_PATH")
mode=--source
if [[ "$SUITE" == packaged ]]; then mode=--stage-dist; fi
export GRADLE_OPTS="${GRADLE_OPTS:-} -Dorg.gradle.workers.max=2"
display=(bash .github/ci/with-display.sh)
if [[ $SUITE == packaged && $profile == *:server-* ]]; then display=(); fi
# Keep evidence out of the source fingerprint. shared-ci redacts the logs before uploading.
trap 'python .github/ci/collect-gameplay.py' EXIT
# Leave time to collect diagnostics even if Gradle stalls before the harness starts.
timeout --kill-after=45s 30m "${display[@]}" python qa/focused.py "--case=$profile" "$mode" --run
