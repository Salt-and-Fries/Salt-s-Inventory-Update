"""Artifacts on each published loader, before Reliquified Artifacts replaces its items."""
from . import building, catalogfiles, catalogitems, curios, fabric, forge, wearables

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2")
FRAMES, CHECKS = catalogitems.transfers(("artifacts",))
VIEWS = {"artifact-toggle": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
         "artifact-config": "me.shedaniel.clothconfig2.gui.ClothConfigScreen"}


def inputs(mc, loader):
    files = catalogfiles.inputs(mc, loader, {"artifacts": "artifacts"}, {}, ("Native",))
    cloth = "cloth-config" if loader == "fabric" else "cloth_config"
    files.extend(catalogfiles.inputs(mc, loader, {"cloth-config": cloth}, {}))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
        if mc == "1.20.1":
            files.extend(dict(project_id=project, version_id=release, filename=name, sha512=digest)
                         for project, release, name, digest in (fabric.ARCHITECTURY, fabric.TRINKETS))
        elif mc == "1.21.1":
            files.extend(wearables.fabric_inputs(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {file["mod"]: file["filename"][:-4].removesuffix("-" + loader).rsplit("-", 1)[1] for file in files}
    runtime, release, receipt = curios.resolve(mc)
    expected["curios"] = release
    files.extend(dict(project_id=str(pin["project"]), version_id=str(pin["file"]),
                      filename=pin["path"].split("/")[-1], sha512=pin["sha512"], size=pin["size"],
                      curseforge=True) for pin in receipt["files"])
    if loader == "forge":
        project, file, name, size, digest = forge.ARCHITECTURY
        files.append(dict(project_id=str(project), version_id=str(file), filename=name, sha512=digest,
                          size=size, curseforge=True))
        expected["architectury"] = "9.2.14"
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
