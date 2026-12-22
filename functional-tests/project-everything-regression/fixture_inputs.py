"""Ordered cohort selection and checksum-verified third-party fixture inputs."""
import hashlib
from pathlib import Path
import http.client
import re
import time
import tempfile
import urllib.request
from urllib.parse import unquote, urlsplit


BASE = {
    '1.20.1/fabric': ['1201-fabric-inventory-batch-v2', '1201-fabric-specialized-v1', '1201-fabric-themed-v1', '1201-fabric-create-ae2-v1'],
    '1.20.1/forge': ['1201-forge-inventory-batch-v2', '1201-forge-themed-v1', '1201-forge-create-ae2-v1'],
    '1.21.1/fabric': ['1211-fabric-inventory-batch-v1', '1211-fabric-specialized-v3', '1211-fabric-themed-v1'],
    '1.21.1/neoforge': ['1211-neoforge-inventory-batch-v1', '1211-neoforge-themed-v3'],
    '1.21.11/fabric': ['12111-fabric-inventory-batch-no-guard-v3'],
    '1.21.11/neoforge': ['12111-neoforge-inventory-batch-v2'],
    '26.1.2/fabric': ['2612-fabric-inventory-batch-no-bumblezone-v2', '2612-fabric-inventory-tail-v1', '2612-fabric-native-machines'],
    '26.1.2/neoforge': ['2612-neoforge-inventory-tail-v1'],
    '26.2/fabric': ['262-fabric-inventory-tail-v1'],
    '26.2/neoforge': ['262-neoforge-inventory-tail-v1'],
    '26.3/fabric': ['263-fabric-inventory-tail-v2', '263-fabric-actions'],
    '26.3/neoforge': ['263-neoforge-inventory-batch'],
}

# Order from the reviewed additional and coverage-fill catalogues. Selection
# tests need cohort IDs, never an output directory from a prior campaign.
REVIEWED = {
    '1.20.1/fabric': [
        'regression-recent-04-1201-fabric',
        'regression-recent-16-1201-fabric',
        '1201-fabric-prominent-shop-tail-v1',
        'regression-techreborn-current-1201-fabric',
        'regression-fill-1201-fabric-remaining-inventory-tail-v1',
    ],
    '1.20.1/forge': [
        'regression-recent-05-1201-forge',
        'regression-recent-17-1201-forge',
        '1201-forge-remaining-reviewed-tail-v1',
        'regression-1.20.1-forge-siu-ssn-implemented-06',
        'regression-fill-1201-forge-specialized-v2',
    ],
    '1.21.1/fabric': [
        'regression-recent-00-1211-fabric',
        'regression-recent-02-1211-fabric',
        'regression-recent-08-1211-fabric',
        'regression-recent-12-1211-fabric',
        'regression-recent-18-1211-fabric',
        'regression-fill-1211-fabric-remaining-inventory-tail-v2',
        'regression-fill-1211-fabric-create-and-ae2-v1',
    ],
    '1.21.1/neoforge': [
        'regression-recent-01-1211-neoforge',
        'regression-recent-03-1211-neoforge',
        'regression-recent-06-1211-neoforge',
        'regression-recent-09-1211-neoforge',
        'regression-recent-10-1211-neoforge',
        'regression-recent-11-1211-neoforge',
        'regression-recent-19-1211-neoforge',
        'regression-recent-20-1211-neoforge',
        'regression-1.21.1-neoforge-integrated-mi-refine03',
        'regression-1.21.1-neoforge-integrated-ssn-implemented-04',
        'regression-fill-1211-neoforge-create-and-ae2-v4',
        'regression-fill-1211-neoforge-specialized-v3',
        'regression-fill-1211-neoforge-remaining-reviewed-v2',
    ],
    '1.21.11/fabric': [
        'regression-fill-12111-fabric-inventory-batch-v2',
    ],
    '26.1.2/fabric': [
        'regression-recent-13-2612-fabric',
        'regression-fill-2612-fabric-inventory-batch',
    ],
    '26.1.2/neoforge': [
        'regression-recent-07-2612-neoforge',
        'regression-recent-21-2612-neoforge',
        'regression-26.1.2-neoforge-integrated-ssn-implemented-04',
    ],
    '26.2/fabric': [
        'regression-recent-14-262-fabric',
        'regression-fill-262-fabric-inventory-batch',
    ],
    '26.3/fabric': [
        'regression-recent-15-263-fabric',
        'regression-fill-263-fabric-inventory-tail-v1',
    ],
}


def fixture_matrix(catalogues=None):
    """Release runners supply their own mandatory catalogues to preserve provenance."""
    matrix = {target: list(names) for target, names in BASE.items()}
    if catalogues is None:
        catalogues = [[dict(target=k, fixture=n) for k, names in REVIEWED.items() for n in names]]
    for catalogue in catalogues:
        for row in catalogue:
            names = matrix.setdefault(row['target'], [])
            if row['fixture'] not in names:
                names.append(row['fixture'])
    return matrix


def pinned_download(url, sha512):
    """Fetch only reviewed HTTPS inputs. No partial archive becomes a cache entry."""
    parsed = urlsplit(url)
    name = Path(unquote(parsed.path)).name
    if parsed.scheme != 'https' or not name.endswith('.jar') or not re.fullmatch('[0-9a-f]{128}', sha512):
        raise ValueError(f'Invalid fixture pin for {name}')
    folder = Path(__file__).resolve().parents[2] / 'build' / 'qa-test-inputs' / sha512
    folder.mkdir(parents=True, exist_ok=True)
    target = folder / name

    def verify(path):
        with path.open('rb') as handle:
            if hashlib.file_digest(handle, 'sha512').hexdigest() != sha512:
                raise ValueError(f'Unexpected bytes for {name}')

    if target.exists():
        verify(target)
        return target

    # Maven Central has a second, independent endpoint on the hosted runner.
    mirror = url.replace('repo.maven.apache.org/maven2/', 'maven-central.storage-download.googleapis.com/maven2/')
    if parsed.hostname == 'cdn.modrinth.com':
        mirror = url.replace('cdn.modrinth.com/', 'cdn-raw.modrinth.com/')
    with tempfile.TemporaryDirectory(dir=folder) as temp:
        staged = Path(temp) / name
        for attempt, endpoint in enumerate((url, mirror, url)):
            request = urllib.request.Request(endpoint, headers={'User-Agent': 'Salt-and-Fries/Salt-s-Inventory-Update QA'})
            try:
                with urllib.request.urlopen(request, timeout=45) as source, staged.open('wb') as out:
                    while chunk := source.read(1024 * 1024):
                        out.write(chunk)
                        if out.tell() > 128 * 1024 * 1024:
                            raise ValueError(f'Oversized fixture input {name}')
                verify(staged)
            except (OSError, http.client.HTTPException, ValueError):
                if attempt == 2:
                    raise
                time.sleep(2 ** attempt)
            else:
                staged.replace(target)
                break
    return target
