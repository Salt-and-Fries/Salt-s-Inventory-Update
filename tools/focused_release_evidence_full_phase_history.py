"""Read original full-phase QA inputs without relabelling them as current runs.

The original verifiers still inspect every archive, runtime copy, derived input,
native report and predicate. Only their source-directory lookup is scoped to the
exact archived 1144-file revision, rather than today's larger tool directory.
"""
from contextlib import contextmanager
from functools import lru_cache
from pathlib import Path, PurePosixPath
import json

from focused_release_evidence import checked
from focused_release_evidence_session_registration import verify_scoped_qa_inputs
from full_suite_provenance import digest_inputs, verify_bundle
import focused_release_evidence_controller_frames as controller
import focused_release_evidence_ae2_drive_gutter as legacy
import focused_release_evidence_ae2_modern_drive as modern
import focused_release_evidence_toms_layout as toms

HISTORY = dict(file='output/release-readiness/final-phase-QA-history-1713-01/manifest.json',
               sha256='f905d7e0a0a2b88f06dfc7c66866bb95f6a672b4b8e2317efc38274d7dfd0be9')
BASE_DIGEST = '57c834108359e803dece14e906db7add54bbc09fdd1ae2582acde106c9d04698'
# The Tom's revision added only its generated launcher to the measured set.
# Its derivation manifest was a separate receipt, outside the QA bundle.
TOMS_MANIFEST = dict(file='output/release-readiness/toms-native-layout-derivation-137-01/manifest.json',
                     sha256='55a8b341942b95df59634ff45dde256bfa25587d90c7ef91a2ffe9fa9a5b4471')


def validate_history(data):
    """Validate the recorded index independently of mounted runtime archives."""
    assert data['status'] == 'exact1144-original-full-phase-QA-inputs-preserved-two-reviewed-source-deltas-fourteen-later-tools'
    base = data['base_inputs']
    assert len(base) == 1144 and digest_inputs(base) == data['base_inputs_sha256'] == BASE_DIGEST
    assert data['base_archive']['inputs_sha256'] == BASE_DIGEST
    assert len(data['reviewed_source_changes']) == 2
    assert len(data['later_standalone_or_reporting_tools']) == 14


@lru_cache(maxsize=1)
def history(root):
    root = Path(root).resolve()
    data = json.loads(checked(root, HISTORY).read_text())
    validate_history(data)
    base = data['base_inputs']
    verify_bundle(root, data['base_archive'], base)
    assert verify_scoped_qa_inputs(root, {'qa_inputs': base}) == data['reviewed_source_changes']
    return data


def validate_lookup(data, current):
    """Reject missing inputs, unknown additions or any unreviewed byte change."""
    base, later = data['base_inputs'], data['later_standalone_or_reporting_tools']
    assert set(base).isdisjoint(later)
    assert set(current) == set(base) | set(later), 'Unknown/missing current full-phase QA input'
    expected = dict(base, **later)
    for row in data['reviewed_source_changes']:
        assert expected[row['file']] == row['original_sha256']
        expected[row['file']] = row['current_sha256']
    assert current == expected, 'Changed full-phase QA input outside the exact archived revision history'


@contextmanager
def archived_source_lookup(root, base):
    """Temporarily select an immutable source revision; restore every reader."""
    modules = (controller, legacy, modern, toms)
    originals = [module.sources for module in modules]
    def sources(actual_root, case):
        assert Path(actual_root).resolve() == Path(root).resolve()
        assert case['script'] in base, 'Unknown historical base launcher'
        return dict(base)
    try:
        for module in modules:
            module.sources = sources
        yield
    finally:
        for module, original in zip(modules, originals):
            module.sources = original


