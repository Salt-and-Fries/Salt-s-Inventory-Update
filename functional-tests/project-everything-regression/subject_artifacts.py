"""Keep runtime evidence tied to both exact shipping subjects."""
from pathlib import Path
import hashlib, sys
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
from project_versions import filename

def subject_signature(artifacts):
    return {a['family']:(a.get('filename'),a.get('sha256')) for a in artifacts if a.get('family') in {'core','compatibility'}}

def current_subjects(target):
    mc, loader = target.split('/')
    names = {family: filename(family, mc, loader) for family in ('core', 'compatibility')}
    return {family:(name,hashlib.sha256((ROOT/'dist'/family/name).read_bytes()).hexdigest()) for family,name in names.items()}

def subjects_match(artifacts,expected):
    actual=subject_signature(artifacts)
    return set(actual)=={'core','compatibility'} and actual==expected
