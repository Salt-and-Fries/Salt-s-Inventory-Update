"""Artifacts on each published loader, before Reliquified Artifacts replaces its items."""
from . import building, catalogfiles, catalogitems, fabric, forge, relics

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
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {file["mod"]: file["filename"][:-4].removesuffix("-" + loader).rsplit("-", 1)[1] for file in files}
    if loader == "forge":
        project, file, name, size, digest = forge.ARCHITECTURY
        curios, = (pin for pin in relics.FORGE if pin["project"] == 309927)
        files.extend([dict(project_id=str(project), version_id=str(file), filename=name, sha512=digest,
                           size=size, curseforge=True),
                      dict(project_id=str(curios["project"]), version_id=str(curios["file"]),
                           filename=curios["path"].split("/")[-1], sha512=curios["sha512"],
                           size=curios["size"], curseforge=True)])
        expected.update(architectury="9.2.14", curios="5.14.1+1.20.1")
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
