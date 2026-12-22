#!/usr/bin/env bash
set -euo pipefail
profile=$(jq -er '.inputs.profile | select(type == "string" and length > 0)' "$GITHUB_EVENT_PATH")
mkdir -p build/ci-reports
if [[ $profile =~ ^(qa|tools|functional-tests/[a-z0-9-]+|controlify/versions/26\.3/common/art-source/wheel)/test_[a-zA-Z0-9_]+\.py$ ]]; then
  git ls-files --error-unmatch -- "$profile" >/dev/null
  case "$profile" in
    controlify/*) python -m pip install --only-binary=:all: Pillow==11.3.0 ;;
    functional-tests/*)
      python -m pip install --disable-pip-version-check --only-binary=:all: -r .github/ci/fixture-requirements.txt
      python -B qa/unit_subjects.py "$profile" ;;
  esac
  python -B -m unittest discover -v -s "$(dirname "$profile")" -p "$(basename "$profile")" 2>&1 | tee build/ci-reports/unit.txt
  grep -Eq '^Ran [1-9][0-9]* tests? in ' build/ci-reports/unit.txt
elif [[ $profile =~ ^(common|controlify:model|((compatibility|controlify):)?[0-9.]+:(fabric|forge|neoforge)):([A-Za-z0-9_.$]+)$ ]]; then
  module=${BASH_REMATCH[1]}
  selector=${BASH_REMATCH[5]}
  ./gradlew --no-daemon --max-workers=2 ":${module}:test" --tests "*$selector"
  python .github/ci/junit-summary.py
else
  echo "::error::Expected a catalogued test file or module:TestClass[.method]" >&2
  exit 2
fi
