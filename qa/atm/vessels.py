"""Published chest boats and rafts using Minecraft's generic three-row menu."""

import json
from pathlib import Path

from . import boats, fa, fabric, forge, hosted, inherited, occultism, pack, stellaris, uncraft, witchery

PROFILES = ("1.20.1", "1.21.1", "26.1.2", "26.2", "26.3")
PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
FRAMES = CHECKS = ()


WOODS = {
    ("1.20.1", "fabric"): ("echo", "baobab"),
    ("1.20.1", "forge"): ("echo", "baobab", "canopy", "grongle", "aurum"),
    ("1.21.1", "fabric"): ("echo", "baobab", "alder", "banyin", "jinglestem"),
    ("1.21.1", "neoforge"): ("echo", "baobab", "canopy", "grongle", "aurum", "alder", "banyin", "jinglestem"),
    ("26.1.2", "fabric"): ("baobab", "canopy", "lunar"),
    ("26.1.2", "neoforge"): ("baobab", "canopy", "grongle", "alder", "otherplanks", "lunar", "witchwood"),
    ("26.2", "fabric"): ("canopy",),
    ("26.2", "neoforge"): ("canopy", "otherplanks"),
    ("26.3", "neoforge"): ("canopy", "aurum", "edelwood", "otherplanks"),
}


def labels(woods, shared):
    return {f"boats-{wood}-{label.removeprefix('boats-')}" for wood in woods for label in shared}


def catalog(mc, loader):
    woods = WOODS[mc, loader]
    mods = {mod for wood, mod in (("echo", "deeperdarker"), ("baobab", "regions_unexplored")) if wood in woods}
    frames = {f"{mod}-{state}" for mod in mods for state in ("category", "search")}
    required = {f"{mod}-{state}" for mod in mods for state in ("contents", "editor", "item")}
    if loader != "fabric" and mc in ("1.20.1", "1.21.1"):
        frames.add("baobab-filter")
        required.update(("baobab-empty", "baobab-only", "baobab-secondary", "baobab-restored"))
    return dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen"), required


def signs(woods):
    normal = "net.minecraft.client.gui.screens.inventory.SignEditScreen"
    hanging = "net.minecraft.client.gui.screens.inventory.HangingSignEditScreen"
    # These custom hanging entities inherit the regular sign editor.
    regular = {"alder", "lunar", "otherplanks"}
    if "echo" in woods:
        woods = (*woods, "bloom")
    return {f"{wood}-{suffix}": screen for wood in woods if wood not in ("aurum", "edelwood")
            for suffix, screen in (("sign", normal), ("hanging", normal if wood in regular else hanging))}


def storage(mc, woods):
    # Witchery's older CustomChestBoat is an ordinary boat on both loaders.
    return set(woods) - ({"alder"} if mc == "1.21.1" else set())


def native(mc, woods):
    frames = labels(storage(mc, woods), boats.SHARED_FRAMES)
    if "echo" in woods:
        frames.update(("transmitter-open", "transmitter-return"))
    return dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.ContainerScreen") | signs(woods)


def checks(mc, woods, loader=None):
    cargo = storage(mc, woods)
    special = {f"boats-{wood}-{state}" for wood in set(woods) - cargo for state in ("plain", "removed")}
    transmitter = ({"transmitter-linked", "transmitter-transfer", "transmitter-owner", "transmitter-revoked",
                    "transmitter-distance", "transmitter-shortcut-owner", "transmitter-shortcut-close"}
                   if "echo" in woods else set())
    if transmitter and (mc, loader) == ("1.21.1", "neoforge"):
        transmitter.update(("transmitter-close-released", "transmitter-shortcut-released", "transmitter-revoked-released"))
    if transmitter and (mc == "1.21.1" or loader == "forge"):
        transmitter.update(("transmitter-replaced", "transmitter-new-owner", "transmitter-independent"))
    if mc == "26.3" and "aurum" in woods:
        special.update(("boats-aurum-localized", "boats-edelwood-localized"))
    return special | transmitter | labels(cargo, boats.SHARED_CHECKS | {"boats-toggle-rider"}) | {
        f"{label}-{action}" for label in signs(woods) for action in ("native", "saved")}


def terra(loader):
    pin, = (row for row in inherited.PINS["1.20.1"][loader] if row["mod"] == "terrablender")
    return pin


def fabric_inputs(mc):
    files = list(PINS.get(mc, {}).get("fabric", ()))
    if mc == "1.20.1":
        version, filename, digest = fabric.CONFIG_PORT[mc]
        files.extend([terra("fabric"), dict(project_id="ohNO6lps", version_id=version,
                                            filename=filename, sha512=digest)])
    elif mc == "1.21.1":
        # Twilight's Porting Lib and Deeper and Darker's owo collide on
        # ItemStack.applyComponents. Canopy runs with the uncraft profile.
        runtime, starlight = fabric.selection(mc, "starlight")
        return runtime, [*files, fabric.OWO, *starlight, *fabric.selection(mc, "coven")[1]]
    else:
        runtime, twilight = fabric.selection(mc, "uncraft")
        files.extend(twilight)
        if mc == "26.1.2":
            files.extend(stellaris.PINS[mc]["fabric"])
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
            _, mods, pins = stellaris.stage(mc, game)
            expected.update(mods)
            files.extend(pins["files"])
            extra.update((351264, 936015, 1125946, 350734, 306770))
            expected.update(undergarden="0.9.9", regions_unexplored="0.7.0+beta4", kotlinforforge="6.6.0",
                            lithostitched="1.8.1", witchery="0.6.5+mc26.1.2",
                            arsmagicalegacy="1.7.1", patchouli="26.1-94")
        for project in sorted(extra):
            pin, = (entry for entry in lock["files"] if entry["project"] == project)
            pack.download(pin, game)
            files.append(pin)
    return runtime, expected, receipt
