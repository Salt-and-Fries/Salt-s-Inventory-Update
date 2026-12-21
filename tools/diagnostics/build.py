"""Build the temporary Fabric 1.20.1 diagnostics mod using locally cached mappings/libraries."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
HOME = Path.home()
CACHE = HOME / '.gradle/caches'
JAVA = Path('C:/Program Files/Microsoft/jdk-21.0.10.7-hotspot/bin/java.exe')
BUILD = ROOT / 'build/siu-diagnostics'
OUTPUT = ROOT / 'output/diagnostics'
VERSION = '0.2.0'


def arg(value):
    return '"' + str(value).replace('\\', '/').replace('"', '\\"') + '"'


def main():
    BUILD.mkdir(parents=True, exist_ok=True)
    OUTPUT.mkdir(parents=True, exist_ok=True)
    cp = json.loads((ROOT / 'build/remaining-ui-audit/gameplay/1.20.1-fabric-native-ag02/staged-artifacts.json').read_text())['runtimeClasspath']
    sources = sorted((Path(__file__).parent / 'src').rglob('*.java'))
    mappings = CACHE / 'fabric-loom/1.20.1/loom.mappings.1_20_1.layered+hash.2198-v2/mappings.tiny'
    # Only this fixed-version helper uses intermediary-targeted observer injections.
    # Ordinary Java symbols are remapped below; annotation method strings need explicit mappings.
    methods = {}
    target = False
    for line in mappings.read_text(encoding='utf-8').splitlines():
        parts = line.split('\t')
        # Implementations inherit these names from ClientGamePacketListener in this mapping.
        if parts[0] == 'c':
            target = parts[-1] == 'net/minecraft/network/protocol/game/ClientGamePacketListener'
        elif target and len(parts) >= 6 and parts[1] == 'm' and parts[-1] in ('handleContainerSetSlot', 'handleContainerContent', 'handleOpenScreen', 'handleContainerClose'):
            assert parts[-1] not in methods or methods[parts[-1]] == parts[-2], parts[-1]
            methods[parts[-1]] = parts[-2]
    # A content-keyed classes directory prevents stale class files entering the artifact.
    digest = hashlib.sha256(b''.join(s.read_bytes() for s in sources)).hexdigest()
    classes = BUILD / digest[:12] / 'classes'
    classes.mkdir(parents=True, exist_ok=True)
    generated = []
    for source in sources:
        text = source.read_text(encoding='utf-8')
        if source.name == 'PacketTraceMixin.java':
            for name in ('handleContainerSetSlot', 'handleContainerContent', 'handleOpenScreen', 'handleContainerClose'):
                assert name in methods, name
                text = text.replace('method = "' + name + '"', 'method = "' + methods[name] + '"')
        dest = classes.parent / 'source' / source.relative_to(Path(__file__).parent / 'src')
        dest.parent.mkdir(parents=True, exist_ok=True); dest.write_text(text, encoding='utf-8'); generated.append(dest)
    args = ['--release', '17', '-proc:none', '-encoding', 'UTF-8', '-cp', os.pathsep.join(cp), '-d', classes, *generated]
    argfile = BUILD / 'javac.args'
    argfile.write_text('\n'.join(map(arg, args)), encoding='utf-8')
    subprocess.run([str(JAVA.with_name('javac.exe')), '@' + str(argfile)], cwd=ROOT, check=True)
    named = BUILD / 'diagnostics-named.jar'
    with zipfile.ZipFile(named, 'w', zipfile.ZIP_DEFLATED) as jar:
        for path in sorted(classes.rglob('*.class')):
            jar.write(path, path.relative_to(classes).as_posix())
        jar.writestr('fabric.mod.json', json.dumps(dict(schemaVersion=1, id='siu_diagnostics', version=VERSION,
            name='SIU Diagnostics (Temporary)', description='Bounded local interaction history plus on-demand read-only snapshots. Remove after troubleshooting.',
            environment='client', entrypoints={'client': ['com.siu_diagnostics.SiuDiagnostics']},
            mixins=['siu_diagnostics.mixins.json'],
            depends={'minecraft': '1.20.1', 'java': '>=17', 'fabricloader': '>=0.14.24', 'fabric-api': '*'})))
        jar.writestr('siu_diagnostics.mixins.json', json.dumps(dict(required=False, minVersion='0.8',
            package='com.siu_diagnostics.mixin', compatibilityLevel='JAVA_17', client=['PacketTraceMixin'], injectors={'defaultRequire': 0})))
        jar.write(Path(__file__).parent / 'README.md', 'DIAGNOSTICS-README.md')
    modules = CACHE / 'modules-2/files-2.1'
    tiny = next(p for p in (modules / 'net.fabricmc/tiny-remapper/0.14.1').glob('*/*.jar') if not p.name.endswith(('-sources.jar', '-javadoc.jar')))
    mappingio = next(p for p in (modules / 'net.fabricmc/mapping-io/0.8.0').glob('*/*.jar') if not p.name.endswith(('-sources.jar', '-javadoc.jar')))
    remappercp = [str(tiny), str(mappingio)] + [p for p in cp if 'org.ow2.asm' in p]
    minecraft = next(p for p in cp if Path(p).name.startswith('minecraft-merged-'))
    output = OUTPUT / f'siu-diagnostics-1.20.1-fabric-{VERSION}.jar'
    subprocess.run([str(JAVA), '-cp', os.pathsep.join(remappercp), 'net.fabricmc.tinyremapper.Main',
        str(named), str(output), str(mappings), 'named', 'intermediary', minecraft], cwd=ROOT, check=True)
    with zipfile.ZipFile(output) as jar:
        assert jar.testzip() is None
        assert json.loads(jar.read('fabric.mod.json'))['id'] == 'siu_diagnostics'
        for name in jar.namelist():
            if name.endswith('.class'):
                assert int.from_bytes(jar.read(name)[6:8], 'big') == 61, 'Must support Java 17'
    (OUTPUT / 'build-info.json').write_text(json.dumps(dict(jar=str(output), sha256=hashlib.sha256(output.read_bytes()).hexdigest(),
        source_sha256=digest, java_target=17, minecraft='1.20.1', loader='fabric'), indent=2))
    (OUTPUT / 'README.md').write_bytes((Path(__file__).parent / 'README.md').read_bytes())
    print(output)


if __name__ == '__main__':
    main()
