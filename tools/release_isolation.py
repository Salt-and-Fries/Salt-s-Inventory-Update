"""Prevent QA-only input and rendering hooks from reaching a shipping mod."""

QA_CONFIGS = ('salts_curios_qa', 'salts_spatial_qa', 'salts_input_qa', 'mouse-tweaks-qa.mixins')
QA_REFERENCES = tuple(name.encode() for name in QA_CONFIGS) + (
    b'SpatialTransitionProbeMixin', b'SpatialHeldInputMixin', b'ShiftInputMixin')


def verify_qa_isolation(archive):
    for name in archive.namelist():
        if ('/functionaltest/' in name or '/qa/curios/' in name or
                any(config in name for config in QA_CONFIGS)):
            raise AssertionError(f'{archive.filename}: packaged QA entry {name}')
        if name.endswith(('.json', '.toml', '.MF')):
            metadata = archive.read(name)
            for reference in QA_REFERENCES:
                if reference in metadata:
                    raise AssertionError(f'{archive.filename}: QA reference {reference.decode()} in {name}')
