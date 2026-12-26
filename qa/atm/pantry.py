"""Cooking pot and Supplementaries menu families, with the publisher's Moonlight runtime."""
import json
from pathlib import Path

from . import amendments, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = CHECKS = ()
SUPPLEMENTARIES = {
    "safe": "ShulkerBoxScreen", "sack": "VariableSizeContainerScreen", "lunch_basket": "VariableSizeContainerScreen",
    "present": "PresentScreen", "trapped_present": "TrappedPresentScreen", "pulley_block": "PulleyScreen",
    "cannon": "CannonScreen", "notice_board": "NoticeBoardScreen",
}


EDITORS = {
    "edit-speaker_block": "SpeakerBlockScreen", "edit-doormat": "DoormatScreen",
    "edit-blackboard": "BlackBoardScreen", "edit-way_sign": "SignPostScreen",
}


CANVAS = {"canvas-sign": "farmersdelight:red_canvas_sign",
          "canvas-hanging": "farmersdelight:red_hanging_canvas_sign"}


def signs(mc):
    if mc in ("26.2", "26.3"):
        return {"canvas-sign": "net.minecraft.client.gui.screens.inventory.SignEditScreen",
                "canvas-hanging": "net.minecraft.client.gui.screens.inventory.HangingSignEditScreen"}
    return {"canvas-sign": "vectorwing.farmersdelight.client.gui.CanvasSignEditScreen",
            "canvas-hanging": "vectorwing.farmersdelight.client.gui.HangingCanvasSignEditScreen"}


def routes(mc, loader):
    entries = {}
    if loader == "fabric" or mc != "26.1.2":
        pot = "farmersdelight:cooking_pot"
        entries["host-rice"] = pot, pot, "CookingPotScreen"
        entries["host-cabinet"] = "farmersdelight:oak_cabinet", "minecraft:generic_9x3", "ContainerScreen"
    if mc in PROFILES:
        for key, screen in SUPPLEMENTARIES.items():
            block = "supplementaries:" + key
            menu = "supplementaries:variable_size" if mc == "1.20.1" and key in ("sack", "lunch_basket") else block
            entries["host-supp-" + key] = block, menu, screen
    return entries


PACK = ("host-rice", "host-supp-present")


def atm10():
    surfaces = routes("1.21.1", "neoforge")
    return {label: surfaces[label] for label in PACK}


def shared_evidence(surfaces, frames, required):
    if "host-rice" in surfaces:
        frames.update(("host-rice-working", "host-rice-product", "pot-book-open", "pot-book-ghost"))
        required.update({"pot-meal-rim", "pot-book-open", "pot-book-clear", "pot-book-query", "pot-book-close",
                         "pot-book-empty", "host-rice-claimed-server"})
    if "host-supp-present" in surfaces:
        frames.update(("gift-note", "gift-reopened"))
        required.update(("gift-unwrapped-server", "host-supp-present-kept-inventory", "host-supp-present-packed-server"))


def check_pack(mods):
    for mod, release in {"farmersdelight": "1.3.4", "supplementaries": "1.21.1-4.1.7"}.items():
        if mods.get(mod) != release:
            raise RuntimeError(f"Unexpected ATM10 {mod} release, expected {release}")


def pins(key):
    files = list(PINS[key])
    if key == "1.21.1":
        files.extend(pin for pin in pack.read_lock("atm10")["files"] if pin["project"] in (398521, 499980))
    elif key.removesuffix("-fabric") in PROFILES:
        files.extend(pin for pin in amendments.pins(key) if pin["project"] == 499980)
    return files


def stage(mc, game):
    runtime, _, core = amendments.PROFILES[mc]
    if runtime == "atm10":
        runtime = pack.read_lock(runtime)["neoforge"]
    expected = {"moonlight": core, "supplementaries": {
        "1.20.1": "1.20-3.1.45", "1.21.1": "1.21.1-4.1.8", "26.1.2": "26.1.2-4.0.4"}[mc]}
    if mc != "26.1.2":
        expected["farmersdelight"] = "1.20.1-1.3.4" if mc == "1.20.1" else "1.3.4"
    files = pins(mc)
    for artifact in files:
        pack.download(artifact, game)
    return runtime, expected, {"source": "curseforge", "files": files}
