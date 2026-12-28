"""Ars Creo's wheel and Ars Technica's native Create controls."""
from . import ars, catalogfiles, catalogitems, create, fabric, forge, pack

PROFILES = tuple(ars.PROFILES)
FRAMES = set()
CHECKS = {"technica-inventory", "technica-closed", "technica-server"}


def coverage(mc):
    classic = mc == "1.20.1"
    root = ("net.mcreator" if classic else "com.zeroregard") + ".ars_technica.client.gui."
    frames, checks = catalogitems.transfers(("technica-wheel", "technica-motor"))
    views = dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    for name in ("wheel", "motor"):
        views["technica-" + name + "-tip"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    for key, screen in (("ratio", "SourceEngine" if classic else "SourceMotor"), ("relay", "RelayTile"),
                        ("rune", "RuneTile")):
        for state in ("open", "adjusted", "reopened"):
            views[f"technica-{key}-{state}"] = root + screen + "Screen"
        checks.update(f"technica-{key}-{state}" for state in ("adjusted", "saved", "reopened", "done"))
    return views, checks


def stage(mc, game):
    classic = mc == "1.20.1"
    runtime, expected, receipt = ars.library(mc, game, extra=(561470,))
    _, kinetic, sources = create.stage(mc, game)
    expected.update(kinetic)
    if classic:
        project, file, name, size, digest = next(pin for pin in ars.FORGE if pin[0] == 561470)
        elemental = dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
        pack.download(elemental, game)
        sources["files"].append(elemental)
        receipt["artifacts"].extend(forge.artifacts(game, sources["files"]))
    receipt["files"].extend(sources["files"])
    expected.update(ars_elemental="0.6.8.0" if classic else "0.7.12.4", ars_creo="4.3.0" if classic else "5.4.0",
                    ars_technica="1.20.1-1.4.2" if classic else "2.7.6")
    pins = catalogfiles.inputs(mc, "forge" if classic else "neoforge",
                               {"ars-creo": "ars_creo", "ars-technica": "ars_technica"},
                               {"bLLhDnY2": "ars_creo-1.20.1-4.3.0.jar"}, ("Shared", "Native"))
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in pins)
    return runtime, expected, receipt
