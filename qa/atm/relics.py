"""Exercise the ATM10 Astral Satchel's original inventory overlay and packet actions."""

from . import pack


PROFILES = {"1.21.1": "atm10"}
FRAMES = {"relics-open", "relics-filled", "relics-hovered", "relics-dragged"}
CHECKS = {"relics-locked", "relics-real-hit", "relics-outside-hit", "relics-deposited-server",
          "relics-drag-release", "relics-withdrawn-server", "relics-quick-server",
          "relics-cancelled", "relics-clean", "relics-final-server"}


def stage(version, game):
    source = PROFILES[version]
    lock = pack.read_lock(source)
    pins = {e["project"]: e for e in lock["files"]}
    files = [pins[project] for project in (445274, 916747, 309927)]
    for pin in files:
        pack.download(pin, game)
    expected = {"relics": "0.12.14", "octolib": "0.6.3.3", "curios": "9.6.1+1.21.1"}
    return lock["neoforge"], expected, {"source": source, "files": files}
