"""Native Controls with a publisher default, search, conflicts, purge and reset."""

import json
from pathlib import Path

from . import fabric, kitchen, landmarks, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
KEYS = "com.blamejared.controlling.client.NewKeyBindsScreen"
CONTROLS = {"bind-controls", "bind-return"}
LIST = {"bind-list", "bind-search", "bind-conflicts", "bind-unbound", "bind-reset"}
FRAMES = CONTROLS | LIST
PURGE = {"bind-purge", "bind-restore"}
DESKTOP = {"bind-toggle", "bind-shortcut"}
CHECKS = {"bind-default", "bind-change", "bind-clear", "bind-close", "bind-shortcut", "bind-config-return"}


def configure(game):
    # The packs include the mod but do not ship their own keybindings.txt.
    # Exercise its documented file on a clean profile, leaving the inventory key usable.
    text = "key_key.jump:key.keyboard.j\n"
    file = game / "config/defaultoptions/keybindings.txt"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(text, encoding="utf-8")
    return text


def fabric_pins(mc):
    return [*PINS[mc + "-fabric"].values(), kitchen.balm(mc, "fabric")]


def stage(version, game):
    files = PINS[version]
    artifacts = [fabric.artifact(pin, game) for pin in files.values()]
    expected = {mod: pin["release"] for mod, pin in files.items()}
    if version in kitchen.PACKS:
        source, _, release = kitchen.PACKS[version]
        path = f"mods/balm-neoforge-{version}-{release}.jar"
        balm, = [pin for pin in pack.read_lock(source)["files"] if pin["path"] == path]
        pack.download(balm, game)
        artifacts.append(balm)
    else:
        balm = kitchen.balm(version, "forge" if version == "1.20.1" else "neoforge")
        release = balm["release"]
        artifacts.append(fabric.artifact(balm, game))
    expected["balm"] = release
    return PROFILES[version], expected, {"artifacts": artifacts}


def screens(mc, mods):
    folder = "controls" if mc == "1.20.1" else "options.controls"
    entries = LIST | (PURGE if "keybindspurger" in mods else set())
    return dict.fromkeys(CONTROLS, f"net.minecraft.client.gui.screens.{folder}.ControlsScreen") | dict.fromkeys(entries, KEYS)
