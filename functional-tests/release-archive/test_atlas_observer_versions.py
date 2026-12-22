"""Only the two preserved metadata observers may retain old input hashes."""
from pathlib import Path
import shutil
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
FIXTURES = Path(__file__).parent / 'fixtures/atlas-observer'
sys.path.insert(0, str(ROOT / 'tools'))
from focused_release_evidence_ae2_drive_gutter import observer_versions,PRIOR,OBSERVER,DRIVER
from full_suite_provenance import sha
from focused_release_evidence_fixtures import ReleaseFixtureCase


class AtlasObserverVersions(ReleaseFixtureCase):
    def setUp(self):
        # Preserve the real 206-01 correction sources in isolation. The policy
        # checks the original bytes and compares the retained function bodies.
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        inputs = {OBSERVER: ROOT / OBSERVER, DRIVER: FIXTURES / 'driver-after.py.txt'}
        for ref in PRIOR.values():
            inputs[ref['file']] = FIXTURES / (Path(ref['file']).name + '.txt')
        for relative, source in inputs.items():
            destination = self.root / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            # Keep the mutation tests isolated even when replaying the actual archive.
            shutil.copyfile(ROOT / relative if self.full_archive else source, destination)
        self.expected={OBSERVER:sha(self.root/OBSERVER),DRIVER:sha(self.root/DRIVER),'functional-tests/frozen.java':'a'*64}
        self.recorded=dict(self.expected)
        for n,r in PRIOR.items():self.recorded[n]=r['sha256']
    def test_named_metadata_only_correction(self):
        self.assertEqual(observer_versions(self.root,dict(self.expected),self.recorded),self.recorded)
    def test_current_inputs_need_no_retention(self):
        self.assertEqual(observer_versions(self.root,dict(self.expected),self.expected),self.expected)
    def test_no_relabel_of_native_source_change(self):
        self.recorded['functional-tests/frozen.java']='b'*64
        with self.assertRaises(AssertionError):observer_versions(self.root,dict(self.expected),self.recorded)
    def test_unknown_observer_version(self):
        self.recorded[OBSERVER]='b'*64
        with self.assertRaises(AssertionError):observer_versions(self.root,dict(self.expected),self.recorded)
    def test_unknown_driver_version(self):
        self.recorded[DRIVER]='b'*64
        with self.assertRaises(AssertionError):observer_versions(self.root,dict(self.expected),self.recorded)
    def test_changed_gameplay_action_cannot_retain_a_known_hash(self):
        driver = self.root / DRIVER
        driver.write_text(driver.read_text().replace('rows=original_plan(phase,run_id)', 'rows=[]'))
        self.expected[DRIVER] = sha(driver)
        with self.assertRaisesRegex(AssertionError, 'gameplay assertions/actions changed'):
            observer_versions(self.root, dict(self.expected), self.recorded)
    def test_missing_input(self):
        self.recorded.pop('functional-tests/frozen.java')
        with self.assertRaises(AssertionError):observer_versions(self.root,dict(self.expected),self.recorded)
    def test_extra_input(self):
        self.recorded['extra']='a'*64
        with self.assertRaises(AssertionError):observer_versions(self.root,dict(self.expected),self.recorded)


if __name__ == '__main__':
    AtlasObserverVersions.main()
