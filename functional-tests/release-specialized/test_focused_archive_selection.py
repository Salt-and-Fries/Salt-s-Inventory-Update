"""Focused seal-versus-context selection checks; no gameplay replay."""
from pathlib import Path
from copy import deepcopy
import importlib.util,json,sys,unittest
ROOT=Path(__file__).resolve().parents[2];sys.path.insert(0,str(ROOT/'tools'))
spec=importlib.util.spec_from_file_location('final_collector_archive_test',ROOT/'tools/collect-release-qualification.py')
module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)

class ArchiveSelectionTest(unittest.TestCase):
    full_archive = False

    @classmethod
    def setUpClass(cls):
        if not cls.full_archive:
            cls.records = json.loads(Path(__file__).with_name('fixtures').joinpath('powah-sidecars.json').read_text())

    def sidecar(self, stem):
        path = ROOT / 'output/release-readiness' / ('focused-evidence-readiness-powah-modern-' + stem + '-retained-sealing-context.json')
        if self.full_archive:
            data = json.loads(path.read_text())
            seal = json.loads((ROOT / data['seal']['file']).read_text())
            return path, data, seal, lambda p, d: module.archival_context(ROOT, p, d)
        record = self.records[path.name]
        return path, record['sidecar'], record['seal'], lambda p, d: module.classify_archive_record(
            p, d, record['seal'], record['source_trees'])

    def test_actual_sidecars_and_seals_remain_separate(self):
        for stem in ['1211-neoforge-06', '2612-neoforge-01']:
            path, data, seal, classify = self.sidecar(stem)
            context = classify(path, data)
            self.assertIs(context['counts_as_native_execution'], False)
            self.assertIsNone(classify(ROOT / data['seal']['file'], seal))

    def test_unknown_sidecar_or_mixed_subjects_rejected(self):
        path, data, _, classify = self.sidecar('1211-neoforge-06')
        with self.assertRaises(AssertionError):
            classify(path.with_name('unknown-retained-sealing-context.json'), data)
        mutated = deepcopy(data)
        mutated['artifact_binding']['original_subjects']['core'][1] = '0' * 64
        with self.assertRaises(AssertionError):
            classify(path, mutated)
        with self.assertRaises(AssertionError):
            classify(path.with_name('focused-evidence-not-a-seal.json'), data)
        for key in ('native_original_candidate', 'archival_candidate'):
            mutated = deepcopy(data)
            mutated[key]['source_tree_sha256'] = '0' * 64
            with self.assertRaises(AssertionError):
                classify(path, mutated)


if __name__ == '__main__':
    if '--archive' in sys.argv:
        sys.argv.remove('--archive')
        ArchiveSelectionTest.full_archive = True
    unittest.main(verbosity=2)
