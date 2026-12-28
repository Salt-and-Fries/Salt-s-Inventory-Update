"""World confirmation mixins and the original partial-tag warning in chat."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
FRAMES = {"world-partial-tag"}
CHECKS = {"world-tag-retained", "world-partial-tag", "world-tag-close"}
MODRINTH = {
    "XJdD8eB6": "lmft-1.0.4+1.20.1-forge.jar",
    "LgPc1FbC": "YeetusExperimentus-Forge-2.3.0-build.4+mc1.20.1.jar",
    "IfcgopfA": "TerraBlender-forge-1.20.1-3.0.1.11.jar",
    "kmob8AJ4": "TerraBlender-fabric-1.20.1-3.0.1.11.jar",
    "XNtIBXyQ": "TerraBlender-fabric-1.21.1-4.1.0.8.jar",
    "chxo508B": "TerraBlender-fabric-1.21.11-21.11.0.0.jar",
    "NIXt6lha": "TerraBlender-fabric-26.1.2-26.1.2.0.3.jar",
    "KQix25Qc": "TerraBlender-fabric-26.2-26.2.0.0.2.jar",
    "xirJYe1V": "TerraBlender-fabric-26.3-26.3.0.0.9.jar",
}
VERSIONS = {
    "1.20.1": ("3.0.1.11", "2.3.0-build.4+mc1.20.1", "1.0.4+1.20.1"),
    "1.21.1": ("4.1.0.8", "87.0.0", "1.1.1+1.21.9"),
    "1.21.11": ("21.11.0.0", "87.0.0", "1.1.1+1.21.11"),
    "26.1.2": ("26.1.2.0.3", "99.0.0", "1.1.2+26.1.2"),
    "26.2": ("26.2.0.0.2", "102.0.0", "1.1.2+26.1.2"),
    "26.3": ("26.3.0.0.9", "26.3.0.1", "1.1.2+26.1.2"),
}
PROJECTS = {"terrablender-neoforge": "terrablender", "yeetusexperimentus": "yeetusexperimentus", "lmft": "lmft"}


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, PROJECTS, MODRINTH, ("Native",))


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    return catalogfiles.runtime(mc, loader), dict(zip(PROJECTS.values(), VERSIONS[mc], strict=True)), {
        "artifacts": [fabric.artifact(pin, game) for pin in files]}
