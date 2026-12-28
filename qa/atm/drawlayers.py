"""Creative copies in a live barrel under the publisher's renderer and animation hooks."""
from . import building, catalogfiles, fabric

PROFILES = building.PROFILES
PAGES = {"layers-animations"}
BARREL = {"layers-barrel", "layers-copy", "layers-stored"}
FRAMES = PAGES | BARREL | {"layers-search"}
CHECKS = FRAMES | {"layers-return", "layers-focus", "layers-hide", "layers-source", "layers-authority", "layers-closed"}
GECKO = ("4.8.6", "4.9.6", "5.4.7", "5.5.3", "5.5.8", "5.5.7")
BATCH = ("1.5.6+1.20.4", "1.6.15+1.21.1", "1.14.4+1.21.11", "1.15.4+26.1", "1.16.6+26.2", "1.17.2+26.3")


def inputs(mc, loader):
    files = catalogfiles.inputs(mc, loader, {"immediatelyfast": "immediatelyfast", "geckolib": "geckolib"}, {})
    files += catalogfiles.inputs(mc, loader, {"not-enough-animations": "notenoughanimations"}, {}, ("Native",))
    if loader == "fabric":
        files.append(building.mod_menu(mc))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    index = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3").index(mc)
    expected = dict(geckolib=GECKO[index], immediatelyfast=BATCH[index], notenoughanimations="1.12.8")
    return catalogfiles.runtime(mc, loader), expected, {
        "artifacts": [fabric.artifact(pin, game) for pin in inputs(mc, loader)]}
