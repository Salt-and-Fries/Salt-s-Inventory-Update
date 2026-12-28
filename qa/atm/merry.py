"""The Forge seasonal tabs and their NeoForge winter successor."""
from . import catalogfiles, catalogitems, fabric

PROFILES = ("1.20.1", "1.21.1")
CHECKS = {"holiday-release", "holiday-stow"}
FRAMES = set()


def coverage(mc):
    classic = mc == "1.20.1"
    seasons = ("spring", "fall", "winter") if classic else ("winter", "sleigh")
    frames, checks = catalogitems.transfers(["holiday-" + season for season in seasons])
    views = dict.fromkeys(frames, "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen")
    for name in ("holiday-hint", "holiday-detail"):
        views[name] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
        checks.add(name)
    if not classic:
        views["holiday-options"] = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
        checks.update(("holiday-options", "holiday-back", "holiday-resume"))
    return views, checks


def stage(mc, game):
    classic = mc == "1.20.1"
    mod = "maidensmerrymaking" if classic else "merrymaking"
    loader = "forge" if classic else "neoforge"
    # Both publishers link GeckoLib models without listing it in the mod metadata.
    projects = {"maidens-merry-making": mod, "geckolib": "geckolib"}
    pins = catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))
    expected = {mod: "1.0.0" if classic else "1.21.1-20", "geckolib": "4.8.6" if classic else "4.9.6"}
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in pins]}
