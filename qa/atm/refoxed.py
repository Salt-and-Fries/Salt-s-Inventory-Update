"""Verify Inventory Tweaks ReFoxed using ATM10's real settings and its published 26.1.2 port."""
from pathlib import Path
import tempfile
from zipfile import ZipFile

from . import pack


PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
PORT = {"project": 976858, "file": 9833230, "path": "mods/invtweaks-26.1.2-1.4.0.jar", "size": 96723,
        "sha512": "0a36ee2070e17bfd00315f753feccbc19baa68e6f502e5d786d8de534010906351c204180f4cbe21724d1adc1cae4b2fa8c072b4283058294a9aa4515da2a5d9"}
FRAMES = {"refoxed-native", "refoxed-attached", "refoxed-moved", "refoxed-sorted",
          "chest", "refoxed-storage", "refoxed-quick-stacked"}
CHECKS = {"refoxed-lease", "refoxed-original", "refoxed-visible", "refoxed-move", "refoxed-cursor-preserved",
          "refoxed-click-synced", "refoxed-key-synced", "refoxed-middle-synced", "refoxed-creative-hidden",
          "refoxed-source-released", "refoxed-survival", "chest-captured-session", "refoxed-chest-config",
          "refoxed-chest-dispatched", "refoxed-chest-rejected", "refoxed-chest-sorted", "refoxed-deposit-synced",
          "refoxed-withdraw-synced", "refoxed-withdraw-all-synced", "refoxed-deposit-all-synced"}


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    release = f"{version}-1.4.0"
    if version == "1.21.1":
        pin, = [f for f in lock["files"] if f["path"] == f"mods/invtweaks-{release}.jar"]
        config = Path("config/invtweaks-client.toml")
        with tempfile.TemporaryDirectory() as temp:
            export = lock["export"]
            pack.download(export, Path(temp))
            with ZipFile(Path(temp) / export["path"]) as archive:
                (game / config).parent.mkdir(parents=True)
                (game / config).write_bytes(archive.read("overrides/" + config.as_posix()))
        receipt = {"source": "atm10", "export": export, "config": config.as_posix()}
    else:
        pin = PORT
        receipt = {"source": "curseforge-standalone", "config": "default"}
    pack.download(pin, game)
    return lock["neoforge"], {"invtweaks": release}, {**receipt, "files": [pin]}
