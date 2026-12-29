"""Run the same three production JARs in clean 26.4 and 26.4.1 clients on GitHub."""
import hashlib
import json
import shutil
import subprocess
import sys
import tomllib
import zipfile
from pathlib import Path
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[1]
TEMPLATE = ROOT / 'qa/patch-smoke'
REPORT = ROOT / 'build/ci-reports'


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def copy(source, target):
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, target)


def check_registrations(path, loader):
    with zipfile.ZipFile(path) as jar:
        if loader == 'fabric':
            metadata = json.loads(jar.read('fabric.mod.json'))
            if 'accessWidener' in metadata:
                jar.getinfo(metadata['accessWidener'])
            configs = [m if isinstance(m, str) else m['config'] for m in metadata.get('mixins', [])]
        else:
            metadata = tomllib.loads(jar.read('META-INF/neoforge.mods.toml').decode())
            configs = [m['config'] for m in metadata.get('mixins', [])]
        for name in configs:
            config = json.loads(jar.read(name))
            for group in ('mixins', 'client', 'server'):
                for mixin in config.get(group, []):
                    jar.getinfo((config['package'] + '.' + mixin).replace('.', '/') + '.class')
            if 'plugin' in config:
                jar.getinfo(config['plugin'].replace('.', '/') + '.class')
        print(f'{path.name}: checked {len(configs)} mixin configurations', flush=True)


def launch(version, loader, packages, pins):
    # This project has only the observer on its development classpath.
    project = ROOT / 'build/patch-smoke' / loader / version
    for directory in [project / 'versions/common', project / 'versions' / version / 'common']:
        directory.mkdir(parents=True, exist_ok=True)
    module = project / 'versions' / version / loader / 'src/main'
    resources = module / 'resources'
    copy(TEMPLATE / 'PatchMixin.java', module / 'java/siu/qa/PatchMixin.java')
    copy(TEMPLATE / 'siu_patch_probe.mixins.json', resources / 'siu_patch_probe.mixins.json')
    if loader == 'fabric':
        copy(TEMPLATE / 'fabric.mod.json', resources / 'fabric.mod.json')
    else:
        copy(TEMPLATE / 'neoforge.mods.toml', resources / 'META-INF/neoforge.mods.toml')
    copy(TEMPLATE / 'build.gradle.kts', project / 'build.gradle.kts')
    copy(TEMPLATE / 'launch.gradle', project / 'launch.gradle')
    plugins = (ROOT / 'settings.gradle.kts').read_text().split('rootProject.name =')[0]
    (project / 'settings.gradle.kts').write_text(plugins + f'''
rootProject.name = "patch-smoke"
prism {{
    sharedCommon("versions/common")
    version("{version}") {{
        common()
        {loader}()
    }}
}}
''')
    game = project / 'versions' / version / loader / 'build/patch-client'
    mods = game / 'mods'
    mods.mkdir(parents=True, exist_ok=True)
    (game / 'options.txt').write_text("onboardAccessibility:false\nlang:en_us\n")
    for family in ('controller', 'yacl'):
        pin = pins[family]
        with urlopen(pin['url'], timeout=90) as request:
            body = request.read()
        if hashlib.sha512(body).hexdigest() != pin['sha512']:
            raise RuntimeError(f"Unexpected {family} artifact")
        (mods / f'{family}.jar').write_bytes(body)
    for path, sha in packages.items():
        installed = mods / path.name
        copy(path, installed)
        if digest(installed) != sha:
            raise RuntimeError(f"Different artifact for {version}: {installed}")
        print(version, installed.name, sha, flush=True)
    log = REPORT / f'{version}-{loader}.log'
    with log.open('w') as stream:
        run = subprocess.run([str(ROOT / 'gradlew'), '-p', str(project), '--no-daemon',
                              '--max-workers=2', '--console=plain', f'-Pgame={version}', f'-Ploader={loader}',
                              f':{version}:{loader}:runClient'], stdout=stream,
                             stderr=subprocess.STDOUT, timeout=720)
    output = log.read_text(errors='replace')
    if run.returncode or not any(
            line.endswith(f"SIU_PATCH_READY {version}") for line in output.splitlines()):
        print(output[-5600:])
        raise RuntimeError(f'Client failed to reach the title screen on {version} {loader}')
    print(f'Client ready on {version} {loader}', flush=True)


if __name__ == '__main__':
    loader = sys.argv[1]
    pins = next(p for p in json.loads((ROOT / 'controlify/targets.json').read_text())['targets']
                if p['minecraft'] == '26.4' and p['loader'] == loader)
    packages = {path: digest(path) for path in (ROOT / 'dist').glob('*/*.jar')}
    if len(packages) != 3:
        raise RuntimeError(f'Expected one JAR per family, found {list(packages)}')
    for path in packages:
        check_registrations(path, loader)
    for patch in ('26.4', '26.4.1'):
        launch(patch, loader, packages, pins)
