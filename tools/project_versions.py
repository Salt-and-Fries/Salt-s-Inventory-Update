"""Resolve the same release labels as the root Gradle build and both companion projects."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
PROPERTIES = dict(re.findall(r'^(\w+)=(\S+)$', (ROOT / 'gradle.properties').read_text(encoding='utf-8'), re.M))
CORE = re.search(r'^version = "([^"]+)"$', (ROOT / 'build.gradle.kts').read_text(encoding='utf-8'), re.M)[1]
MODULES = {'core': 'salts_inventory_update', 'compatibility': 'salts_inventory_compat',
           'controlify': 'salts_inventory_controlify'}
LOADERS = {'fabric': 'Fabric', 'forge': 'Forge', 'neoforge': 'NeoForge'}


def version(family, minecraft):
    if family == 'core':
        return PROPERTIES.get('coreVersion' + minecraft.replace('.', '_'), CORE)
    return PROPERTIES[family + 'Version']


def filename(family, minecraft, loader):
    return f'{MODULES[family]}-{minecraft}-{LOADERS[loader]}-{version(family, minecraft)}.jar'
