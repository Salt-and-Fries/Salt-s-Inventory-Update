#!/usr/bin/env bash
# Exact production JARs. Only the isolated clients carry a test driver.
set -euo pipefail
mode=${1:-multiplayer}
case "$mode" in
    multiplayer)          prepare=prepare.py; run=run.py; args=() ;;
    client-only|server-only) prepare=prepare_installation.py; run=run_installation.py; args=(--mode "$mode") ;;
    *) echo "Unsupported multiplayer fixture" >&2; exit 2 ;;
esac

suite=functional-tests/release-multiplayer
id="ci-$GITHUB_RUN_ID-$GITHUB_RUN_ATTEMPT"
folder="output/release-readiness/$id"
reports=build/ci-reports/multiplayer
mkdir -p "$reports"
collect() {
    # Keep input journals, launch arguments and server properties on the runner.
    if [[ -f "$folder/manifest.json" ]]; then
        jq '{status,minecraft,loader,mode,checks,started,finished,observer_sha256,qa_inputs,
            subjects:[.subjects[]|{profile,family,filename,sha256}]}' "$folder/manifest.json" > "$reports/results.json"
    fi
    for log in "$folder"/*.log "$folder"/*/launch.log; do
        [[ -f "$log" ]] || continue
        name=${log#"$folder"/}
        tail -c 150000 "$log" > "$reports/${name//\//-}"
    done
}
trap collect EXIT
python -m pip install --disable-pip-version-check --quiet 'nbtlib==2.0.4'
python -m unittest discover -s "$suite" -p test_native_ledger.py
./gradlew --no-daemon --max-workers=2 -I "$suite/multiplayer.init.gradle" :26.3:fabric:prepareMultiplayerRuntime
python "$suite/$prepare" --run "$id" "${args[@]}"
# Bound Mesa's CPU use while both clients share the same hosted runner.
export LP_NUM_THREADS=2
timeout --kill-after=30s 14m bash .github/ci/with-display.sh python "$suite/$run" --run "$id"
jq -e '.status=="passed" and (.checks|length)>0 and all(.checks[]; .passed)' "$folder/manifest.json" >/dev/null
