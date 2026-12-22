"""Focused report selection checks; no Minecraft or new gameplay assertions."""
from copy import deepcopy
from pathlib import Path
import json
import sys
import unittest
from urllib.parse import quote

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
sys.path.insert(0, str(ROOT / 'functional-tests/project-everything-regression'))
from fixture_inputs import pinned_download
from accessories_current_pin_evidence import (PAIRS, checked, receipt_for,
                                              select_current_pin, select_records, validate_selection)


class AccessoriesPublisherScopeTest(unittest.TestCase):
    full_archive = False

    @classmethod
    def setUpClass(cls):
        if cls.full_archive:
            cls.receipt = receipt_for(str(ROOT))
            proof = json.loads(checked(ROOT, cls.receipt['original_feature_proof']).read_text())
        else:
            fixture = Path(__file__).with_name('fixtures') / 'accessories-publishers.json'
            data = json.loads(fixture.read_text())
            cls.receipt = data.pop('receipt')
            runs = data.pop('runs')
            proof = data['proof']
            # Translate the old checkout's content-addressed basenames to the
            # matching verified jars. All three records must agree independently.
            sources = {}
            for row in cls.receipt['records']:
                pin = row['advertised_pin']
                selected = row['selected_current_pin']
                version = pin['release_url'].rsplit('/', 1)[-1]
                url = f"https://cdn.modrinth.com/data/{pin['project_id']}/versions/{version}/{quote(selected['filename'])}"
                key = pin['upstream_sha512'][:16] + '-' + selected['filename']
                if key not in sources:
                    sources[key] = str(pinned_download(url, pin['upstream_sha512']))
                selected['path'] = sources[selected['path']]
            for record in runs.values():
                record['publisher_source'] = sources[record['publisher_source']]
                for artifact in record['staged']['artifacts']:
                    if 'file' in artifact:
                        artifact['file'] = sources[artifact['file']]
            cls.inputs = dict(data, read_run=lambda run: runs[run['run']])
        cls.records = {(v['target'], v['case']): v for v in proof['records']}

    def select(self, reviewed, catalogue, receipt=None):
        if self.full_archive:
            if receipt is None:
                return select_current_pin(ROOT, reviewed, catalogue)
            return validate_selection(ROOT, reviewed, catalogue, receipt)
        return select_records(ROOT, reviewed, catalogue, self.receipt if receipt is None else receipt, **self.inputs)

    def test_actual_three_cases_select_advertised_loaded_pin_and_keep_history(self):
        for row in self.receipt['records']:
            with self.subTest(target=row['target'], case=row['case']):
                reviewed = self.records[row['target'], row['case']]
                selected = self.select(reviewed, row['historical_catalogue_candidates'])
                self.assertEqual(selected['pins'], [row['selected_current_pin']])
                self.assertEqual(selected['historical_catalogue_publisher_candidates'], row['historical_catalogue_candidates'])
                self.assertLessEqual({v['sha512'] for v in selected['pins']}, {v['sha512'] for v in reviewed['publishers']})

    def test_changed_record_or_catalogue_is_rejected(self):
        for row in self.receipt['records']:
            reviewed = deepcopy(self.records[row['target'], row['case']])
            reviewed['scope'] += ' unsupported extension'
            with self.assertRaises(AssertionError):
                self.select(reviewed, row['historical_catalogue_candidates'])
            with self.assertRaises(AssertionError):
                self.select(self.records[row['target'], row['case']], row['historical_catalogue_candidates'][:-1])

    def test_mixed_pin_or_unloaded_version_cannot_be_substituted(self):
        row = self.receipt['records'][0]
        reviewed = self.records[row['target'], row['case']]
        for field, value in [('sha512', '0' * 128), ('filename', 'unloaded.jar'), ('class_locations', [])]:
            mutated = deepcopy(self.receipt)
            mutated['records'][0]['selected_current_pin'][field] = value
            with self.subTest(field=field), self.assertRaises(AssertionError):
                self.select(reviewed, row['historical_catalogue_candidates'], mutated)

    def test_neoforge_failed_control_cannot_be_reported_as_functional_pass(self):
        row = self.receipt['records'][0]
        mutated = deepcopy(self.receipt)
        mutated['neoforge_beta48']['functional_acceptance'] = True
        with self.assertRaises(AssertionError):
            self.select(self.records[row['target'], row['case']], row['historical_catalogue_candidates'], mutated)

    def test_mismatched_loader_and_missing_run_rejected(self):
        for row in self.receipt['records']:
            reviewed = self.records[row['target'], row['case']]
            for mode in ('loader', 'missing'):
                mutated = deepcopy(self.receipt)
                current = next(r for r in mutated['records'] if (r['target'], r['case']) == (row['target'], row['case']))
                if mode == 'loader':
                    current['qualified_primary_runs'][0]['loader_pattern'] = '.*'
                else:
                    current['qualified_primary_runs'].clear()
                with self.subTest(mode=mode, target=row['target']), self.assertRaises(AssertionError):
                    self.select(reviewed, row['historical_catalogue_candidates'], mutated)

    def test_unlisted_cases_receive_no_selection(self):
        for pair, reviewed in self.records.items():
            if pair not in PAIRS:
                self.assertIsNone(select_current_pin(ROOT, reviewed, []))


if __name__ == '__main__':
    if '--archive' in sys.argv:
        sys.argv.remove('--archive')
        AccessoriesPublisherScopeTest.full_archive = True
    unittest.main(verbosity=2)
