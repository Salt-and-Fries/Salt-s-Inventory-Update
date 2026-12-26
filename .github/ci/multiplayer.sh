#!/usr/bin/env bash
# Exact production JARs. Only the isolated clients carry a test driver.
set -euo pipefail
mode=${1:-multiplayer}
case "$mode" in
    multiplayer)          prepare=prepare.py; run=run.py; args=() ;;
    fly)                  prepare=prepare.py; run=run.py; args=(--fly) ;;
    lootr)                prepare=prepare.py; run=run.py; args=(--lootr) ;;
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
        jq --arg mode "$mode" '{status,minecraft,loader,mode:$mode,checks,started,finished,observer_sha256,qa_inputs,
            subjects:[.subjects[]|{profile,family,filename,sha256}]}' "$folder/manifest.json" > "$reports/results.json"
    fi
    # Only bounded tails of launcher logs are passed to shared-ci's sanitizer.
    for log in "$folder"/*.log "$folder"/*/launch.log; do
        [[ -f "$log" ]] || continue
        name=${log#"$folder"/}
        tail -c 150000 "$log" > "$reports/${name//\//-}"
    done
}
trap collect EXIT
python -m pip install --disable-pip-version-check --quiet 'nbtlib==2.0.4'
python -m unittest discover -v -s "$suite" -p 'test_*.py'
./gradlew --no-daemon --max-workers=2 -I "$suite/multiplayer.init.gradle" :26.3:fabric:prepareMultiplayerRuntime
python "$suite/$prepare" --run "$id" "${args[@]}"
# Bound Mesa's CPU use while both clients share the same hosted runner.
export LP_NUM_THREADS=2
timeout --kill-after=30s 14m bash .github/ci/with-display.sh python "$suite/$run" --run "$id"
jq -e --arg mode "$mode" '
  def has_case($name): any(.checks[]; .name == $name);
  .status == "passed" and .minecraft == "26.3" and .loader == "fabric"
  and (.mode // "multiplayer") == $mode
  and (.checks | length) > 0 and all(.checks[]; .passed == true)
  and (if $mode == "multiplayer" then
    has_case("two-real-separate-clients-share-one-dedicated-server")
    and has_case("remote-input-uses-real-delayed-channel")
    and has_case("concurrent-withdrawal-has-one-winner-and-no-duplicated-cursor")
    and has_case("disconnect-settles-the-carried-stack-once-through-the-native-drop-rule")
    and has_case("respawn-discards-old-window-and-cursor")
    and has_case("roundtrip-conserves-both-players-and-shared-storage")
    and has_case("recipe-preview-borrows-four-real-planks-from-peer-visible-stock")
    and has_case("cancelled-preview-returns-all-planks-to-the-live-source")
    and has_case("repeated-preview-borrows-only-once")
    and has_case("lost-barrel-access-interrupts-preview-and-settles-borrowed-items-once")
    and has_case("remaining-viewer-can-withdraw-after-peer-access-loss")
  elif $mode == "lootr" then
    has_case("two-real-separate-clients-share-one-dedicated-server")
    and has_case("lootr-two-real-personal-menus")
    and has_case("lootr-first-withdrawal-preserves-peer")
    and has_case("lootr-peer-withdrawal-preserves-first")
    and has_case("lootr-both-personal-inventories-persist")
    and has_case("lootr-zero-openers-after-both-close")
    and has_case("lootr-two-authoritative-player-stacks")
  elif $mode == "fly" then
    has_case("two-real-separate-clients-share-one-dedicated-server")
    and has_case("fly-both-clients-open-the-publisher-toolbox")
    and has_case("fly-peer-sees-deposit-after-reopen")
    and has_case("fly-competing-pickup-returns-five-ingots-once")
    and has_case("fly-dedicated-cannon-updates-only-the-addressed-block")
  else
    has_case("missing-peer-module-preserves-the-native-container-and-input")
    and has_case("native-close-and-reopen-keep-fallback-without-loss")
  end)
' "$folder/manifest.json" >/dev/null
