"""Exercise FastWorkbench's native setting and recipe outputs in isolation."""

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PANES = ("fastbench-character", "fastbench-crafting", "fastbench-furnace")
FRAMES = {pane + suffix for pane in PANES for suffix in ("", "-restored")} | {"crafting-output", "furnace-output", "fastbench-character-output"}
CHECKS = {pane + "-" + check for pane in PANES for check in (
    "suppressed", "inert", "restored", "opens", "closes", "reset",
)} | {"crafting-consumes-four-planks", "furnace-server-result", "fastbench-character-consumed"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[288885], pins[283644]]
    for pin in files:
        pack.download(pin, game)
    legacy = version == "1.21.1"
    expected = {"fastbench": "9.1.3" if legacy else "10.0.0", "placebo": "9.9.4" if legacy else "10.0.2"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
