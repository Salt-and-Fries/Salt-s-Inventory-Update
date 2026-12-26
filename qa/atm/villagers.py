"""Easy Villagers machines, the ordinary Trader and the matching Easy Piglins Barterer."""
import json
from pathlib import Path

from . import fabric, pack

PIGLINS = json.loads(Path(__file__).with_name("piglins.json").read_bytes())
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PACKS = {"1.21.1": ("atm10", "1.21.1-1.1.49"), "26.1.2": ("atm11", "1.1.49+26.1.2")}
PROFILES = tuple(PINS | PACKS)
MOD = "easy_villagers"
PIGLIN = "easy_piglins"
PIGLIN_PACKAGE = "de.maxhenkel.easypiglins.gui."
PACKAGE = "de.maxhenkel.easyvillagers.gui."
TRADER = "villager-trader"
MOUSE_TWEAKS = {"1.21.1": "2.26.1", "26.1.2": "2.31"}
MOUSE_CHECKS = {f"villager-auto_trader-{state}-{check}" for state in ("sold-out", "restocked")
                for check in ("server", "adapter", "preview", "restored")}
PRODUCTION = {"villager-" + block for block in ("auto_trader", "incubator", "farmer", "iron_farm")}
SLOTS = {"auto_trader": 47, "breeder": 44, "converter": 44, "incubator": 44,
         "farmer": 40, "iron_farm": 40, "inventory_viewer": 48, "trader": 39, "barterer": 44}


def blocks(version):
    return {"villager-" + key: (PIGLIN if key == "barterer" else MOD) + ":" + key for key in SLOTS
            if version != "1.20.1" or key != "inventory_viewer"}


def frames(label):
    states = {"barterer": ("bartered", "retrieved"), "auto_trader": ("next", "previous"), "trader": ("cycle", "ready", "bought"),
              "breeder": ("loaded",), "converter": ("loaded",), "inventory_viewer": ("loaded",)}
    views = [label + "-" + state for state in states.get(label.split("-")[1], ())]
    if label in PRODUCTION:
        views.append(label + "-product")
    return views


def path(label):
    part = label.split("-")[1]
    return "output" if part in ("farmer", "iron_farm") else part


def screen(label):
    if path(label) == "barterer":
        return PIGLIN_PACKAGE + "BartererScreen"
    return ("net.minecraft.client.gui.screens.inventory.MerchantScreen" if path(label) == "trader" else
            PACKAGE + path(label).title().replace("_", "") + "Screen")


def menu(label):
    if path(label) == "barterer":
        return PIGLIN + ":barterer"
    return "minecraft:merchant" if path(label) == "trader" else MOD + ":" + path(label)


def stage(version, game, *, reference=False):
    if version not in PACKS:
        runtime = "47.4.0"
        if version != "1.20.1":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == "neoforge"]
            runtime = target["qa_runtime"]["neoforge"]
        pins = {MOD: PINS[version], PIGLIN: PIGLINS[version]}
        return runtime, {mod: pin["release"] for mod, pin in pins.items()}, {
            "source": "modrinth", "artifacts": [fabric.artifact(pin, game) for pin in pins.values()]}
    source, release = PACKS[version]
    lock = pack.read_lock(source)
    pins = {entry["project"]: entry for entry in lock["files"]}
    files = [pins[400514]]
    expected = {MOD: release}
    if not reference:
        files.append(pins[60089])
        expected["mousetweaks"] = MOUSE_TWEAKS[version]
    receipt = {"source": source, "files": files}
    if source == "atm11":
        files.append(pins[419372])
        expected[PIGLIN] = "1.1.9+26.1.2"
    else:
        expected[PIGLIN] = PIGLINS[version]["release"]
        receipt["artifacts"] = [fabric.artifact(PIGLINS[version], game)]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, receipt
