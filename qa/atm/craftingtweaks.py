"""Real Crafting Tweaks with the Balm and bundled Kuma versions in each pack."""
from . import pack

PROFILES = {"1.21.1": ("atm10", "21.1.11", "21.0.68"), "26.1.2": ("atm11", "26.1.2.4", "26.1.2.16")}
ACTIONS = {"table-balance", "table-rotate", "table-clear"}
FRAMES = ACTIONS | {"table-workbench", "table-seed"}
CHECKS = {label + "-server" for label in ACTIONS} | {
    "table-incompatible-server", "table-craft-stack-server", "table-full-server",
    "table-workbench-captured-session", "table-workbench-session-closed", "table-workbench-window-size-positive"}


def stage(version, game):
    source, mod, balm = PROFILES[version]
    expected = {"craftingtweaks": mod, "balm": balm}
    lock = pack.read_lock(source)
    files = []
    for name, release in expected.items():
        pin, = [f for f in lock["files"] if f["path"] == f"mods/{name}-neoforge-{version}-{release}.jar"]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
