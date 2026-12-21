#!/usr/bin/env bash
set -euo pipefail
# Read the caller's profile as data. Only a case from the checked-in catalog can run.
profile=$(jq -er '.inputs.profile | select(type == "string" and length > 0)' "$GITHUB_EVENT_PATH")
mode=--source
if [[ "$SUITE" == packaged ]]; then mode=--stage-dist; fi
export GRADLE_OPTS="${GRADLE_OPTS:-} -Dorg.gradle.workers.max=2"
export ALSOFT_DRIVERS=null
# Keep evidence out of the source fingerprint. shared-ci redacts the logs before uploading.
trap 'python .github/ci/collect-gameplay.py' EXIT
python qa/focused.py "--case=$profile" "$mode" --run
