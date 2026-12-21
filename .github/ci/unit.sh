#!/usr/bin/env bash
set -euo pipefail
profile=$(jq -er '.inputs.profile | select(type == "string" and length > 0)' "$GITHUB_EVENT_PATH")
mkdir -p build/ci-reports
if [[ $profile =~ ^(qa|tools|functional-tests/[a-z0-9-]+|controlify/versions/26\.3/common/art-source/wheel)/test_[a-zA-Z0-9_]+\.py$ ]]; then
  git ls-files --error-unmatch -- "$profile" >/dev/null
  if [[ $profile == controlify/* ]]; then python -m pip install --only-binary=:all: Pillow==11.3.0; fi
  python -B -m unittest discover -v -s "$(dirname "$profile")" -p "$(basename "$profile")" 2>&1 | tee build/ci-reports/unit.txt
  grep -Eq '^Ran [1-9][0-9]* tests? in ' build/ci-reports/unit.txt
elif [[ $profile =~ ^(common|controlify:model|((compatibility|controlify):)?[0-9.]+:(fabric|forge|neoforge)):([A-Za-z0-9_.$]+)$ ]]; then
  module=${BASH_REMATCH[1]}
  selector=${BASH_REMATCH[5]}
  ./gradlew --no-daemon --max-workers=2 ":${module}:test" --tests "*$selector"
  # A Gradle project with NO-SOURCE can otherwise return success.
  python - <<'PY'
from pathlib import Path
from xml.etree import ElementTree as ET
executed = 0
for path in Path('.').glob('**/build/test-results/test/TEST-*.xml'):
    suite = ET.parse(path).getroot()
    executed += int(suite.attrib['tests']) - int(suite.attrib['skipped'])
if not executed:
    raise SystemExit('No JUnit test executed')
print(f'Executed {executed} JUnit cases')
PY
else
  echo "::error::Expected a catalogued test file or module:TestClass[.method]" >&2
  exit 2
fi
