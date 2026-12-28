#!/usr/bin/env bash
set -euo pipefail
profile=$(jq -r '.inputs.profile // ""' "$GITHUB_EVENT_PATH")
if [[ $profile == jei-ingredients-1 || $profile == jei-ingredients-26 ]]; then
  # Keep each Gradle workspace to three Minecraft versions on the hosted runner.
  if [[ $profile == jei-ingredients-1 ]]; then
    targets=(1.20.1:{forge,fabric} {1.21.1,1.21.11}:{neoforge,fabric})
  else
    targets=({26.1.2,26.2,26.3}:{neoforge,fabric})
  fi
  args=()
  for target in "${targets[@]}"; do
    args+=(":compatibility:$target:test" --tests '*JeiIngredientsTest')
  done
  ./gradlew --no-daemon --max-workers=2 --continue "${args[@]}"
  python .github/ci/junit-summary.py
  exit 0
fi
if [[ $profile == ftb-sidebar ]]; then
  # Exercise the shared geometry and compile each native widget/input bridge.
  ./gradlew --no-daemon --max-workers=2 --continue \
    :compatibility:1.20.1:fabric:test --tests '*FtbSidebarTest' \
    :compatibility:1.20.1:forge:classes \
    :compatibility:{1.21.1,1.21.11,26.1.2}:{fabric,neoforge}:classes \
    :26.2:fabric:classes :26.3:fabric:classes
  python .github/ci/junit-summary.py
  exit 0
fi
if [[ $profile == neural ]]; then
  ./gradlew --no-daemon --max-workers=2 --continue \
    :compatibility:1.20.1:forge:test --tests '*NeuralWindowTest' \
    :compatibility:1.21.1:neoforge:test --tests '*NeuralWindowTest' \
    :compatibility:26.1.2:neoforge:test --tests '*NeuralWindowTest' --tests '*NeuralTextTest'
  python .github/ci/junit-summary.py
  exit 0
fi
if [[ $profile == refined-storage ]]; then
  args=(':compatibility:1.20.1:forge:test' --tests '*RefinedClassicTest')
  for target in {1.21.1,26.1.2}:{fabric,neoforge}; do
    args+=(":compatibility:$target:test" --tests '*Refined*Test')
  done
  ./gradlew --no-daemon --max-workers=2 --continue "${args[@]}"
  python .github/ci/junit-summary.py
  exit 0
fi
if [[ $profile == sophisticated-tank ]]; then
  args=(':compatibility:1.21.11:neoforge:test' --tests '*SophisticatedMobile*Test' --tests '*SophisticatedBackpack*Test' --tests '*SophisticatedDecoration*Test')
  for target in 1.20.1:fabric 1.21.1:fabric; do
    args+=(":compatibility:$target:test" --tests '*SophisticatedBackpack*Test' --tests '*SophisticatedDecoration*Test')
  done
  for target in 1.20.1:forge 1.21.1:neoforge 26.1.2:neoforge 26.2:neoforge 26.3:neoforge; do
    args+=(":compatibility:$target:test" --tests '*SophisticatedTank*Test' --tests '*SophisticatedMobile*Test' --tests '*SophisticatedBackpack*Test' --tests '*SophisticatedDecoration*Test')
  done
  ./gradlew --no-daemon --max-workers=2 --continue "${args[@]}"
  python .github/ci/junit-summary.py
  exit 0
fi
# Run test, testCuriosLayout and verifyAe2NativeSymbols against real dependencies.
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.java.home="$JAVA_HOME" \
  :compatibility:26.3:fabric:test :compatibility:26.3:neoforge:check
python .github/ci/junit-summary.py
