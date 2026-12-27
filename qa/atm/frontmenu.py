"""The actual pack title and resource reload layouts, before joining the gameplay world."""

from pathlib import Path
import shutil
from tempfile import TemporaryDirectory

from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
MODULES = {"fancymenu": 367706, "drippyloadingscreen": 511770, "konkrete": 410295, "melody": 938643}
SCREENS = dict.fromkeys(("front-title", "front-hover", "front-return", "front-language-hover", "front-reloaded"),
                        "net.minecraft.client.gui.screens.TitleScreen")
SCREENS["front-options"] = "net.minecraft.client.gui.screens.options.OptionsScreen"
SCREENS["front-language"] = "net.minecraft.client.gui.screens.options.LanguageSelectScreen"
SCREENS["front-loading"] = "de.keksuccino.drippyloadingscreen.customization.DrippyOverlayScreen"
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"front-scale", "front-joined", "front-language-return"}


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
