"""Real Living Things cargo, both ground and mounted access, and invalidation."""
import json
from pathlib import Path

from . import fabric, pack, patchouli

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
CARGO = {"elephant", "elephant-loaded", "elephant-mounted"}
FRAMES = CARGO | {"elephant-player", "blaze-hud", "blaze-gear", "blaze-clear", "living-lexicon"}
CHECKS = {"elephant-" + step for step in (
    "spawn", "saddle", "equip", "chest", "crouch", "open", "inventory", "pick", "store", "verify",
    "distance", "close", "mount", "key", "kill", "dead", "invalidate")}
CHECKS.update({"blaze-hud", "blaze-gear", "blaze-clear", "living-book-equip", "living-lexicon", "living-book-return"})
GEAR_FRAMES = {"soul-hud", "soul-gear", "soul-clear", "caelus-wear", "caelus-remove"}
GEAR_CHECKS = GEAR_FRAMES | {"auroras-reload-key", "soul-close", "caelus-ready", "caelus-inventory", "caelus-wear-server", "caelus-remove-server",
                             "caelus-close"}
FORGE_GEAR = (
    (1105290, 6040671, "Auroras-1.20.1-1.6.2.jar", 2119153,
     "41a678484369764a2acbd98ae153b0eb104a8e201cd5600dd1cd5b31ec4d94d72266044102c2d82273ddbd8c089cd854a18d6b1366ffa1e2aa403b58ecf5cfce"),
    (656551, 4576018, "blueflame-1.20.0-1.0.3.jar", 26618,
     "4b77f2568435e6a734abf60e7d3bdd95b426f317ae1d669fdb7e1b740652144e8fa30b1a600a6a9b23f13f0ce4edbf41e183f4658c2f255dd13161322228e7a9"),
    (308989, 5281700, "caelus-forge-3.2.0+1.20.1.jar", 40125,
     "c2cd101a569fc124a3c25b692cce5825ebfce908985532dba6cb694407da09404654c7c9877ac0295327eb3351fca1d3a6088ca23ef98f76d3eabf7ad4d7d5ff"),
)


def stage(version, game):
    if version == "1.21.1":
        runtime, expected, receipt = patchouli.stage(version, game)
        expected.update(livingthings="1.21.1-2.3.2", auroras="1.6.2", blueflame="1.21.1-1.1.1", caelus="7.0.1+1.21.1")
        pins = {entry["file"]: entry for entry in pack.read_lock("atm10")["files"]}
        gear = [pins[key] for key in (6040674, 5958721, 5694215)]
        for pin in gear:
            pack.download(pin, game)
        return runtime, expected, {"source": "atm10", "files": [*receipt["files"], *gear],
                                   "artifacts": [fabric.artifact(PINS[version]["neoforge"], game)]}
    if version == "1.20.1":
        runtime, expected, receipt = fabric.stage_single_port(version, game, PINS[version], "livingthings", "1.20.1-2.3.1")
        expected.update(auroras="1.6.2", blueflame="1.20.0-1.0.3", caelus="3.2.0+1.20.1")
        for project, file, name, size, digest in FORGE_GEAR:
            pin = dict(project_id=str(project), version_id=str(file), filename=name, size=size,
                       sha512=digest, curseforge=True)
            receipt["artifacts"].append(fabric.artifact(pin, game))
        return runtime, expected, receipt
    return fabric.stage_single_port(version, game, PINS[version], "livingthings", f"{version}-2.3.2")
