"""Repurposed Structures' structure name editor and the Comforts bag and settings."""
from . import building, bumblezone, catalogfiles, fabric

PROFILES = building.PROFILES
STRUCTURE = {"camp-editor", "camp-boundary", "camp-name", "camp-restored"}
FRAMES = STRUCTURE
CHECKS = STRUCTURE | {"camp-focus", "camp-cancel", "camp-empty", "camp-done", "camp-server",
                      "camp-close", "camp-reset"}
SLEEP = {"camp-comforts": "com.illusivesoulworks.spectrelib.config.client.screen.",
         "camp-sleep": "net.minecraft.client.gui.screens.", "camp-awake": ""}
EXTRA = set(SLEEP) | {"camp-equip", "camp-wake", "camp-released", "camp-back", "camp-resume"}
MIDNIGHT = {
    "1.21.11": {
        "project_id": "codAaoxh",
        "version_id": "haUFhRWi",
        "filename": "midnightlib-fabric-1.10.1+1.21.11.jar",
        "sha512": "144ca2be73ade29301a077349c6290070c31dbbdf91af66653fa83b8ffc268d948e5fdb42c68fb4aa3ecdaa4294d7c0cbabcb30d44b482573f93b0f076a2a611"
    },
    "26.2": {
        "project_id": "codAaoxh",
        "version_id": "DhKqg0Y8",
        "filename": "midnightlib-fabric-1.10.1+26.2.jar",
        "sha512": "6abb1971cbf185448ad8f491a5da9c6cf8d110eb355c1afa8b88a80fdf3c40c04b439306d6632e53714064bb7ebb33709c4904211cabd51d62b3b6d05cfc6831"
    },
    "26.3": {
        "project_id": "codAaoxh",
        "version_id": "BsK7ApXx",
        "filename": "midnightlib-fabric-1.10.1+26.3.jar",
        "sha512": "b04826a538ba55ba82d65a2e9310963386ebdb86ec62f779b0d592cfd208af97659dff64303b81f05f8d6ca47f71ab0286154f7c0991cab3cc38bcf9445ee6ad"
    }
}


def inputs(mc, loader):
    projects = {"repurposed-structures" + ("-fabric" if loader == "fabric" else ""): "repurposed_structures"}
    if mc != "26.3":
        projects["comforts"] = "comforts"
    files = catalogfiles.inputs(mc, loader, projects, {}, ("Native",))
    if loader == "fabric":
        lib = MIDNIGHT.get(mc)
        if not lib:
            lib, = [p for p in bumblezone.FABRIC[mc] if p["project_id"] == "codAaoxh"]
        files.extend((dict(lib, mod="midnightlib"), building.mod_menu(mc)))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    for pin in files:
        name = pin["filename"][:-4]
        if pin["mod"] == "comforts":
            expected["comforts"] = name.split("-", 2)[2]
        else:
            expected["repurposed_structures"] = name.removeprefix("repurposed_structures-").replace("7.8.6-26.3", "7.8.6+26.3")
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
