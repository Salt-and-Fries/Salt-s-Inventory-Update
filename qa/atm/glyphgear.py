"""Exercise the remote's two wheels and the addons' item text on their real held stacks."""
from . import ars, catalogfiles, catalogitems, fabric

PROFILES = tuple(ars.PROFILES)
FRAMES = set()
CHECKS = {"glyph-stowed", "glyph-server"}


def coverage(mc):
    names = ["glyph-remote", "glyph-scroll"]
    if mc == "1.21.1":
        names.extend(("glyph-focus", "glyph-relay"))
    frames, checks = catalogitems.transfers(names)
    views = dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    inventory = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
    for name in names:
        views[name + "-inspect"] = inventory
        checks.add(name + "-inspect")
    if mc == "1.21.1":
        views["glyph-config"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen"
        checks.update(("glyph-config", "glyph-labels", "glyph-world"))
        filters = ("above", "below", "level", "or", "xor", "xnor", "not", "random")
        for section in ("section", "ars-controle-server", "ars-controle-startup", *("glyph-filter-" + f for f in filters)):
            label = "glyph-" + section
            views[label] = views["glyph-config"] + "$ConfigurationSectionScreen"
            checks.update((label, label + "-return"))
            for row in range(3 if section == "ars-controle-server" else 1):
                editor = f"{label}-edit-{row}"
                views[editor] = views[label]
                checks.update((editor, editor + "-back"))
        for mode in ("multiple", "last"):
            label = "glyph-" + mode
            views[label] = ars.PAGES["ars-radial"]
            views[label + "-saved"] = inventory
            checks.update((label, label + "-saved", label + "-server"))
    return views, checks


def stage(mc, game):
    classic = mc == "1.20.1"
    projects = {"starbunclemania": "starbunclemania", "ars-controle": "ars_controle"}
    runtime, expected, receipt = ars.library(mc, game, extra=(561470,))
    expected["starbunclemania"] = "1.20.1-1.2.3.0" if classic else "1.5.9"
    expected["ars_controle"] = "1.1.1" if classic else "1.21.1-1.6.16"
    if not classic:
        projects["ars-elemancy"] = "ars_elemancy"
        expected.update(ars_elemancy="1.18.3", ars_elemental="0.7.12.4")
    inputs = catalogfiles.inputs(mc, "forge" if classic else "neoforge", projects, {}, ("Shared", "Native"))
    receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in inputs)
    return runtime, expected, receipt
