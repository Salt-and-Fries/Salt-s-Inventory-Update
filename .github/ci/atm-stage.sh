#!/usr/bin/env bash
# Keep the third-party pack and its configuration off the evidence artifact.
set -euo pipefail
case "$1" in
  atm10) jars=494 ;;
  atm11) jars=317 ;;
  *) exit 2 ;;
esac
dir="$RUNNER_TEMP/$1"
mkdir -p build/ci-reports
trap 'if [[ -f "$dir/staging.json" ]]; then cp "$dir/staging.json" "build/ci-reports/$1-staging.json"; fi' EXIT
timeout --kill-after=15s 28m python -B -m qa.atm.pack "$1" --game-dir "$dir/game" --report "$dir/staging.json"
jq -e --arg sha "$GITHUB_SHA" --arg pack "$1" --argjson jars "$jars" '
    .status == "staged" and .pack == $pack and .sha == $sha and .counts.mods == $jars
    and .observedModules == null and .overrideFiles > 0
' "$dir/staging.json" >/dev/null
