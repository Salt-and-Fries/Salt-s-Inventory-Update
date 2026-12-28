"""ATMCompat uses the installed host mods' recipe categories under the material namespaces."""
from . import arsenal, enderio, energized, jeitabs, minerals, scans, silent

PROFILES = ("1.21.1", "26.1.2")
FRAMES = set()
CHECKS = {"tabs-close"}


def views(mc):
    extra = ("sourcejar",) if mc == "1.21.1" else ("silentplate", "sagdust", "pulverdust", "arcanealloy")
    return {"tabs-" + name + suffix for name in ("atmcap", *extra) for suffix in ("", "-tip")}


def stage(mc, game):
    classic = mc == "1.21.1"
    projects = [1730581, 364466, 405593, 388172, 64578]
    projects.extend((401955, 309927) if classic else (782147,))
    runtime, expected, receipt = jeitabs.browser_inputs(mc, game, projects)
    ores, metal, gecko = minerals.RELEASES[mc]
    expected.update(atmcompat="1.21.1-1.0.0" if classic else "26.1.2-1.2.0",
                    alltheores=ores, allthemodium=metal, geckolib=gecko, enderio=enderio.PROFILES[mc][1])
    if classic:
        expected.update(ars_nouveau="5.14.0", curios="9.6.1+1.21.1")
    else:
        expected["energizedpower"] = energized.PACK_RELEASE
        for stage_dependency in (scans.stage, silent.stage, arsenal.stage):
            _, mods, source = stage_dependency(mc, game)
            expected.update(mods)
            receipt["files"].extend(source["files"])
    return runtime, expected, receipt
