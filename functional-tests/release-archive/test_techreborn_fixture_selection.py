"""The extra publisher run must use its own existing exact cohort and pins."""
from pathlib import Path
import hashlib
import json
import sys
import tempfile
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / 'functional-tests' / name) for name in ('release-specialized', 'project-everything-regression')]
import run_techreborn_status as m
from fixture_inputs import fixture_matrix, pinned_download
from focused_release_evidence_fixtures import ReleaseFixtureCase

class FixtureSelection(ReleaseFixtureCase):
    @classmethod
    def setUpClass(cls):
        if cls.full_archive:
            from run_mod_matrix import FIXTURES
            cls.root = ROOT
            cls.fixtures = FIXTURES
            return
        temp = tempfile.TemporaryDirectory()
        cls.addClassCleanup(temp.cleanup)
        cls.root = Path(temp.name)
        cls.fixtures = fixture_matrix()
        # Retain the actual reviewed Tech Reborn pins and a nonmatching artifact
        # from each other cohort. Leave staged launcher manifests untouched.
        inventory = Path(__file__).parent / 'fixtures/techreborn-selection.json'
        for name, artifacts in json.loads(inventory.read_text()).items():
            manifest = cls.root / 'build/all-target-rollout/fixtures' / name / 'fixture.json'
            manifest.parent.mkdir(parents=True)
            manifest.write_text(json.dumps({'artifacts': artifacts}))

    def selection(self, target, name=None):
        return m.selection(target, name, root=self.root, fixtures=self.fixtures)

    def test_default_preserves_original_5814_cohort(self):
        cohort,name,path=self.selection('1.20.1/fabric')
        self.assertEqual(name,'1201-fabric-prominent-shop-tail-v1')
        self.assertEqual(cohort, 6)
        self.assertEqual(self.fixtures['1.20.1/fabric'][cohort],name)
        artifacts=json.loads(path.read_text())['artifacts']
        self.assertEqual([v['filename']for v in artifacts if v['filename'].lower().startswith('techreborn-')],['TechReborn-5.8.14.jar'])
    def test_explicit_5815_uses_reviewed_index_and_actual_native_bytes(self):
        cohort,name,path=self.selection('1.20.1/fabric','regression-techreborn-current-1201-fabric')
        self.assertEqual(cohort, 7)
        self.assertEqual(self.fixtures['1.20.1/fabric'][cohort],name)
        pins=[v for v in json.loads(path.read_text())['artifacts']if v['filename'].lower().startswith(('techreborn-','reborncore-'))]
        self.assertEqual({v['filename']for v in pins},{'TechReborn-5.8.15.jar','RebornCore-5.8.15.jar'})
        expected={'TechReborn-5.8.15.jar':'bc4feb57728ba2bb2332b91f907e7cdfd13d0eb6d1c19f38c51268ecf8bc1d5c8a8e552181d92bf8ef22f5e536d7a3d0575167c6e2536cac51bdb0597c1628a5','RebornCore-5.8.15.jar':'74eb4f9614a2d756dc4724789563ebaabed25ff018c324c9e7b375b005e085a161b7a2895e0a1168f43219eaa17254c7f6fb712eb347b86387f5cda3131a3bcf'}
        for pin in pins:
            self.assertEqual(pin['sha512'], expected[pin['filename']])
            if self.full_archive:
                archive = ROOT / pin['path']
            else:
                archive = pinned_download(pin['url'], pin['sha512'])
                self.assertEqual(archive.name, pin['filename'])
            raw = archive.read_bytes()
            self.assertEqual(hashlib.sha512(raw).hexdigest(),expected[pin['filename']])
    def test_other_target_unknown_fixture_or_nontech_fixture_is_refused(self):
        for target,name in [('1.20.1/forge',None),('1.21.1/fabric','regression-techreborn-current-1201-fabric'),('1.20.1/fabric','unknown'),('1.20.1/fabric','1201-fabric-inventory-batch-v2')]:
            with self.subTest(target=target,name=name):
                with self.assertRaises(AssertionError):self.selection(target,name)

if __name__ == '__main__':
    FixtureSelection.main()
