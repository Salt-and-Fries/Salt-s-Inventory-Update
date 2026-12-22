"""Check the native AE2 atlas launch layout shared by Drive, CPU and full captures."""
import json
from pathlib import Path
import zipfile

from full_suite_provenance import loaded_code_source, relative, runtime_subject, sha
from project_versions import MODULES

CODE_SOURCES = {
    'core': 'com/salts_inventory_update/SaltsInventoryUpdate.class',
    'compatibility': 'com/salts_inventory_update/compat/CompatibilityBootstrap.class',
}


def atlas_subject(root, folder, runtime, name, expected, loader, minecraft):
    # chest-close-qa.init.gradle moves only the compatibility archive on older
    # FML. A second copy in mods would shadow the observation group.
    filename = Path(name).name
    legacy_group = loader == 'forge' or (loader == 'neoforge' and minecraft == '1.21.1')
    relocated = legacy_group and filename.startswith(MODULES['compatibility'] + '-')
    if not relocated:
        assert not (runtime / 'qa-launch-mods' / filename).exists(), 'Unexpected extra production archive'
    return runtime_subject(root, folder, runtime, name, expected, loader, relocated=relocated)


def subject_for(copies, family):
    subject, = (v for v in copies if Path(v['file']).name.startswith(MODULES[family] + '-'))
    return subject


def check_fabric_sources(root, runtime, copies, loaded):
    """Fabric remaps the staged JARs into processedMods while retaining each mod descriptor."""
    for family, owner in CODE_SOURCES.items():
        staged = subject_for(copies, family)
        source = loaded[family + 'CodeSource']
        if source['file'] == staged['file']:
            assert source['sha256'] == staged['sha256']
            continue
        actual = root / source['file']
        assert actual.parent == runtime / '.fabric/processedMods', 'Unexpected Fabric atlas source'
        with zipfile.ZipFile(root / staged['file']) as shipped, zipfile.ZipFile(actual) as processed:
            descriptor = shipped.read('fabric.mod.json')
            assert json.loads(descriptor)['id'] == MODULES[family]
            assert processed.read('fabric.mod.json') == descriptor, 'Wrong processed Fabric atlas subject'
            assert owner in processed.namelist() and processed.testzip() is None, 'Invalid Fabric implementation'


def atlas_group(root, folder, runtime, copies, loaded):
    """FML may identify either archive as the code source of the combined module."""
    path = folder / 'qa-runtime-group.json'
    data = json.loads(path.read_text(encoding='utf-8'))
    assert data['purpose'] == 'AE2 observation and metadata overlay; no duplicated production classes'
    assert len(data['archives']) == 2
    core = subject_for(copies, 'core')
    implementation = subject_for(copies, 'compatibility')
    for field in ('file', 'sha256'):
        assert loaded['coreCodeSource'][field] == core[field], 'Loaded core differs from staged core'

    classes = set()
    archives = []
    observations = []
    for row in data['archives']:
        jar = Path(row['file']).resolve()
        assert jar.is_relative_to(runtime) and sha(jar) == row['sha256'], 'Wrong FML group archive'
        ref = dict(file=relative(root, jar), sha256=row['sha256'])
        with zipfile.ZipFile(jar) as archive:
            names = archive.namelist()
            assert len(names) == len(set(names)) and archive.testzip() is None
            members = {n for n in names if n.endswith('.class')}
            assert classes.isdisjoint(members), 'Observation archive duplicates production classes'
            classes.update(members)
            if ref['file'] == implementation['file']:
                assert CODE_SOURCES['compatibility'] in members, 'Compatibility bootstrap missing from production JAR'
            if 'com/salts_inventory_update/compat/ae2/qa/DesktopAtlasQa.class' in members:
                assert 'com/salts_inventory_update/functionaltest/InWorldGameplayHarness.class' in members
                assert jar.parent == runtime / 'qa-launch-mods' and ref['file'] != implementation['file']
                observations.append(ref)
        archives.append(ref)
    assert len(observations) == 1
    for source in (implementation, loaded['compatibilityCodeSource']):
        assert dict(file=source['file'], sha256=source['sha256']) in archives, 'Archive outside observed FML group'
    return dict(receipt=dict(file=relative(root, path), sha256=sha(path)), archives=archives,
                QA_archive=observations[0], duplicate_production_classes=0,
                compatibility_source_scope='Observed FML group protection domain; production classes reside in the separately verified Compatibility archive, with no duplicate classes in the observation archive.')


def atlas_runtime(root, folder, report, case, artifacts):
    mc, loader = case['minecraft'], case['loader']
    assert (report['minecraft'], report['loader'], report['scenario']) == (mc, loader, 'ae2-atlas')
    assert report['failures'] == 0 and report['results']
    assert not any(v['status'] in {'FAIL', 'FAILED', 'ERROR'} for v in report['results'])
    runtime = Path(report['runDirectory']).resolve()
    assert runtime.is_relative_to(root)
    copies = [atlas_subject(root, folder, runtime, name, digest, loader, mc)
              for name, digest in artifacts.items()]
    loaded = {key: loaded_code_source(root, runtime, report[key])
              for key in ('coreCodeSource', 'compatibilityCodeSource')}
    if loader == 'fabric':
        check_fabric_sources(root, runtime, copies, loaded)
        group = None
    else:
        group = atlas_group(root, folder, runtime, copies, loaded)
    return copies, loaded, group
