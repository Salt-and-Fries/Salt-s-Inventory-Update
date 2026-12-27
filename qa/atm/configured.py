"""Publisher-owned settings browser and Framework-backed Furniture options."""
import json
from pathlib import Path

from . import building, catalogfiles, fabric

FURNITURE = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(FURNITURE)
PREFIX = "com.mrcrayfish.configured.client.screen."
SCREENS = {"configured-files": PREFIX + "ModConfigSelectionScreen"}
SCREENS["configured-cancel"] = PREFIX + "ActiveConfirmationScreen"
SCREENS.update(dict.fromkeys(("configured-editor", "configured-search", "configured-help",
                              "configured-change", "configured-reopen", "configured-unchanged",
                              "configured-server"), PREFIX + "ConfigScreen"))
FRAMES = set(SCREENS)
CHECKS = FRAMES | {name + "-native" for name in FRAMES} | {
    "configured-parent", "configured-save", "configured-restore", "configured-file-return",
    "configured-again", "configured-unsaved", "configured-discard", "configured-clean-exit",
    "configured-server-exit", "configured-close", "configured-return"}


def inputs(mc, loader):
    consumers = {"configured": "configured", "framework": "framework"}
    files = catalogfiles.inputs(mc, loader, consumers, {}, ("Native", "Shared"))
    files.append(dict(FURNITURE[mc][loader], mod="refurbished_furniture", project_id="897116", curseforge=True))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
