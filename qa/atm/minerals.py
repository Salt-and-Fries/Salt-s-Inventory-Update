"""Ore, material and camouflage entries in publisher and vanilla creative tabs."""
from . import catalogfiles, catalogitems, pack, tooltips, xycraft

PROFILES = xycraft.PROFILES
RELEASES = {
    "1.20.1": ("2.2.4", "2.5.8", "4.8.6"),
    "1.21.1": ("3.2.0", "3.2.1", "4.9.6"),
    "26.1.2": ("4.0.4", "26.1.2-4.3.0", "5.5.3"),
}
PADS = {"pad-crafted", "pad-generated"}
CAMOL = {"1.21.1": "1.21.1-0.4.0", "26.1.2": "26.1.2-0.4.1"}
FRAMES, CHECKS = catalogitems.transfers(("alltheores", "allthemodium", "xycraft_world", "xycraft_override"))


def stage(mc, game):
    runtime, expected, receipt = xycraft.stage(mc, game)
    loader = "forge" if mc == "1.20.1" else "neoforge"
    projects = {"ato": "alltheores", "allthemodium": "allthemodium", "geckolib": "geckolib",
                "xycraft-override": "xycraft_override"}
    ores, metal, gecko = RELEASES[mc]
    expected.update(alltheores=ores, allthemodium=metal, geckolib=gecko, xycraft_override=expected["xycraft_world"])
    if mc in CAMOL:
        projects["camol"] = "camol"
        expected["camol"] = CAMOL[mc]
        # The teleport-pad provider exists only in the two NeoForge releases.
        lock = pack.read_lock(tooltips.PROFILES[mc])
        jade = next(f for f in lock["files"] if f["project"] == 324717)
        pack.download(jade, game)
        receipt["files"].append(jade)
        expected["jade"] = tooltips.PACK_JADE[mc]
    for pin in catalogfiles.inputs(mc, loader, projects, {}):
        file = dict(project=int(pin["project_id"]), file=int(pin["version_id"]), path="mods/" + pin["filename"],
                    size=pin["size"], sha512=pin["sha512"])
        pack.download(file, game)
        receipt["files"].append(file)
    return runtime, expected, receipt
