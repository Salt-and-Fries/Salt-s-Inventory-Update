"""Shared storage on Macaw's Furniture and Handcrafted, including the Fabric-specific menu."""
import json
from pathlib import Path

from . import fabric, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
MACAW = "mcwfurnitures"
FABRIC_MENU = MACAW + ":furnitures"
FABRIC_SCREEN = "net.kikoz.mcwfurnitures.storage.FurnitureScreen"
CHEST = "minecraft:generic_9x3"
SMOKER = "minecraft:smoker"
FRAMES = {"furniture-macaw", "furniture-macaw-drawer", "furniture-macaw-cupboard", "decor-sorted"}
CHECKS = {"decor-grid", "decor-transfer-server"}


def routes(version, loader):
    menu = FABRIC_MENU if loader == "fabric" else CHEST
    table = {"furniture-macaw": (MACAW + ":oak_drawer_counter", menu),
             "furniture-macaw-drawer": (MACAW + ":oak_drawer", menu),
             "furniture-macaw-cupboard": (MACAW + ":oak_cupboard_counter", menu)}
    if version in ("1.20.1", "1.21.1"):
        table.update({"furniture-handcrafted": ("handcrafted:oak_drawer", CHEST),
                      "furniture-oven": ("handcrafted:oven", SMOKER)})
    return table


def stage(version, game):
    loader = "forge" if version == "1.20.1" else "neoforge"
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader]
        runtime = target["qa_runtime"]["neoforge"]
    files = [{"project": int(pin["project_id"]), "file": int(pin["version_id"]),
              "path": "mods/" + pin["filename"], "size": pin["size"], "sha512": pin["sha512"]}
             for pin in PINS[version][loader]]
    for pin in files:
        pack.download(pin, game)
    expected = {MACAW: "3.4.1" if version in ("1.20.1", "1.21.1") else "3.4.2"}
    if version == "1.20.1":
        expected.update({"handcrafted": "3.0.6", "resourcefullib": "2.1.29"})
    if version == "1.21.1":
        expected.update({"handcrafted": "4.0.3", "resourcefullib": "3.0.12"})
    return runtime, expected, {"source": "curseforge", "files": files}
