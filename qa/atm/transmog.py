"""Compare Transmog's real table and inventory appearance under all three render settings."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 848032, "file": 6010596, "path": "mods/transmog-neoforge-1.6.0+1.21.1.jar",
        "size": 90605, "sha512": "88e22ab0edc0ea2b5f8d3399ede18a2975bbec4c1b8b02aa99a709136e34304e4cdc8ce6e02c425fcade75229f651f1e65d9213158c10ad485499b45e7927ba7"}
BLOCKS = {"transmog-table": "transmog:transmogrification_table"}
MODES = {"transmog-off", "transmog-world", "transmog-everywhere"}
FRAMES = MODES | set(BLOCKS) | {"transmog-preview", "transmog-used"}
CHECKS = {"transmog-table-captured-session", "transmog-table-session-closed", "transmog-registered",
          "transmog-owner", "transmog-preview-server", "transmog-output-server", "transmog-return-server",
          "transmog-equipped-server", "transmog-recovered", "transmog-closed", "transmog-model-change"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    if version == "26.1.2":
        release, = [entry for entry in lock["files"] if entry["project"] == 848032]
    else:
        release = PORT
    pack.download(release, game)
    expected = {"transmog": "1.6.0" if version == "1.21.1" else "1.8.0"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": [release]}
