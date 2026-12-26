"""Add the tested JEI catalog to staged menu and filter profiles."""

import json
from pathlib import Path

from . import pack


def stage(version, game, expected, receipt):
    """Exercise the original JEI handlers in the hosted windows, alongside the physical samples."""
    if version == "1.20.1":
        from . import fabric, forge
        pin = forge.JEI
        path = game / "mods" / pin["filename"]
        fabric.download(pin, path)
        receipt["artifacts"] = forge.artifacts(game, receipt["files"]) + [{
            "coordinate": f"maven.modrinth:{pin['project_id']}:{pin['version_id']}",
            "filename": path.name, "path": str(path), "sha512": pin["sha512"]}]
        expected["jei"] = "15.20.0.127"
        return
    if version == "26.3":
        fixture = json.loads(Path(__file__).with_name("occultism.json").read_bytes())[version]
        expected.update({name: fixture["mods"][name] for name in ("jei", "mezz_config")})
    else:
        source, jei, config = {"1.21.1": ("atm10", "19.76.1.484", "0.7.5"),
                               "26.1.2": ("atm11", "29.54.0.123", "0.7.6")}[version]
        fixture = pack.read_lock(source)
        expected.update(jei=jei, mezz_config=config)
    pins = {pin["project"]: pin for pin in fixture["files"]}
    for project in (238222, 1689768):
        pack.download(pins[project], game)
        receipt.setdefault("files", []).append(pins[project])
