"""Native settings libraries. Exercise Cupboard without launching an external program."""
from . import building, catalogfiles, fabric, tempad

PROFILES = building.PROFILES
FRAMES = {"settings-resourceful"}
CHECKS = FRAMES | {"settings-parent", "settings-cupboard", "settings-resourceful-native",
                   "settings-resourceful-return", "settings-exit"}
EXO = "fr.tathan.exoconfig.client.screen."


def screens(mc, fabric_loader):
    legacy = mc == "1.20.1"
    client = "com.teamresourceful.resourcefulconfig.client."
    expected = {"settings-resourceful": client + ("ConfigScreen" if legacy else "ConfigsScreen")}
    if not legacy and not (mc == "1.21.1" and fabric_loader):
        expected["settings-exo"] = EXO + "ConfigScreen"
        if mc.startswith("26."):
            expected["settings-picker"] = EXO + "MultiplesConfigScreen"
    if mc != "1.21.11":
        expected["settings-announcement"] = "net.minecraft.client.gui.screens.ChatScreen"
        expected["settings-advancement"] = "net.minecraft.client.gui.screens.advancements.AdvancementsScreen"
    return expected


def checks(mc, fabric_loader):
    views = screens(mc, fabric_loader)
    required = set(views) | {name + "-native" for name in views}
    if "settings-exo" in views:
        required.add("settings-exo-return")
    elif mc == "1.21.1":
        required.add("settings-exo-data")
    if "settings-announcement" in views:
        required.update(("settings-award", "settings-flash", "settings-tree-close"))
    return required


def inputs(mc, loader):
    projects = {"cupboard": "cupboard", "resourceful-config": "resourcefulconfig",
                "resourceful-lib": "resourcefullib"}
    if mc != "1.20.1":
        projects["exoconfig"] = "exoconfig"
    files = catalogfiles.inputs(mc, loader, projects, {})
    if mc != "1.21.11":
        files.extend(catalogfiles.inputs(mc, loader, {"clickable-advancements": "clickadv"}, {}, scopes=("Native",)))
    if mc == "1.20.1":
        # The old ConfigScreen is only exposed to consumers through the library API.
        release = 5515065 if loader == "fabric" else 5515064
        project, filename, size, digest = tempad.PINS[release]
        files.append(dict(mod="tempad", project_id=str(project), version_id=str(release), curseforge=True,
                          filename=filename, size=size, sha512=digest))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {pin["mod"]: pin["filename"][:-4].rsplit("-", 1)[1] for pin in files}
    if loader == "forge":
        expected["cupboard"] = "1.20.1-4.4"  # Implementation-Version in file 10474012
        expected["clickadv"] = "1.20.1-3.9"  # Implementation-Version in file 7886729
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
