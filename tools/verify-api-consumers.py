"""Verify both production companions link against their exact remapped Core, in isolation."""
from pathlib import Path
import json
import os
import shutil
from controlify_classfile import ClassIndex
from project_versions import ROOT, filename

API = 'com/salts_inventory_update/api/'


def verify(core, companion):
    index = ClassIndex([companion, core])
    calls = obligations = 0
    try:
        index.add_java_base(os.environ.get('JAVA_HOME') or Path(shutil.which('javac')).resolve().parents[1])
        for owner, (archive, _) in index.locations.items():
            if Path(archive.filename) != companion:
                continue
            assert not owner.startswith(API), f'{companion} bundled {owner}'
            clazz = index.get(owner)
            for target in clazz.classes:
                if target.startswith(API):
                    assert index.get(target), f'{companion.name}: {owner} references missing {target}'
            for kind, target, name, descriptor in clazz.references:
                if target.startswith(API):
                    assert index.member(target, kind, name, descriptor), (
                        f'{companion.name}: {owner} references missing {target}.{name}{descriptor}')
                    calls += 1
            if not clazz.access & 0x0400:
                for target, member in index.native_obligations(clazz, (API,)):
                    assert index.concrete_method(owner, member), (
                        f'{companion.name}: {owner} does not implement {target}.{member}')
                    obligations += 1
        assert calls, f'{companion} has no API calls'
        print(f'{companion.name}: {calls} API references, {obligations} abstract methods resolved')
    finally:
        index.close()


def main():
    targets = json.loads((ROOT / 'controlify/targets.json').read_text(encoding='utf-8-sig'))['targets']
    assert len({(row['minecraft'], row['loader']) for row in targets}) == len(targets) == 12
    for row in targets:
        def package(family):
            path = ROOT / 'dist' / family / filename(family, row['minecraft'], row['loader'])
            assert path.is_file(), f'Missing production JAR: {path}'
            return path
        for family in ('compatibility', 'controlify'):
            verify(package('core'), package(family))


if __name__ == '__main__':
    main()
