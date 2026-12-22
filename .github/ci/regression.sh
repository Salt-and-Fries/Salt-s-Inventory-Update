#!/usr/bin/env bash
set -euo pipefail

# These fixture tests run against checked-in code and synthetic observations.
# Keep historical release archives and Minecraft launches out of this suite.
python -m pip install --disable-pip-version-check --only-binary=:all: -r .github/ci/fixture-requirements.txt
mkdir -p build/ci-reports
fixture_tests() {
  local folder=$1
  local report="build/ci-reports/${folder##*/}.txt"
  shift
  (cd "$folder" && python -B -m unittest -v "$@") 2>&1 | tee "$report"
  if ! grep -Eq '^Ran [1-9][0-9]* tests? in ' "$report" || ! grep -qx 'OK' "$report"; then
    echo "::error::Expected executed tests without skips in $folder" >&2
    exit 1
  fi
  printf '%s — %s\n' "$folder" "$(grep '^Ran ' "$report")" >> "$GITHUB_STEP_SUMMARY"
}

fixture_tests functional-tests/project-everything-regression \
  test_terminal_packet_context test_inventory_ledger test_single_clicks test_input_adapter \
  test_native_input_geometry test_entry_coordinates test_settings_transitions
fixture_tests functional-tests/release-archive \
  test_travelers_cursor_transition test_hud_authoritative_observation \
  test_controller_frame_observation test_upstream_dependency_declarations
data_tests=(functional-tests/release-specialized/test_*_data.py)
fixture_tests functional-tests/release-specialized "${data_tests[@]##*/}" \
  test_chipped_ledger test_create_codec_1211 test_mi_storage_controls
fixture_tests controlify/versions/26.3/common/art-source/wheel test_export_wheel_assets

./gradlew --no-daemon --max-workers=2 :common:test :controlify:model:test \
  :verifyCompatibilityCoverageTests :verifyAe2InstructionMerge :verifyControlifyReleaseVersions \
  :1.20.1:fabric:test --tests '*ResilienceTest' --tests '*SlotRollbackTest' --tests '*DesktopItemSourceLocksTest' --tests '*InstructionsPageTest' --tests '*RecipeTransferTest' --tests '*CreativeTabLayoutTest' --tests '*CreativeCatalogTest' \
  :26.3:fabric:test --tests '*ResilienceTest' --tests '*SlotRollbackTest' --tests '*DesktopItemSourceLocksTest' --tests '*InstructionsPageTest' --tests '*RecipeTransferTest' --tests '*CreativeTabLayoutTest' --tests '*CreativeCatalogTest' --tests '*DesktopPayloadCodecsTest'
python .github/ci/junit-summary.py
