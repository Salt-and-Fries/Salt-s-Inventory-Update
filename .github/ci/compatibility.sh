#!/usr/bin/env bash
set -euo pipefail
if [[ $(jq -r '.inputs.profile // ""' "$GITHUB_EVENT_PATH") == sophisticated-tank ]]; then
  args=()
  for target in 1.20.1:forge 1.21.1:neoforge 26.1.2:neoforge 26.2:neoforge 26.3:neoforge; do
    args+=(":compatibility:$target:test" --tests '*SophisticatedTank*Test')
  done
  ./gradlew --no-daemon --max-workers=2 --continue "${args[@]}"
  python .github/ci/junit-summary.py
  exit 0
fi
# Run test, testCuriosLayout and verifyAe2NativeSymbols against real dependencies.
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.java.home="$JAVA_HOME" \
  :compatibility:26.3:fabric:test :compatibility:26.3:neoforge:check
python .github/ci/junit-summary.py
