"""Verify ReFoxed with ATM10 settings and the published Forge and 26.1.2 NeoForge builds."""
from pathlib import Path
import tempfile
from zipfile import ZipFile

from . import pack


PROFILES = {"1.20.1": "forge", "1.21.1": "atm10", "26.1.2": "atm11"}
FORGE = {"project": 976858, "file": 6816947, "path": "mods/invtweaks-1.20.1-1.2.2.jar", "size": 75049,
         "sha512": "8a3802b080a900f111d205f6ada25c05c86ea8069f0befe83ec5b428a42b1eac76eda81df26750c78a68a4971a539892025c6ec213c6371993f379b7b0fdcaeb"}
PORT = {"project": 976858, "file": 9833230, "path": "mods/invtweaks-26.1.2-1.4.0.jar", "size": 96723,
        "sha512": "0a36ee2070e17bfd00315f753feccbc19baa68e6f502e5d786d8de534010906351c204180f4cbe21724d1adc1cae4b2fa8c072b4283058294a9aa4515da2a5d9"}
FRAMES = {"refoxed-native", "refoxed-attached", "refoxed-moved", "refoxed-sorted",
          "chest", "refoxed-storage"}
CHECKS = {"refoxed-lease", "refoxed-original", "refoxed-visible", "refoxed-move", "refoxed-cursor-preserved",
          "refoxed-click-synced", "refoxed-key-synced", "refoxed-middle-synced", "refoxed-creative-hidden",
          "refoxed-source-released", "refoxed-survival", "chest-captured-session", "refoxed-chest-config",
          "refoxed-chest-dispatched", "refoxed-chest-rejected", "refoxed-chest-sorted", "refoxed-chest-synced",
          "refoxed-external-synced"}
QUICK_STACK_CHECKS = {"refoxed-deposit-synced", "refoxed-withdraw-synced", "refoxed-withdraw-all-synced",
                      "refoxed-deposit-all-synced", "refoxed-stale-sent", "refoxed-stale-preserved",
                      "refoxed-held-preserved", "refoxed-locked-anchor",
                      "refoxed-player-drop-synced", "refoxed-chest-drop-synced"}
GRIDS = {"refoxed-crafter", "refoxed-workbench"}
QUICK_STACK_CHECKS.update(grid + suffix for grid in GRIDS for suffix in
                          ("-captured-session", "-no-sort", "-guarded", "-synced", "-session-closed"))

OVERRIDE_MENUS = {"refoxed-hopper", "refoxed-dispenser"}
OVERRIDE_CHECKS = {menu + suffix for menu in OVERRIDE_MENUS for suffix in
                   ("-captured-session", "-configured", "-controls", "-synced", "-session-closed")}


def configure_overrides(game):
    # The two standalone profiles use a real GUI-specific range and a
    # menu-specific opt-out. Leave the ATM10 export and mixed profiles intact.
    # Forge 1.2.2 requires both endpoints even for a single slot (3-3).
    config = Path("config/invtweaks-client.toml")
    (game / config).parent.mkdir(parents=True, exist_ok=True)
    (game / config).write_text("""[[sorting.containerOverrides]]
containerClass = "net.minecraft.client.gui.screens.inventory.HopperScreen"
x = 151
y = 20
sortRange = "3-3,1-2"

[[sorting.containerOverrides]]
containerClass = "net.minecraft.world.inventory.DispenserMenu"
sortRange = ""
""", encoding="utf-8")
    return config.as_posix()


def stage(version, game):
    if version == "1.20.1":
        pack.download(FORGE, game)
        return "47.4.0", {"invtweaks": "1.2.2"}, {
            "source": "curseforge-standalone", "config": "default", "files": [FORGE],
        }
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