def validate_derivation(case, extra):
    """Bind the launcher and reader independently of the archive's input digest."""
    declaration = case['qa_derivation']
    name, script = case['name'], case['script']
    if name == 'toms':
        assert 'kind' not in declaration and declaration['base_script'] == toms.BASE
        assert declaration['manifest'] == TOMS_MANIFEST
        assert script == 'build/release-readiness/toms-native-layout-137-01/Run-Toms-NativeLayout.ps1'
        assert extra.keys() == {script}
        return
    if name == 'controller':
        reader, launcher = controller, controller.BASE
    else:
        assert name in {'ae2-atlas', 'ae2-cpu-lifecycle'}, 'Unexpected derived phase'
        if declaration.get('kind') == legacy.NATIVE_KIND:
            assert script == legacy.BASE and extra.keys() == {legacy.DRIVER, legacy.OBSERVER}
            # A late metadata correction changed the declared observer for
            # one retained run. legacy.observer_versions verifies both exact
            # revisions and their gameplay predicates in the archive reader.
            assert declaration['base_script'] == legacy.BASE
            assert declaration['observer']['file'] == legacy.OBSERVER
            return
        assert name == 'ae2-atlas'
        reader = legacy if case['minecraft'] == '1.20.1' else modern
        launcher = legacy.BASE
    manifest = reader.MANIFEST
    assert declaration == dict(kind=reader.KIND, base_script=launcher, manifest=manifest)
    assert extra.get(manifest['file']) == manifest['sha256']
    assert reader.DRIVER in extra
    assert {path for path in extra if path.endswith('.ps1')} == {script}


def phase_source_identity(data, case, entry):
    """Bind an attempt to its original input inventory before reading runtime evidence."""
    inputs, base = entry['qa_inputs'], data['base_inputs']
    mc, loader, name = case['minecraft'], case['loader'], case['name']
    target = 'all' if mc is None and loader is None else f'{mc}:{loader}'
    assert case['key'] == f'{target}:{name}', 'Phase key differs from its target or scenario'
    assert case['script'] in inputs
    assert base.items() <= inputs.items(), 'Historical phase lost or changed base inputs'
    archive = entry['qa_source_archive']
    if case.get('qa_derivation'):
        assert case['qa_derivation']['base_script'] in base
        validate_derivation(case, {path: inputs[path] for path in inputs.keys() - base.keys()})
    else:
        assert inputs == base and archive == data['base_archive'], 'Ordinary phase differs from base'
    digest = digest_inputs(inputs)
    expected_file = PurePosixPath(data['base_archive']['file']).with_name(digest + '.zip')
    assert archive['file'] == str(expected_file), 'Unexpected phase archive path'
    assert digest == archive['inputs_sha256'], 'Phase QA input digest differs from its archive'
    return archive


def verify_phase(root, case, entry, full):
    data = history(str(Path(root).resolve()))
    original_archive = phase_source_identity(data, case, entry)
    canonical = (toms.canonical_case(root, case) if case.get('qa_derivation', {}).get('kind') is None
                 else dict(case, script=case['qa_derivation']['base_script']))
    validate_lookup(data, full.qa_fingerprints(canonical))
    kind = case.get('qa_derivation', {}).get('kind')
    with archived_source_lookup(root, data['base_inputs']):
        if kind == controller.KIND:
            controller.verify_attempt(root, entry, case, full.verify_qa_attempt)
        elif kind == modern.KIND:
            modern.verify_attempt(root, entry, case, full.verify_qa_attempt)
        elif kind in {legacy.KIND, legacy.NATIVE_KIND}:
            legacy.verify_attempt(root, entry, case, full.verify_qa_attempt)
        else:
            expected = dict(data['base_inputs'])
            if canonical is not case:
                expected[case['script']] = full.provenance_sha(Path(root) / case['script'])
            assert entry['qa_inputs'] == expected, 'Original measured QA input set differs'
            toms.verify_attempt(root, entry, case, full.verify_qa_attempt)
    return dict(history=HISTORY, original_qa_source_archive=original_archive,
                reviewed_source_changes=data['reviewed_source_changes'],
                later_tools_not_retroactive_runtime_inputs=data['later_standalone_or_reporting_tools'])
