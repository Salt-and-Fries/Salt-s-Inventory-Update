"""Repeat the headless microbenchmarks after a full build. Requires JDK 21+."""
import argparse
import os
from pathlib import Path
import subprocess
import tempfile

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
CLASSES = 'build/classes/java/main'


def measure(paths, probes, jdk):
    with tempfile.TemporaryDirectory(prefix="siu-timing-") as work:
        classpath = os.pathsep.join(map(str, [work, *paths]))
        sources = [HERE / (name.split('.')[-1] + '.java') for name in probes]
        subprocess.run([jdk / 'javac', '-d', work, '-cp', classpath, *sources], check=True)
        for probe in probes:
            subprocess.run([jdk / 'java', '-cp', classpath, probe], check=True)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--baseline', type=Path, help='Previous dist directory for the HUD and controller comparison')
    parser.add_argument('--jdk', type=Path, default=os.environ.get('JAVA_HOME'))
    args = parser.parse_args()
    if not args.jdk:
        parser.error('Set JAVA_HOME or supply --jdk')
    jdk = args.jdk / 'bin'
    probes = ['HudProbe', 'OrderCost']
    if args.baseline:
        print('Baseline 1.20.1 Fabric', flush=True)
        jars = []
        for module in ['core', 'controlify']:
            jar, = (args.baseline / module).glob('*-1.20.1-Fabric-*.jar')
            jars.append(jar)
        measure(jars, probes, jdk)
    print('Current build', flush=True)
    roots = ['versions/common', 'versions/1.20.1/fabric', 'compatibility/versions/1.20.1/fabric', 'controlify/model']
    measure([ROOT / r / CLASSES for r in roots], probes + [
        'com.salts_inventory_update.client.SnapshotProbe',
        'com.salts_inventory_update.compat.toms_storage.client.ProjectionProbe'], jdk)
