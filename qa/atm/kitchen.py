"""Use original ATM kitchen builds on NeoForge and pinned publisher ports elsewhere."""
import json
from pathlib import Path

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(PINS)
PACKS = {"1.21.1": ("atm10", "21.1.26", "21.0.68"), "26.1.2": ("atm11", "26.1.2.8", "26.1.2.16")}
MOD = "cookingforblockheads"
PACKAGE = "net.blay09.mods.cookingforblockheads.client.gui.screen."
# Match the publisher's menu IDs independently of block color, height and upgrade.
APPLIANCES = {"counter": ("counter", "counter"), "fridge": ("white_fridge", "fridge"),
              "double_fridge": ("red_fridge", "fridge"), "spice_rack": ("spice_rack", "spice_rack"),
              "fruit_basket": ("fruit_basket", "fruit_basket"), "oven": ("black_oven", "oven"),
              "electric_oven": ("white_oven", "oven"), "cookie_jar": ("cookie_jar", "cookie_jar"),
              "chicken_sink": ("chicken_sink", "chicken_sink")}
TABLE = {"cookbook-table": MOD + ":cooking_table"}
BOARD = "cutting-board"
BOARD_ID = MOD + ":cutting_board"
BOOKS = {"cookbook-" + key: MOD + ":" + key for key in ("recipe_book", "crafting_book", "no_filter_edition")}
CRAFTING = {"cookbook-table", "cookbook-crafting_book"}
ENERGY = "kitchen-electric_oven-energy"
POWERED = {"kitchen-electric_oven-" + state for state in ("idle", "powered", "baked")}
OVEN_FRAMES = {"kitchen-oven-active", "kitchen-oven-done"}
PERSISTENT = {"kitchen-double_fridge", "kitchen-oven"}
QUEUE = {"cookbook-table-oven-select", "cookbook-table-queue"}
PREFERENCES = {"cookbook-table-favorite", "cookbook-crafting_book-remembered", "cookbook-crafting_book-favorite"}
CONNECTED_OVEN = {"connected-oven-active", "connected-oven-finished"}


def navigation(version):
    states = {"scrolled", "stew", "next", "ingredient", "history"}
    if version == "26.1.2":
        states.update({"locked", "unlocked"})
    return {"cookbook-no_filter_edition-" + name for name in states}


def blocks(version):
    legacy = {"fridge": "fridge", "double_fridge": "fridge", "electric_oven": "oven"} if version == "1.20.1" else {}
    return {"kitchen-" + key: MOD + ":" + legacy.get(key, block) for key, (block, _) in APPLIANCES.items()
            if version.startswith("26.") or key not in ("cookie_jar", "chicken_sink")}


def menu(label):
    return APPLIANCES[label.split("-")[1]][1]


def screen(label):
    return PACKAGE + menu(label).title().replace("_", "") + "Screen"


def stage(version, game):
    return stage_pair(version, game, MOD, PACKS, lambda mc, loader: PINS[mc][loader])


def balm(mc, loader):
    dependency, = [p for p in PINS[mc][loader] if p["project_id"] == "MBAkmtvl"]
    return dependency


def stage_pair(version, game, project, packs, pins):
    if version not in packs:
        loader = "forge" if version == "1.20.1" else "neoforge"
        runtime = "47.4.0"
        if loader == "neoforge":
            target, = [t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                       if t["minecraft"] == version and t["loader"] == loader]
            runtime = target["qa_runtime"]["neoforge"]
        files = pins(version, loader)
        expected = {}
        artifacts = []
        for pin in files:
            name = pin["filename"]
            mod = name.split("-", 1)[0]
            if not name == f"{mod}-{loader}-{version}-{pin['release']}.jar" or mod not in {project, "balm"}:
                raise ValueError("Unexpected Balm fixture archive " + name)
            expected[mod] = pin["release"]
            artifacts.append(fabric.artifact(pin, game))
        # TrashSlot 21.11.5 is only on CurseForge. Balm still comes from Modrinth.
        source = "curseforge+modrinth" if any(pin.get("curseforge") for pin in files) else "modrinth"
        return runtime, expected, {"source": source, "artifacts": artifacts}
    source, release, balm = packs[version]
    lock = pack.read_lock(source)
    expected = {project: release, "balm": balm}
    files = []
    for name, release in expected.items():
        pin, = [f for f in lock["files"] if f["path"] == f"mods/{name}-neoforge-{version}-{release}.jar"]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": source, "files": files}
