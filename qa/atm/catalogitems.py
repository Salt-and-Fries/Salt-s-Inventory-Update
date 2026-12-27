"""Integrated or dedicated Creative tabs, variant text and player inventory handoff."""
import json
from pathlib import Path

from . import carving, catalogfiles, corelib, fabric, forge, pack

PROFILES = tuple(corelib.PINS)
PROJECTS = {"connected-glass": "connectedglass", "factory-blocks": "factory_blocks",
            "laser-bridges-doors": "laserbridges"}
LIBRARIES = {"deimos-lib": "deimos", "fusion-connected-textures": "fusion"}
FORGE_ITEMS = {"wither-skeleton-tweaks": "wstweaks", "allthecompressed": "allthecompressed", "ranged-pumps": "rangedpumps"}
MODRINTH = {"McPzWsg1": "WitherSkeletonTweaks-1.20.1-9.1.0.jar",
            "pUJycDBS": "WitherSkeletonTweaks-1.21.1-10.1.1.jar"}
FRAMES = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("category", "search", "placed")}
SETTINGS = {
    "deimos-length": "com.mars.deimos.config.DeimosConfig$DeimosConfigScreen",
    "deimos-edit": "com.mars.deimos.config.DeimosConfig$DeimosConfigScreen",
    "fusion-packs": "net.minecraft.client.gui.screens.packs.PackSelectionScreen",
    "fusion-warning": "com.supermartijn642.fusion.resources.MinimumVersionWarningScreen",
    "fusion-confirm": "net.minecraft.client.gui.screens.packs.PackSelectionScreen",
}
FRAMES.update(SETTINGS)
CHECKS = {mod + "-" + phase for mod in PROJECTS.values()
          for phase in ("contents", "item", "label", "pickup", "authority")}
for probe in ("factory-subtype", "factory-tag"):
    FRAMES.update((probe + "-category", probe + "-search"))
    CHECKS.update((probe + "-contents", probe + "-item", probe + "-label"))
CHECKS.update(("deimos-cancel", "deimos-reopen", "deimos-save", "deimos-saved", "deimos-restore",
               "fusion-cancel", "fusion-reselect", "fusion-remove", "fusion-close"))


def configure(mc, game):
    # Match the installed game's *resource* pack format. Only Fusion should warn.
    version = {"1.20.1": 15, "1.21.1": 34, "1.21.11": 75, "26.1.2": 84, "26.2": 88, "26.3": 97}[mc]
    pack = {"description": "Test of Fusion's minimum version"}
    if version < 65:
        pack["pack_format"] = version
    else:
        pack.update(min_format=version, max_format=version)
    root = game / "resourcepacks/siu-fusion-check"
    root.mkdir(parents=True)
    metadata = {"pack": pack, "fusion": {"minimum_version": "99.0.0"}}
    (root / "pack.mcmeta").write_text(json.dumps(metadata), encoding="utf8")
    return metadata


def inputs(mc, loader):
    projects = PROJECTS | LIBRARIES
    if loader != "fabric" and mc in ("1.20.1", "1.21.1", "26.1.2"):
        projects.update(FORGE_ITEMS)
    if mc in ("1.21.1", "26.1.2", "26.2", "26.3"):
        projects["repeatable-trial-vaults"] = "repeatable_trial_vaults"
    pins = catalogfiles.inputs(mc, loader, projects, MODRINTH, ("Shared", "Native"))
    if (mc, loader) == ("26.2", "neoforge"):
        # CF 8444064 is tagged 26.2 but requires [26.1.2, 26.2). The loader rejects
        # both clients before startup. Keep testing the other files and any successor.
        pins = [pin for pin in pins if pin["version_id"] != "8444064"]
    if "wither-skeleton-tweaks" in projects:
        if mc == "1.20.1":
            placebo = forge.PLACEBO
        else:
            lock = pack.read_lock("atm10" if mc == "1.21.1" else "atm11")
            placebo, = (p for p in lock["files"] if p["project"] == 283644)
        pins.append(dict(project_id=str(placebo["project"]), version_id=str(placebo["file"]), mod="placebo",
                         filename=Path(placebo["path"]).name, size=placebo["size"], sha512=placebo["sha512"],
                         curseforge=True))
    core, = (item for item in corelib.PINS[mc][loader] if item["filename"].startswith("supermartijn642corelib-"))
    pins.append(dict(core, mod="supermartijn642corelib"))
    if mc in ("1.20.1", "1.21.1"):
        api = carving.PINS["reborn"][mc][loader]["architectury"]
        pins.append(dict(project_id=str(api["project"]), version_id=str(api["file"]), mod="architectury",
                         filename=Path(api["path"]).name, size=api["size"], sha512=api["sha512"],
                         release=api["release"], curseforge=True))
    return pins


def release(pin):
    parts = pin["filename"][:-4].split("-")
    if pin["mod"] == "connectedglass" and parts[1] == "1.1.14a":
        return "1.1.14+a"  # Metadata suffix differs from the published filenames.
    if pin["mod"] in ("deimos", "laserbridges", "factory_blocks", "wstweaks", "repeatable_trial_vaults",
                      "allthecompressed", "placebo"):
        return parts[-1]
    return pin.get("release", parts[1])


def transfers(names):
    return ({mod + "-" + phase for mod in names for phase in ("category", "search", "placed")},
            {mod + "-" + phase for mod in names for phase in ("contents", "item", "label", "pickup", "authority")})


def additional(mods):
    names = set()
    if "wstweaks" in mods:
        names.update((*FORGE_ITEMS.values(), "wstweaks-fragment"))
    if "repeatable_trial_vaults" in mods:
        names.update(("trial-key", "ominous-trial-key"))
    frames, checks = transfers(names)
    if "rangedpumps" in mods:
        frames.add("pump-status")
        checks.update(("pump-select", "pump-place", "pump-status"))
    return frames, checks


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: release(pin) for pin in files}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
