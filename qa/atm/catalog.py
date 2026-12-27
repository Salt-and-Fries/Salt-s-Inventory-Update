"""Add the tested JEI catalog to staged menu and filter profiles."""

import json
from pathlib import Path

from . import pack


def stage(version, game, expected, receipt):
    """Exercise the original JEI handlers in the hosted windows, alongside the physical samples."""
    if version == "1.20.1":
        from . import fabric, forge
        if "artifacts" not in receipt:
            receipt["artifacts"] = forge.artifacts(game, receipt["files"])
        receipt["artifacts"].append(fabric.artifact(forge.JEI, game))
        expected["jei"] = "15.20.0.127"
        return
    if version == "1.21.11":
        from . import fts
        for pin in fts.pins(version):
            if pin["project"] in (238222, 1689768):
                pack.download(pin, game)
                receipt["files"].append(pin)
        expected.update({mod: fts.PROFILES[version][1][mod] for mod in ("jei", "mezz_config")})
        return
    if version in ("26.2", "26.3"):
        fixture = json.loads(Path(__file__).with_name("occultism.json").read_bytes())[version]
        expected.update({name: fixture["mods"][name] for name in ("jei", "mezz_config")})
    else:
        source, jei, config = {"1.21.1": ("atm10", "19.76.1.484", "0.7.5"),
                               "26.1.2": ("atm11", "29.54.0.123", "0.7.6")}[version]
        fixture = pack.read_lock(source)
        expected.update(jei=jei, mezz_config=config)
    pins = {pin["project"]: pin for pin in fixture["files"]}
    # JEI 30.42.0.236 embeds mezz_config 0.6.6. Other fixtures install it separately.
    for project in ((238222,) if version == "26.2" else (238222, 1689768)):
        pack.download(pins[project], game)
        receipt.setdefault("files", []).append(pins[project])
