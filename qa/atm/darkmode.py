"""Exercise ATM10 offsets and the publisher defaults on other Dark Mode Everywhere ports."""
import json
from pathlib import Path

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
    export = lock["export"]
    config = pack.stage_client_config(export, game, "darkmodeeverywhere-client.toml")
    return lock["neoforge"], {"darkmodeeverywhere": release}, {
        "source": "atm10", "files": [pin], "export": export, "config": config,
    }
