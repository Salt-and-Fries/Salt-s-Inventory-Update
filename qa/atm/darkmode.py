"""Exercise ATM10 offsets and the publisher defaults on other Dark Mode Everywhere ports."""
import json
import tempfile
from pathlib import Path
from zipfile import ZipFile

from . import fabric, pack


PROFILES = {"1.20.1": "1.20.1-1.2.4", "1.21.1": "1.21.1-1.4.0", "26.1.2": "26.1.2-2.0.0"}
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
FRAMES = {"darkmode-native", "darkmode-native-dark", "darkmode-dark", "darkmode-light",
          "darkmode-less-perfect", "darkmode-toasted",
          "darkmode-overlap", "darkmode-restored"}
CHECKS = {"darkmode-native-button", "darkmode-native-hover", "darkmode-native-cycle",
          "darkmode-attached", "darkmode-hover", "darkmode-right-click", "darkmode-reset",
          "darkmode-second-shader", "darkmode-third-shader", "darkmode-dark-control-contrast",
          "darkmode-less-perfect-control-contrast", "darkmode-toasted-control-contrast", "darkmode-light-control-contrast",
          "darkmode-move", "darkmode-cycle", "darkmode-exclusions", "darkmode-persistence",
          "darkmode-overlapping", "darkmode-cleanup", "darkmode-panel-shading"}


def stage(version, game):
    release = PROFILES[version]
    if version != "1.21.1":
        return fabric.stage_single_port(version, game, PINS[version], "darkmodeeverywhere", release)
    lock = pack.read_lock("atm10")
    pin, = [e for e in lock["files"] if e["path"] == f"mods/darkmodeeverywhere-neoforge-{release}.jar"]
    pack.download(pin, game)
    config = Path("config/darkmodeeverywhere-client.toml")
    with tempfile.TemporaryDirectory() as temp:
        export = lock["export"]
        pack.download(export, Path(temp))
        with ZipFile(Path(temp) / export["path"]) as archive:
            (game / config).parent.mkdir()
            (game / config).write_bytes(archive.read("overrides/" + config.as_posix()))
    return lock["neoforge"], {"darkmodeeverywhere": release}, {
        "source": "atm10", "files": [pin], "export": export, "config": config.as_posix(),
    }
