"""Native Controls with a publisher default, search, conflicts, purge and reset."""

import json
from pathlib import Path

from . import catalogfiles, fabric, frontmenu, kitchen, landmarks, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = landmarks.PROFILES
KEYS = "com.blamejared.controlling.client.NewKeyBindsScreen"
CONTROLS = {"bind-controls", "bind-return"}
LIST = {"bind-list", "bind-search", "bind-conflicts", "bind-unbound", "bind-reset"}
ZOOM_WORLD = {"zoom-normal", "zoom-in", "zoom-wheel", "zoom-release"}
ZOOM_OPTIONS = {"zoom-general", "zoom-advanced", "zoom-controls"}
FRAMES = CONTROLS | LIST | ZOOM_WORLD | ZOOM_OPTIONS | {"zoom-inventory"}
PURGE = {"bind-purge", "bind-restore"}
MANUAL = {"bind-manual", "bind-manual-changed", "bind-manual-reset"}
NARRATOR = {"bind-narrator", "bind-narrator-changed", "bind-narrator-reset"}
DESKTOP = {"bind-toggle", "bind-shortcut"}
WORLD = {"bind-radial", "bind-radial-restored", "bind-store", "bind-load", "bind-bookmark", "bind-alt-radial"}
BUNDLE = WORLD | {"bind-bundle", "bind-editor", "bind-reordered", "bind-camera", "bind-character"}
CHECKS = {"bind-default", "bind-change", "bind-clear", "bind-close", "bind-shortcut", "bind-config-return",
          "zoom-interrupt", "zoom-restore", "zoom-close"}


def configure(game):
    # ATM11 includes Default Options without a supplied keybindings.txt.
    # Use a controlled default on both clients, leaving the inventory key usable.
    text = "key_key.jump:key.keyboard.j\n"
    file = game / "config/defaultoptions/keybindings.txt"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(text, encoding="utf-8")
    return text


def bundle(game, version):
    def entry(key, title, icon):
        item = "minecraft:" + icon
        if version == "1.20.1":
            item = {"id": item, "Count": 1}
        elif version == "1.21.1":
            item = {"id": item, "count": 1}
        return {"key": "key." + key, "title": title, "icon": item}

    seed = [{"id": "5a17ffff-0000-4000-8000-000000000001", "name": "Motion",
             "entries": [entry("jump", "Jump", "feather"), entry("sprint", "Sprint", "rabbit_foot")]}]
    (game / "keybind_bundles.json").write_text(json.dumps(seed), encoding="utf-8")
    return seed


def narrator(mc, loader):
    if mc in ("26.2", "26.3"):
        return []
    return catalogfiles.inputs(mc, loader, {"rebind-narrator": "rebind_narrator"}, {}, scopes=("Native",))


def fabric_pins(mc):
    key = mc + "-fabric"
    files = [*PINS[key].values(), *frontmenu.PINS[key].values(), kitchen.balm(mc, "fabric"), *narrator(mc, "fabric")]
    if mc == "1.21.1":
        files.extend(catalogfiles.inputs(mc, "fabric", {"mcjtylib": "mcjtylib",
                                                        "forge-config-api-port": "forgeconfigapiport"}, {}))
    return files


def stage(version, game):
    files = PINS[version]
    if "keybindbundles" not in files:
        files = files | frontmenu.PINS[version]
    artifacts = [fabric.artifact(pin, game) for pin in files.values()]
    expected = {mod: pin["release"] for mod, pin in files.items()}
    for pin in narrator(version, "forge" if version == "1.20.1" else "neoforge"):
        artifacts.append(fabric.artifact(pin, game))
        expected[pin["mod"]] = pin["filename"][:-4].rsplit("-", 1)[1]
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
    if "mcjtylib" in mods:
        entries.update(MANUAL)
    if "rebind_narrator" in mods:
        entries.update(NARRATOR)
    result = dict.fromkeys(CONTROLS, f"net.minecraft.client.gui.screens.{folder}.ControlsScreen")
    result.update(dict.fromkeys(entries, KEYS))
    result.update(dict.fromkeys(ZOOM_WORLD, ""))
    result.update(dict.fromkeys(ZOOM_OPTIONS, "de.keksuccino.justzoom.OptionsScreen"))
    result["zoom-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    if "fancymenu" in mods:
        result.update(frontmenu.screens(mc))
    if "keybindbundles" in mods:
        result["bind-bundle"] = KEYS
        editor = "com.matyrobbrt.keybindbundles.render.KeyBundleModificationScreen"
        result.update(dict.fromkeys(("bind-editor", "bind-reordered"), editor))
        result.update(dict.fromkeys(WORLD, ""))
    return result
