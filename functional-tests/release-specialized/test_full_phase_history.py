"""Focused archival reader tests. Original gameplay is never re-executed."""
from pathlib import Path
import hashlib
import importlib.util
import json
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
from focused_release_evidence_fixtures import ReleaseFixtureCase
import focused_release_evidence_full_phase_history as h

spec = importlib.util.spec_from_file_location('full_history_test_plan', ROOT / 'tools/run-full-validation.py')
full = importlib.util.module_from_spec(spec)
spec.loader.exec_module(full)

CAMPAIGN = 'readiness-final-20261106'
PHASES = {
    '1.20.1:fabric:complete-core': 'core',
    '1.20.1:fabric:toms': 'compatibility',
    'all:controller': 'controller',
    '1.20.1:fabric:ae2-atlas': 'ae2-atlas',
    '1.21.1:neoforge:ae2-atlas': 'ae2-atlas',
}


class FullPhaseHistoryTest(ReleaseFixtureCase):
    @classmethod
    def setUpClass(cls):
        # The original manifest is CRLF. Restore its exact serialized bytes
        # even in an LF checkout before accepting the historical checksums.
        fixtures = Path(__file__).with_name('fixtures')
        raw = (fixtures / 'full-phase-history.json').read_text(encoding='utf-8').replace('\n', '\r\n').encode()
        assert hashlib.sha256(raw).hexdigest() == h.HISTORY['sha256']
        if cls.full_archive:
            cls.index = h.history(str(ROOT))
        else:
            cls.index = json.loads(raw)
            h.validate_history(cls.index)
        cls.cases = json.loads((fixtures / 'full-phase-cases.json').read_text())

    def recorded_attempt(self, key):
        record = self.cases[key]
        entry = record['attempt']
        inputs = self.index['base_inputs'] | entry['extra_inputs']
        return record['case'], dict(entry, qa_inputs=inputs)

    def test_actual_ordinary_and_all_three_derivation_families(self):
        self.assertEqual(PHASES.keys(), self.cases.keys())
        for key, phase in PHASES.items():
            with self.subTest(case=key):
                case, entry = self.recorded_attempt(key)
                expected = next(v for v in full.plan(phase, CAMPAIGN) if v['key'] == key)
                canonical = dict(case)
                if 'qa_derivation' in canonical:
                    canonical['script'] = canonical.pop('qa_derivation')['base_script']
                self.assertEqual(expected, canonical)
                archive = h.phase_source_identity(self.index, case, entry)
                if self.full_archive:
                    path = ROOT / 'build/full-validation-20261023' / CAMPAIGN / phase / 'results.json'
                    original = next(v for v in json.loads(path.read_text())['cases'] if v['key'] == key)
                    attempt = original['attempts'][-1]
                    self.assertEqual(case, {k: original[k] for k in case})
                    self.assertEqual(entry['run_id'], attempt['run_id'])
                    self.assertEqual(entry['qa_inputs'], attempt['qa_inputs'])
                    trace = h.verify_phase(ROOT, original, attempt, full)
                    self.assertEqual(archive, trace['original_qa_source_archive'])

    def test_mixed_launchers_manifests_and_archives_rejected(self):
        for key in PHASES:
            case, entry = self.recorded_attempt(key)
            extra_input = entry['qa_inputs'] | {'unknown': '0' * 64}
            other_archive = dict(entry['qa_source_archive'], file='unrelated.zip')
            with self.subTest(case=key, change='extra input'), self.assertRaises(AssertionError):
                h.phase_source_identity(self.index, case, dict(entry, qa_inputs=extra_input))
            with self.subTest(case=key, change='archive path'), self.assertRaises(AssertionError):
                h.phase_source_identity(self.index, case, dict(entry, qa_source_archive=other_archive))
            with self.subTest(case=key, change='key'), self.assertRaises(AssertionError):
                h.phase_source_identity(self.index, dict(case, key='all:startup'), entry)
            if 'qa_derivation' in case:
                declaration = case['qa_derivation']
                other_kind = h.legacy.KIND if key == 'all:controller' else h.controller.KIND
                wrong_manifest = dict(declaration['manifest'], sha256='0' * 64)
                for field, value in [('kind', other_kind), ('manifest', wrong_manifest),
                                     ('base_script', 'functional-tests/scripts/Run-FunctionalMatrix.ps1')]:
                    mutated = dict(case, qa_derivation=declaration | {field: value})
                    with self.subTest(case=key, change=field), self.assertRaises(AssertionError):
                        h.phase_source_identity(self.index, mutated, entry)

    def test_unknown_added_removed_and_changed_inputs_rejected(self):
        current = self.index['base_inputs'] | self.index['later_standalone_or_reporting_tools']
        for row in self.index['reviewed_source_changes']:
            current[row['file']] = row['current_sha256']
        h.validate_lookup(self.index, current)
        for mode in ['added', 'removed', 'changed']:
            mutated = dict(current)
            if mode == 'added':
                mutated['tools/unreviewed.py'] = '0' * 64
            elif mode == 'removed':
                mutated.pop(next(iter(mutated)))
            else:
                mutated[next(iter(mutated))] = '0' * 64
            with self.subTest(mode=mode), self.assertRaises(AssertionError):
                h.validate_lookup(self.index, mutated)

    def test_lookup_restores_live_readers_even_on_failure(self):
        modules = (h.controller, h.legacy, h.modern, h.toms)
        before = [m.sources for m in modules]
        with self.assertRaises(RuntimeError):
            with h.archived_source_lookup(ROOT, self.index['base_inputs']):
                for module in modules:
                    self.assertEqual(self.index['base_inputs'], module.sources(ROOT, dict(script=h.toms.BASE)))
                    with self.assertRaises(AssertionError):
                        module.sources(ROOT, dict(script='unknown'))
                raise RuntimeError('test')
        self.assertEqual(before, [m.sources for m in modules])


if __name__ == '__main__':
    FullPhaseHistoryTest.main()
