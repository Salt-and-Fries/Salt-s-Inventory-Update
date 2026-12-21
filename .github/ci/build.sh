#!/usr/bin/env bash
set -euo pipefail
./gradlew --no-daemon --max-workers=2 build :check
python .github/ci/junit-summary.py
python -m unittest discover -s functional-tests/release-archive -p test_metadata.py
mkdir -p build/ci-reports
python functional-tests/project-everything-regression/verify_release.py --verify-consumers --output build/ci-reports/integrity.json
report_id="ci-$GITHUB_RUN_ID-$GITHUB_RUN_ATTEMPT"
python tools/audit-release-metadata.py --id "$report_id" --integrity build/ci-reports/integrity.json
cp "output/release-readiness/metadata-$report_id.json" build/ci-reports/metadata.json
