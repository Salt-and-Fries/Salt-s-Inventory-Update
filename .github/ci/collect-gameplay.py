"""Collect only test outputs for shared-ci's size-limited, redacted evidence artifact."""
from pathlib import Path
import shutil

out = Path('build/ci-reports')
for root in ('build/focused-qa', 'build/gameplay-qa', 'build/controlify-qa',
             'build/mouse-tweaks/gameplay', 'build/ancient-remnants-issue16/gameplay',
             *Path('build').glob('controlify-release-*')):
    for path in Path(root).rglob('*'):
        if path.is_symlink() or not path.is_file():
            continue
        report = path.name in ('results.json', 'server-results.json', 'cpu-lifecycle.json', 'verified.json')
        report |= path.match('transitions-*-frames.json')
        log = path.suffix == '.log' and (path.parent.parent.name == 'focused-qa'
                                        or path.name in ('launch.log', 'supervisor.log', 'verification.log'))
        if not report and not log:
            continue
        dest = out / path.relative_to('build')
        dest.parent.mkdir(parents=True, exist_ok=True)
        if log:
            with path.open('rb') as source:
                source.seek(max(0, path.stat().st_size - 800_000))
                dest.write_bytes(source.read())
        else:
            shutil.copyfile(path, dest)
