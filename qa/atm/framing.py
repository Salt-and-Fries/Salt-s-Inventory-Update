"""Open real FramedBlocks storage and both saws from a clean pack install."""
from . import ae2, pack

PROFILES = {"1.21.1": ("atm10", "10.6.3"), "26.1.2": ("atm11", "11.4.1")}
BLOCKS = {"fb-chest": "framedblocks:framed_chest",
          "fb-secret": "framedblocks:framed_secret_storage",
          "fb-double": "framedblocks:framed_chest",
          "fb-saw": "framedblocks:framing_saw",
          "fb-powered": "framedblocks:powered_framing_saw"}
FRAMES = set(BLOCKS)


def checks(labels):
    return {name + "-" + suffix for name in labels
            for suffix in ("menu-type", "api-definition", "captured-session", "session-closed", "slots")}


STATES = {"fb-pick", "fb-back"}
CHECKS = checks(FRAMES) | {label + "-authority" for label in STATES}
FRAMES.update(STATES)


def stage(version, game, encoder=False):
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    projects = [441647]
    expected = {"framedblocks": release}
    if encoder:
        projects.extend([223794, 1173950])
        expected.update({mod: ae2.PINS[version][1][mod] for mod in ("ae2", "guideme")})
    files = []
    for project in projects:
        pin, = (entry for entry in lock["files"] if entry["project"] == project)
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"files": files}
