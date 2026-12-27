"""Published chest boats and rafts using Minecraft's generic three-row menu."""

import json
from pathlib import Path

from . import fa, fabric, forge, hosted, inherited, occultism, pack, starlight, uncraft, witchery

PROFILES = ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3")
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
FRAMES = CHECKS = ()


WOODS = {
    ("1.20.1", "fabric"): ("echo", "baobab"),
    ("1.20.1", "forge"): ("echo", "baobab", "canopy", "grongle", "aurum"),
    ("1.21.1", "fabric"): ("echo", "baobab", "canopy", "alder", "banyin", "jinglestem"),
    ("1.21.1", "neoforge"): ("echo", "baobab", "canopy", "grongle", "aurum", "alder", "banyin", "jinglestem"),
    ("26.1.2", "fabric"): ("baobab", "canopy"),
    ("26.1.2", "neoforge"): ("baobab", "canopy", "grongle", "alder", "otherplanks"),
    ("26.2", "fabric"): ("canopy",),
    ("26.2", "neoforge"): ("canopy", "otherplanks"),
    ("26.3", "neoforge"): ("canopy", "aurum", "otherplanks"),
}


def labels(mc, loader, shared):
    return {f"boats-{wood}-{label.removeprefix('boats-')}" for wood in WOODS[mc, loader] for label in shared}


def terra(loader):
    pin, = (row for row in inherited.PINS["1.20.1"][loader] if row["mod"] == "terrablender")
    return pin


def fabric_inputs(mc):
    files = list(PINS.get(mc, {}).get("fabric", ()))
    if mc == "1.20.1":
        version, filename, digest = fabric.CONFIG_PORT[mc]
        files.extend([terra("fabric"), dict(project_id="ohNO6lps", version_id=version,
                                            filename=filename, sha512=digest)])
    else:
        runtime, twilight = fabric.selection(mc, "uncraft")
        files.extend(twilight)
        if mc == "1.21.1":
            files.extend([fabric.OWO, starlight.FABRIC, *fabric.selection(mc, "coven")[1]])
        return runtime, files
    return None, files


def stage(mc, game):
    runtime, expected, receipt = uncraft.stage(mc, game)
    files = receipt["files"]
    if mc in ("1.20.1", "1.21.1", "26.3"):
        _, mods, pins = fa.stage(mc, game)
        expected.update(mods)
        files.extend(pins["files"])
    if mc == "1.20.1":
        undergarden, = (pin for pin in hosted.PINS[mc]["forge"] if pin["project"] == 379849)
        pack.download(undergarden, game)
        files.append(undergarden)
        blender = terra("forge")
        expected.update(undergarden="0.8.14", terrablender=blender["release"],
                        regions_unexplored="0.5.6", deeperdarker="1.3.3")
        receipt["artifacts"] = forge.artifacts(game, files) + [
            fabric.artifact(pin, game) for pin in (*PINS[mc]["forge"], blender)]
        return runtime, expected, receipt
    # The 26.x Occultism pins also provide Curios and Modonomicon to Witchery.
    companion = witchery if mc == "1.21.1" else occultism
    runtime, mods, pins = companion.stage(mc, game)
    expected.update(mods)
    files.extend(pins["files"])
    if mc in uncraft.PACKS:
        source, _ = uncraft.PACKS[mc]
        lock = pack.read_lock(source)
        extra = {379849, 659110}
        if mc == "1.21.1":
            extra.update((659011, 940057, 1080592))
            expected.update(undergarden="0.9.7", regions_unexplored="0.5.9", deeperdarker="1.4.1",
                            terrablender="4.1.0.8", eternal_starlight="0.9.2-hotfix+1.21.1-neoforge")
        else:
            extra.update((351264, 936015, 1125946))
            expected.update(undergarden="0.9.9", regions_unexplored="0.7.0+beta4", kotlinforforge="6.6.0",
                            lithostitched="1.8.1", witchery="0.6.5+mc26.1.2")
        for project in sorted(extra):
            pin, = (entry for entry in lock["files"] if entry["project"] == project)
            pack.download(pin, game)
            files.append(pin)
    return runtime, expected, receipt
