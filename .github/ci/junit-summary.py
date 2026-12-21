"""Publish aggregate counts independently of redaction of individual JUnit rows."""
import json
import os
from pathlib import Path
from xml.etree import ElementTree

counts = dict(tests=0, skipped=0, failures=0, errors=0)
for path in Path('.').glob('**/build/test-results/test/TEST-*.xml'):
    suite = ElementTree.parse(path).getroot()
    for attr in counts:
        counts[attr] += int(suite.attrib[attr])

executed = counts['tests'] - counts['skipped']
summary = (f"JUnit executed {executed} cases with {counts['failures']} failures, "
           f"{counts['errors']} errors and {counts['skipped']} skips.")
print(summary)
out = Path('build/ci-reports')
out.mkdir(parents=True, exist_ok=True)
(out / 'junit-counts.json').write_text(json.dumps(counts) + '\n')
with open(os.environ['GITHUB_STEP_SUMMARY'], 'a') as report:
    print(summary, file=report)
if not executed or counts['failures'] or counts['errors']:
    raise SystemExit('Expected a successful JUnit run with executed tests')
