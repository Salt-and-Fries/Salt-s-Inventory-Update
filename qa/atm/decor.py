"""Shared storage on Macaw's Furniture, Storage Delight and Handcrafted."""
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
FRAMES.add("delight-sorted")
CHECKS = {"decor-grid", "decor-transfer-server", "delight-grid", "delight-transfer-server"}
# One representative per block-entity implementation. All wood and
# countertop finishes of the same class pass through the same menu.
DELIGHT = {"delight": "oak_drawer", "cabinet": "glass_oak_cabinet",
           "delight-door": "oak_drawer_with_door", "delight-books": "oak_drawer_with_books",
           "delight-small": "small_oak_drawers", "delight-shelf": "oak_bookshelf_with_door",
           "delight-counter": "oak_cabinet_with_polished_andesite_countertop",
           "delight-pantry": "oak_pantry_cabinet", "delight-single": "oak_single_door_cabinet",
           "delight-glass": "oak_cabinet_with_glass_doors"}


def routes(version, loader):
    menu = FABRIC_MENU if loader == "fabric" else CHEST
    table = {"furniture-macaw": (MACAW + ":oak_drawer_counter", menu),
             "furniture-macaw-drawer": (MACAW + ":oak_drawer", menu),
             "furniture-macaw-cupboard": (MACAW + ":oak_cupboard_counter", menu)}
    if version in ("1.20.1", "1.21.1"):
        table.update({"furniture-handcrafted": ("handcrafted:oak_drawer", CHEST),
                      "furniture-oven": ("handcrafted:oven", SMOKER)})
    else:
        table["furniture-delight-pale"] = ("storagedelight:pale_oak_cabinet", CHEST)
    table.update({"furniture-" + label: ("storagedelight:" + block, CHEST) for label, block in DELIGHT.items()})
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
    delight, = (pin for pin in PINS[version][loader] if pin["project_id"] == "979761")
    expected["storagedelight"] = delight["filename"].removeprefix("storagedelight-").removesuffix(".jar")
    if version == "1.20.1":
        expected.update({"handcrafted": "3.0.6", "resourcefullib": "2.1.29"})
    if version == "1.21.1":
        expected.update({"handcrafted": "4.0.3", "resourcefullib": "3.0.12"})
    return runtime, expected, {"source": "curseforge", "files": files}
