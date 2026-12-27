"""Exercise FastWorkbench's native setting and recipe outputs in isolation."""

from . import forge, pack


PROFILES = {"1.20.1": "forge", "1.21.1": "atm10", "26.1.2": "atm11"}
PANES = ("fastbench-character", "fastbench-crafting", "fastbench-furnace")
FRAMES = {pane + suffix for pane in PANES for suffix in ("", "-restored")} | {"crafting-output", "furnace-output", "fastbench-character-output"}
CHECKS = {pane + "-" + check for pane in PANES for check in (
    "suppressed", "inert", "restored", "pixels", "opens", "closes", "reset",
)} | {"crafting-consumes-four-planks", "furnace-server-result", "fastbench-character-consumed"}
CHECKS.update("fastbench-crafting-" + phase + "-server" for phase in ("blocked", "split", "craft"))


def stage(version, game):
    if version == "1.20.1":
        pins = [forge.PLACEBO, {
            "project": 288885, "file": 5101229, "path": "mods/FastWorkbench-1.20.1-8.0.4.jar", "size": 28188,
            "sha512": "c30dccece03fa9fa8de7bf0ec3b4988e7b2b0c214b5ab2142f13bcdced89c4ca"
                      "8509244b9767df0903d55776ae2ada29b483af8dec649339b3f0c687ea18df76"}]
        for pin in pins:
            pack.download(pin, game)
        return "47.4.0", {"fastbench": "8.0.4", "placebo": "8.6.3"}, {"files": pins}
    lock = pack.read_lock(PROFILES[version])
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[288885], pins[283644]]
    for pin in files:
        pack.download(pin, game)
    legacy = version == "1.21.1"
    expected = {"fastbench": "9.1.3" if legacy else "10.0.0", "placebo": "9.9.4" if legacy else "10.0.2"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
