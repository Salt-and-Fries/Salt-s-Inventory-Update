"""Twilight Forest's uncrafting table, including its overlaid ingredient grid."""
from . import pack

PROFILES = {"1.21.1": ("atm10", "4.8.3345"), "26.1.2": ("atm11", "4.9.4068")}
BLOCKS = {"tf-uncraft": "twilightforest:uncrafting_table"}
FRAMES = set(BLOCKS)
CHECKS = {"tf-uncraft-" + suffix for suffix in
          ("menu-type", "api-definition", "captured-session", "session-closed", "slots")}
CHECKS.update(f"tf-{control}-{direction}-authority" for control in ("disassemble", "part", "assemble")
              for direction in ("next", "prev"))


def stage(version, game):
    source, release = PROFILES[version]
    lock = pack.read_lock(source)
    pin, = (entry for entry in lock["files"] if entry["project"] == 227639)
    pack.download(pin, game)
    return lock["neoforge"], {"twilightforest": release}, {"files": [pin]}
