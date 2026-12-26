"""Exercise the furniture catalog, workshop and every appliance in one client session."""
import json
from pathlib import Path

from . import appliances, categories, fabric, workshop

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
# Test each RowedStorageBlockEntity family. The mailbox is the named
# recipient created earlier in the same run, including the delivered package.
STORAGE = {"furniture-" + block: ("refurbished_furniture:" + block, "minecraft:generic_9x" + str(rows))
           for rows, blocks in ((1, ("oak_mail_box", "oak_drawer", "oak_kitchen_drawer", "red_cooler")),
                                (3, ("oak_crate", "light_fridge", "oak_storage_cabinet", "oak_kitchen_storage_cabinet")))
           for block in blocks}
HUD = {"household-board-empty": "refurbished_furniture:oak_cutting_board",
       "household-board-loaded": "refurbished_furniture:oak_cutting_board",
       "household-wrench-source": "refurbished_furniture:light_electricity_generator",
       "household-wrench-target": "refurbished_furniture:light_microwave",
       "household-wrench-wire": "refurbished_furniture:wrench"}
BLOCKS = workshop.BLOCKS | appliances.BLOCKS | {label: block for label, (block, _) in STORAGE.items()}
FRAMES = categories.FRAMES | workshop.FRAMES | appliances.BASE_FRAMES | set(STORAGE) | set(HUD)
CHECKS = categories.CHECKS | workshop.CHECKS | appliances.BASE_CHECKS | {"workshop-unpacked"}
FRAMES.update(("stove-badge", "stove-cover", "stove-world"))
CHECKS.update(("household-linked", "household-released", "stove-badge-visible", "stove-cover-moved",
               "stove-badge-covered", "stove-cover-return", "stove-badge-different-target", "stove-world-no-window"))
CHECKS.update(label + "-" + action for label in STORAGE for action in (
    "route", "captured-session", "window-size-positive", "pickup-balance", "return-balance", "session-closed", "released"))


def stage(version, game):
    if version in categories.PROFILES:
        return categories.furniture(version, game)
    loader = "forge" if version == "1.20.1" else "neoforge"
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == version and t["loader"] == loader]
        runtime = target["qa_runtime"]["neoforge"]
    pins = PINS[version][loader]
    expected = {pin["filename"].split("-")[0]: pin["release"] for pin in pins}
    return runtime, expected, {"source": "curseforge", "artifacts": [fabric.artifact(pin, game) for pin in pins]}
