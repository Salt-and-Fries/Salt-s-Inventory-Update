"""The actual pack title and resource reload layouts, before joining the gameplay world."""

import json
from pathlib import Path
import shutil
from tempfile import TemporaryDirectory

from . import pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = {"1.20.1": "atm10", "1.21.1": "atm10", "26.1.2": "atm11"}
MODULES = {"fancymenu": 367706, "drippyloadingscreen": 511770, "konkrete": 410295, "melody": 938643}
SCREENS = dict.fromkeys(("front-title", "front-hover", "front-return", "front-language-hover", "front-reloaded"),
                        "net.minecraft.client.gui.screens.TitleScreen")
SCREENS["front-options"] = "net.minecraft.client.gui.screens.options.OptionsScreen"
SCREENS["front-language"] = "net.minecraft.client.gui.screens.options.LanguageSelectScreen"
SCREENS["front-loading"] = "de.keksuccino.drippyloadingscreen.customization.DrippyOverlayScreen"
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"front-scale", "front-joined", "front-language-return"}


def screens(version):
    if version == "1.20.1":
        return {label: screen.replace(".screens.options.", ".screens.") for label, screen in SCREENS.items()}
    return SCREENS


def configure_port(version, game):
    lock = pack.read_lock("atm10" if version.startswith("1.") else "atm11")
    configure(lock, game)
    return lock["export"]


def configure(lock, game):
    # Reuse manifest validation and archive path, size and collision checks. Never
    # install the export's unrelated scripts, third-party JARs or resource packs.
    with TemporaryDirectory(dir=game.parent) as tmp:
        root = Path(tmp)
        export = lock["export"]
        pack.download(export, root)
        tree = root / "overrides"
        pack.unpack(root / export["path"], tree, lock)
        config = Path("config/fancymenu")
        shutil.copytree(tree / config, game / config)


def stage(version, game):
    if version == "1.20.1":
        # Forge already has an independent bundle comparison, without title mods.
        from . import bindings, fabric
        pins = PINS[version] | {"konkrete": bindings.PINS[version]["konkrete"]}
        return (bindings.PROFILES[version], {mod: pin["release"] for mod, pin in pins.items()},
                {"artifacts": [fabric.artifact(pin, game) for pin in pins.values()]})
    lock = pack.read_lock(PROFILES[version])
    files, expected = [], {}
    for mod, project in MODULES.items():
        pin, = [record for record in lock["files"] if record["project"] == project]
        prefix, release = Path(pin["path"]).name.split("_MC_", 1)[0].rsplit("_neoforge_", 1)
        if prefix != mod:
            raise pack.StageError(f"Unexpected {mod} artifact")
        pack.download(pin, game)
        files.append(pin)
        expected[mod] = release
    configure(lock, game)
    return lock["neoforge"], expected, {"artifacts": files, "config": "config/fancymenu", "export": lock["export"]}
