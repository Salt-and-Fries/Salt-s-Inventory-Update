"""Library actions in a hosted world, including a QA consumer of PolyLib's modular button API."""
from . import building, catalogfiles, fabric, fts, pack

PROFILES = building.PROFILES
MODRINTH = {"ROoCtAcV": "monolib-fabric-1.21.11-3.2.0.jar",
            "d35oXanF": "monolib-neoforge-1.21.11-3.2.0.jar"}
POLY = "net.creeperhost.polylib.client.modulargui.ModularGuiScreen"
PAUSE = "net.minecraft.client.gui.screens.PauseScreen"
CHAT = "net.minecraft.client.gui.screens.ChatScreen"
FRAMES = {"poly-editor", "poly-hover", "poly-pressed"}
CHECKS = {"poly-close"}
SHATTER = "it.hurts.shatterbyte.shatterlib.client.config."
RELEASES = {
    "1.20.1": ("octolib", "0.5.0.2"), "1.21.1": ("octolib", "0.6.3.3"),
    "1.21.11": ("shatterlib", "0.6.0.9"), "26.1.2": ("shatterlib", "0.7.0.2+26.1.2"),
    "26.2": ("shatterlib", "0.7.0-beta.1+26.2"), "26.3": ("shatterlib", "0.7.0-beta.6+26.3"),
}


def screens(mc, fabric_loader):
    result = dict.fromkeys(FRAMES, POLY)
    if mc != "1.20.1":
        result.update({"particle-screen": POLY, "particle-hud": "", "particle-expired": ""})
    if mc == "1.21.1":
        result["particle-pause"] = PAUSE
    if mc.startswith("26."):
        result.update({"shatter-settings": SHATTER + "ConfigScreen", "shatter-search": SHATTER + "ConfigScreen",
                       "shatter-sidebar": SHATTER + "MultipleConfigScreen"})
    if mc != "26.2":
        result.update({"mono-query": CHAT, "mono-reply": CHAT})
        if mc != "1.21.11":
            result["mono-setting"] = CHAT
    if mc.startswith("1."):
        result["corgi-pause"] = PAUSE
        if mc == "1.20.1" or (mc == "1.21.1" and fabric_loader):
            result["corgi-widget"] = PAUSE
            result["corgi-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
            if mc == "1.21.1":
                result["corgi-notice"] = "corgitaco.corgilib.client.screen.widget.EmergencyAnnouncementScreen"
                result["corgi-inventory-notice"] = result["corgi-notice"]
                result["corgi-compact"] = result["corgi-notice"]
    return result


def checks(mc, fabric_loader):
    views = screens(mc, fabric_loader)
    result = set(views) | {name + "-native" for name in views}
    if "particle-pause" in views:
        result.add("particle-back")
    if "shatter-settings" in views:
        result.update(("shatter-parent", "shatter-next", "shatter-clear", "shatter-blur", "shatter-back",
                       "shatter-return", "shatter-world"))
    if "mono-query" in views:
        result.update(("mono-held", "mono-chat", "mono-copy", "mono-close"))
    if "mono-setting" in views:
        result.add("mono-default")
    if "corgi-pause" in views:
        result.add("corgi-close")
    if "corgi-widget" in views:
        result.update(("corgi-return", "corgi-inventory-return", "corgi-clean"))
        if mc == "1.20.1":
            result.add("corgi-dismiss")
        else:
            result.update(("corgi-wide", "corgi-restore"))
    return result


def inputs(mc, loader):
    projects = {"polylib": "polylib", "shatterbyte-lib": RELEASES[mc][0]}
    if mc != "26.2":
        projects["monolib"] = "monolib"
    if mc.startswith("1."):
        projects["corgilib"] = "corgilib"
    files = catalogfiles.inputs(mc, loader, projects, MODRINTH, scopes=("Shared", "Native"))
    if mc.startswith("1."):
        source = (pack.read_lock("atm10")["files"] if mc == "1.21.1" and loader == "neoforge"
                  else fts.pins(mc + ("-fabric" if loader == "fabric" else "")))
        pin, = (entry for entry in source if entry["project"] == 419699)
        files.append(dict(project_id="419699", version_id=str(pin["file"]), filename=pin["path"].removeprefix("mods/"),
                          mod="architectury", curseforge=True, sha512=pin["sha512"], size=pin["size"]))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {"polylib": {"1.20.1": "2000.0.3-build.143", "1.21.1": "2100.1.0-build.183",
                            "1.21.11": "2111.1.2", "26.3": "2.0.17"}.get(mc, "2.0.11")}
    mod, release = RELEASES[mc]
    expected[mod] = release
    if mc != "26.2":
        expected["monolib"] = "3.2.0" if mc == "1.21.11" else "4.1.2"
    if mc.startswith("1."):
        expected["corgilib"] = {"1.20.1": "4.0.3.6", "1.21.1": "5.0.0.10", "1.21.11": "9.0.0.1"}[mc]
        expected["architectury"] = fts.PROFILES[mc][1]["architectury"]
    # MonoLib 4.1.2 for 26.3 requires NeoForge >= 26.3.0.99, as in the Dis-Enchanting Table profile.
    runtime = "26.3.0.100" if mc == "26.3" else catalogfiles.runtime(mc, loader)
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
