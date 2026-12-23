"""The six Easy Villagers machine menus and the ordinary Trader block."""
import json
from pathlib import Path

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PACKS = {"1.21.1": ("atm10", "1.21.1-1.1.49"), "26.1.2": ("atm11", "1.1.49+26.1.2")}
PROFILES = tuple(PINS | PACKS)
MOD = "easy_villagers"
PACKAGE = "de.maxhenkel.easyvillagers.gui."
TRADER = "villager-trader"
SLOTS = {"auto_trader": 47, "breeder": 44, "converter": 44, "incubator": 44,
         "farmer": 40, "iron_farm": 40, "inventory_viewer": 48, "trader": 39}


def blocks(version):
    return {"villager-" + key: MOD + ":" + key for key in SLOTS
            if version != "1.20.1" or key != "inventory_viewer"}


def frames(label):
    states = {"auto_trader": ("next", "previous"), "trader": ("cycle",),
              "breeder": ("loaded",), "converter": ("loaded",), "inventory_viewer": ("loaded",)}
    return [label + "-" + state for state in states.get(label.split("-")[1], ())]


def path(label):
    part = label.split("-")[1]
    return "output" if part in ("farmer", "iron_farm") else part


def screen(label):
    return ("net.minecraft.client.gui.screens.inventory.MerchantScreen" if path(label) == "trader" else
            PACKAGE + path(label).title().replace("_", "") + "Screen")


def menu(label):
    return "minecraft:merchant" if path(label) == "trader" else MOD + ":" + path(label)


def stage(version, game):
    if version not in PACKS:
        pin = PINS[version]
        runtime = "47.4.0"
        if version != "1.20.1":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == "neoforge"]
            runtime = target["qa_runtime"]["neoforge"]
        path = game / "mods" / pin["filename"]
        path.parent.mkdir(parents=True, exist_ok=True)
        fabric.download(pin, path)
        artifact = {"coordinate": f"maven.modrinth:{pin['project_id']}:{pin['version_id']}",
                    "filename": path.name, "path": str(path), "sha512": pin["sha512"]}
        return runtime, {MOD: pin["release"]}, {"source": "modrinth", "artifacts": [artifact]}
    source, release = PACKS[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["project"] == 400514]
    pack.download(pin, game)
    return lock["neoforge"], {MOD: release}, {"source": source, "files": [pin]}
