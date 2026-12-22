"""Require disclosed, dependency-complete partitions of the exact failed inputs."""
from pathlib import Path
import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import sys
import tempfile
import unittest
from urllib.parse import quote
import zipfile

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / 'tools'), str(ROOT / 'functional-tests/project-everything-regression')]
from project_versions import filename
from fixture_inputs import pinned_download


def restore_publishers(archives, temporary):
    """Recreate the real cohort from publisher JARs and their nested libraries."""
    def download(item):
        name, (coordinate, digest) = item
        repository, project, version = coordinate.split(':')
        assert repository == 'maven.modrinth'
        url = f'https://cdn.modrinth.com/data/{project}/versions/{version}/{quote(name)}'
        return name, pinned_download(url, digest)

    with ThreadPoolExecutor(max_workers=4) as workers:
        paths = dict(workers.map(download, [item for item in archives.items() if item[1][0]]))
    pending = list(paths.values())
    while pending:
        with zipfile.ZipFile(pending.pop()) as jar:
            for member in jar.namelist():
                name = Path(member).name
                if name not in archives or name in paths:
                    continue
                data = jar.read(member)
                digest = hashlib.sha512(data).hexdigest()
                if digest != archives[name][1]:
                    continue  # Another publisher can include a different version under this name.
                path = temporary / (digest + '.jar')
                path.write_bytes(data)
                paths[name] = path
                pending.append(path)
    assert paths.keys() == archives.keys(), sorted(archives.keys() - paths.keys())
    return [dict(filename=n, coordinate=coordinate, path=str(paths[n]), sha512=digest)
            for n, (coordinate, digest) in archives.items()]


def shipping_subjects():
    targets = json.loads((ROOT / 'compatibility/coverage-targets.json').read_text())['targets']
    paths = [ROOT / 'dist' / family / filename(family, row['minecraft'], row['loader'])
             for family in ('core', 'compatibility') for row in targets]
    return {path: hashlib.sha256(path.read_bytes()).hexdigest() for path in paths}


def reviewed_inputs(folder):
    # These records contain the original per-partition inventory separately
    # from each parent cohort, without private paths or any bundled JARs.
    data = json.loads(Path(__file__).with_name('partition-inputs.json').read_text())
    sources = {}
    partitions = {}
    for name, source in data['sources'].items():
        sources[name] = dict(runtime=source['runtime'], artifacts=restore_publishers(source['archives'], folder))
    for name, entry in data['partitions'].items():
        original = sources[entry['source']]['artifacts']
        available = {v['sha512']: v for v in original}
        partitions[name] = dict(runtime=entry['runtime'], artifacts=[available[d] for d in entry['retained']],
                                setup_recovery=dict(source_fixture=entry['source'], removed=entry['removed']))
    return sources, partitions


def archived_inputs(root):
    """Read the full, previously staged campaign with its original baseline."""
    report = root / 'output/blocked-setup-recovery'
    before = {root / name: digest for name, digest in json.loads((report / 'shipping-subjects-before.json').read_text()).items()}
    sources = {}
    partitions = {}
    for entry in json.loads((report / 'fixture-isolation-plan.json').read_text()):
        path = root / entry['fixture']
        partitions[path.name] = json.loads(path.read_text())
        name = partitions[path.name]['setup_recovery']['source_fixture']
        sources[name] = json.loads((root / 'build/all-target-rollout/fixtures' / name / 'fixture.json').read_text())
    return before, sources, partitions


def metadata(row):
    with zipfile.ZipFile(row['path']) as jar:
        return json.loads(jar.read('fabric.mod.json').decode('utf-8-sig'),strict=False) if 'fabric.mod.json' in jar.namelist() else {}


class PartitionTests(unittest.TestCase):
    archive_root = None

    @classmethod
    def setUpClass(cls):
        if cls.archive_root is not None:
            cls.before, cls.sources, cls.partitions = archived_inputs(cls.archive_root)
        else:
            cls.before = shipping_subjects()
            folder = Path(cls.enterClassContext(tempfile.TemporaryDirectory()))
            cls.sources, cls.partitions = reviewed_inputs(folder)

    def test_every_partition_preserves_all_retained_publisher_bytes_and_platform_pins(self):
        self.assertEqual(4, len(self.partitions))
        for name, partition in self.partitions.items():
            with self.subTest(fixture=name):
                source = self.sources[partition['setup_recovery']['source_fixture']]
                self.assertEqual(source['runtime'],partition['runtime'])
                removed=dict(partition['setup_recovery']['removed'])
                self.assertTrue(removed)
                self.assertEqual({r['filename'] for r in source['artifacts']}-{r['filename'] for r in partition['artifacts']},set(removed))
                original={r['filename']:r for r in source['artifacts']}
                self.assertEqual({key: original[key]['sha512'] for key in removed}, removed)
                self.assertEqual(len(original) - len(removed), len(partition['artifacts']))
                for row in partition['artifacts']:
                    self.assertEqual(original[row['filename']],row)
                    self.assertEqual(row['sha512'],hashlib.sha512(Path(row['path']).read_bytes()).hexdigest())

    def test_removed_libraries_do_not_leave_required_dependants_behind(self):
        self.assertEqual(4, len(self.partitions))
        for name, partition in self.partitions.items():
            with self.subTest(fixture=name):
                source = self.sources[partition['setup_recovery']['source_fixture']]
                kept={r['filename'] for r in partition['artifacts']}
                removed_ids={metadata(row).get('id') for row in source['artifacts'] if row['filename'] not in kept}
                for row in partition['artifacts']:
                    mod=metadata(row)
                    self.assertFalse(set(mod.get('depends',{})) & removed_ids,(mod.get('id'),removed_ids))

    def test_split_bumblezone_profiles_together_retain_every_original_publisher(self):
        bee = self.partitions['bumblezone-without-polymer-v2.json']
        polymer = self.partitions['polymer-without-bumblezone.json']
        original = self.sources['regression-fill-2612-fabric-inventory-batch']
        self.assertEqual({r['filename'] for r in original['artifacts']},{r['filename'] for r in bee['artifacts']+polymer['artifacts']})
        self.assertIn('the_bumblezone',{metadata(r).get('id') for r in bee['artifacts']})
        self.assertIn('universal-graves',{metadata(r).get('id') for r in polymer['artifacts']})

    def test_shipping_jars_remain_identical_to_the_start_of_recovery(self):
        self.assertEqual(24, len(self.before))
        for path, expected in self.before.items():
            self.assertEqual(expected, hashlib.sha256(path.read_bytes()).hexdigest(), str(path))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--archive-root', type=Path, help='Verify a complete historical workspace and its recorded 24-JAR baseline')
    options, tests = parser.parse_known_args()
    PartitionTests.archive_root = options.archive_root
    unittest.main(argv=[sys.argv[0], *tests])
