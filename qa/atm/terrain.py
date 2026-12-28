"""World generation settings from the actual Mods list factories, with Tectonic's preset selector."""
from . import building, catalogfiles, fabric, pack as packs

PROFILES = building.PROFILES
FRAMES = {"terrain-tectonic", "terrain-presets"}
CHECKS = {"terrain-parent", "terrain-preset-cancel", "terrain-tectonic-close", "terrain-return"}
CLASSIC = ("1.20.1", "1.21.11")
REGIONS = {"1.21.1": "0.6.3", "26.1.2": "0.7.0+beta4"}
CONFIG = "net.neoforged.neoforge.client.gui.ConfigurationScreen"
SECTION = CONFIG + "$ConfigurationSectionScreen"
MODRINTH = {
    "4xxRkKvw": "Terralith_26.1_v2.6.2_Neoforge.jar",
    "FCzSjHeG": "Terralith_26.1_v2.6.2_Fabric.jar",
    "Ja3g37bT": "underwater_village-1.0.2-forge-1.20.1.jar",
    "ZCmcmtOR": "underwater_village-1.0.2-neoforge-1.21.1.jar",
    "tRBGDcCT": "tectonic-3.0.32-fabric-26.3.jar",
    "tzhzB8SC": "tectonic-3.0.32-neoforge-26.3.jar",
    "6iJgKIn6": "apollib-1.2.0-fabric-26.1.jar",
    "OwCQ7uvL": "apollib-1.2.0-neoforge-26.1.jar",
    "eI6V2nwv": "apollib-1.2.2-fabric-26.2.jar",
    "gl9lfqUS": "apollib-1.2.3-neoforge-26.2.jar",
    "mOYBofQG": "apollib-1.2.0-fabric-21.1.jar",
    "zMAIdVwq": "apollib-1.2.0-neoforge-21.1.jar",
}
VERSIONS = {
    "1.20.1": dict(tectonic="3.0.17", terralith="2.5.4", lithostitched="1.4.12", underground_villages="2.1.0",
                   underwater_village="1.0.2"),
    "1.21.1": dict(tectonic="3.0.28", terralith="2.6.2", lithostitched="1.8.1", underground_villages="4.0.3",
                   underwater_village="1.0.2", apollib="1.2.0"),
    "1.21.11": dict(tectonic="3.0.19", terralith="2.6.1", lithostitched="1.7.2", underground_villages="10.0.0",
                    underwater_village="1.0.0"),
    "26.1.2": dict(tectonic="3.0.28", terralith="2.6.2", lithostitched="1.8.1", underground_villages="11.0.0",
                   underwater_village="1.0.0", apollib="1.2.0"),
    "26.2": dict(tectonic="3.0.28", terralith="2.6.4", lithostitched="1.8.0", underground_villages="12.0.0",
                 apollib="1.2.3"),
    "26.3": dict(tectonic="3.0.32", terralith="2.6.5", lithostitched="2.0.8", underground_villages="13.0.1",
                 underwater_village="1.0.0", apollib="1.2.5"),
}


def screens(mc, fabric_loader):
    root = ("dev.worldgen.tectonic.client.gui.ConfigScreen" if mc in CLASSIC
            else "dev.worldgen.apollib.client.gui.ApollibConfigScreen")
    views = {"terrain-tectonic": root, "terrain-presets": "dev.worldgen.tectonic.client.gui.PresetSelectorScreen"}
    if mc != "1.20.1":
        views["terrain-terralith"] = "net.stardustlabs.terralith.gui.TerralithConfigScreen"
    if fabric_loader and mc.startswith("1."):
        views["terrain-underground"] = "me.shedaniel.clothconfig2.gui.ClothConfigScreen"
    elif mc not in ("1.20.1", "1.21.1"):
        views["terrain-underground"] = SECTION
    if not fabric_loader and mc in ("1.21.11", "26.1.2", "26.3"):
        views["terrain-underwater"] = CONFIG
    if mc in REGIONS:
        views.update(dict.fromkeys(("terrain-regions", "terrain-regions-scroll", "terrain-regions-reopen"),
                                   "net.regions_unexplored.client.gui.RUConfigScreen"))
    return views


def checks(mc, fabric_loader):
    views = screens(mc, fabric_loader)
    result = set(views) | {name + "-native" for name in views}
    result.update(name + "-close" for name in views if name not in ("terrain-presets", "terrain-regions-scroll"))
    for key in ("terrain-terralith", "terrain-underground", "terrain-underwater"):
        if key not in views and (key != "terrain-underwater" or underwater(mc, fabric_loader)):
            result.add(key + "-absent")
    if mc not in CLASSIC:
        result.add("terrain-reopen")
    if mc in ("26.2", "26.3"):
        result.add("terrain-terralith-resume")
    return result


def underwater(mc, fabric_loader):
    return mc in ("26.1.2", "26.3") if fabric_loader else mc != "26.2"


def inputs(mc, loader, *, pack=False):
    projects = {"tectonic": "tectonic", "lithostitched": "lithostitched", "underground-villages": "underground_villages"}
    if mc in REGIONS:
        projects["regions-unexplored"] = "regions_unexplored"
    if not pack:
        projects["terralith"] = "terralith"
        # Both 26.3 nested Apollib archives are byte-identical to the audited standalone releases.
        if mc in ("1.21.1", "26.1.2", "26.2"):
            projects["apollib"] = "apollib"
    if underwater(mc, loader == "fabric"):
        projects["underwater-village"] = "underwater_village"
    if loader == "fabric":
        if mc.startswith("1."):
            projects["cloth-config"] = "cloth-config"
        else:
            projects["forge-config-api-port"] = "forgeconfigapiport"
    files = catalogfiles.inputs(mc, loader, projects, MODRINTH, ("Native", "Shared", "Inspect"))
    if pack:
        # ATM11 resolves Lithostitched's nested Apollib 1.2.0 ahead of Tectonic's 1.1.6.
        # Keep both originals intact and check the winning version in the loaded mod list.
        pin, = (f for f in packs.read_lock("atm11")["files"] if f["project"] == 513688)
        files.append(dict(project_id=str(pin["project"]), version_id=str(pin["file"]),
                          filename=pin["path"].rsplit("/", 1)[-1], size=pin["size"],
                          mod="terralith", curseforge=True, sha512=pin["sha512"]))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game, *, pack=False):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader, pack=pack)
    expected = dict(VERSIONS[mc])
    if mc in REGIONS:
        expected["regions_unexplored"] = REGIONS[mc]
    if pack:
        expected["terralith"] = "2.6.1"
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}


class Pack:
    PROFILES = ("26.1.2",)
    CHECKS = CHECKS
    FRAMES = FRAMES

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, pack=True)
