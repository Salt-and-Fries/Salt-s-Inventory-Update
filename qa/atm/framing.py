"""Open real FramedBlocks storage and both saws from a clean pack install."""
from . import ae2, pack

PACKS = {"1.21.1": ("atm10", "10.6.3"), "26.1.2": ("atm11", "11.4.1")}
PROFILES = (*PACKS, "1.20.1")
FORGE = {"project": 441647, "file": 7386520, "path": "mods/FramedBlocks-9.4.3.jar", "size": 4251314,
         "sha512": "19a098bbf9ee7ee39f6b785bbce5f87b9dca58a491fa16eba2f38cfa106f37ee"
                   "90c1ce56686a50adef8f5d3086e3c22a6127ed02bdf3f80d57297c8f7c1b49fc"}
BLOCKS = {"fb-chest": "framedblocks:framed_chest",
          "fb-secret": "framedblocks:framed_secret_storage",
          "fb-double": "framedblocks:framed_chest",
          "fb-saw": "framedblocks:framing_saw",
          "fb-powered": "framedblocks:powered_framing_saw"}
POWERED = {"fb-selected", "fb-cleared", "fb-sawn"}
FRAMES = {"fb-pick", "fb-back", "fb-short", "fb-assembled"} | POWERED
CHECKS = {"fb-" + stage + "-authority" for stage in (
    "pick", "back", "slabs", "denied", "short", "assembled", "crafted", "sample", "selected", "sample-back",
    "cleared", "again", "reselected", "restored", "cube", "sawn", "taken")}
STATES = FRAMES


def blocks(version):
    return {name: block for name, block in BLOCKS.items() if name != "fb-double" or version != "1.20.1"}


def checks(labels):
    return {name + "-" + suffix for name in labels
            for suffix in ("menu-type", "api-definition", "captured-session", "session-closed", "slots")}


def stage(version, game, encoder=False):
    if version == "1.20.1":
        pack.download(FORGE, game)
        return "47.4.0", {"framedblocks": "9.4.3"}, {"files": [FORGE]}
    source, release = PACKS[version]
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
