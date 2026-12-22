"""Native-codec and recipe-contract negative controls; no live gameplay claim."""
from pathlib import Path
import hashlib, json, sys, tempfile

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / 'tools'), str(ROOT / 'functional-tests/project-everything-regression')]
from focused_release_evidence_fixtures import ReleaseFixtureCase
from fixture_inputs import pinned_download
from minecells_features import native_stack, recipe_contract


class MineCellsContract(ReleaseFixtureCase):
    def test_native_codec_empty_and_real_stacks(self):
        self.assertEqual(native_stack('{id:"minecells:balanced_blade",Count:1b}', '1.20.1'), ('minecells:balanced_blade', 1))
        self.assertEqual(native_stack('{id:"minecells:balanced_blade",count:1}', '1.21.1'), ('minecells:balanced_blade', 1))
        self.assertEqual(native_stack('{}', '1.21.1'), ('minecraft:air', 0))
        self.assertEqual(native_stack('{id:"minecraft:air",Count:0b}', '1.20.1'), ('minecraft:air', 0))

    def test_wrong_count_schema_and_invalid_quantity_are_refused(self):
        for text, mc in [('{id:"minecells:balanced_blade",count:1}', '1.20.1'),
                         ('{id:"minecells:balanced_blade",Count:1b}', '1.21.1'),
                         ('{id:"minecells:balanced_blade",count:0}', '1.21.1'),
                         ('{id:"minecells:balanced_blade"}', '1.21.1')]:
            with self.subTest(text=text, mc=mc), self.assertRaises(AssertionError): native_stack(text, mc)

    def test_exact_native_recipe_counts_and_costs(self):
        # Read the actual pinned native archives and make a temporary stage
        # ledger, without preparing or launching a Minecraft runtime.
        pins = [
            ('1.20.1', 'a0CPJveH', 'minecells-2.0.0.jar', 79,
             'df6fa60bed0efb8f34d8ff109b1383c2862eeb0f4bd0a86066120d5fa21d9bc04e2083207d95a4dfbecf22b95b30feccb8b21f090c18deaa26821664b92050ff'),
            ('1.21.1', 'fFPxpM1K', 'minecells-2.0.3.jar', 80,
             'be5bef5da6d7a22255e76589ea81d307360eac621c67f4070247f0c8e777c0a5c7cd90587cd06ffc83bc721893b6e9110707decf12f16cfb54ba67efa6b35e95'),
        ]
        for mc, version_id, name, count, digest in pins:
            if self.full_archive:
                fixture = {'1.20.1': '1201-fabric-specialized-v1', '1.21.1': '1211-fabric-specialized-v3'}[mc]
                manifest = ROOT / 'build/all-target-rollout/fixtures' / fixture / 'fixture.json'
                artifacts = json.loads(manifest.read_text())['artifacts']
                native, = (row for row in artifacts if row['filename'].startswith('minecells-'))
                self.assertEqual(name, native['filename'])
                path = ROOT / native['path']
                self.assertEqual(digest, hashlib.sha512(path.read_bytes()).hexdigest())
            else:
                path = pinned_download(f'https://cdn.modrinth.com/data/9Qdvz1OV/versions/{version_id}/{name}', digest)
            with tempfile.TemporaryDirectory() as folder:
                profile = Path(folder)
                row = dict(filename=name, file=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest())
                (profile / 'staged-artifacts.json').write_text(json.dumps(dict(artifacts=[row])))
                contract = recipe_contract(profile, mc)
                self.assertEqual(contract['native_recipe_count'], count)
                row['sha256'] = '0' * 64
                (profile / 'staged-artifacts.json').write_text(json.dumps(dict(artifacts=[row])))
                with self.assertRaises(AssertionError): recipe_contract(profile, mc)


if __name__ == '__main__':
    MineCellsContract.main()
