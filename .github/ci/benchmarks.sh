#!/usr/bin/env bash
set -euo pipefail
./gradlew --no-daemon --max-workers=2 :common:classes :1.20.1:fabric:classes :compatibility:1.20.1:fabric:classes :controlify:model:classes
mkdir -p build/ci-reports
python tools/benchmarks/run.py | tee build/ci-reports/benchmarks.txt
