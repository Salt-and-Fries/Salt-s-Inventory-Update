"""Native chat replies and Simple Backups' synchronized pause overlay."""
from . import building, catalogfiles, fabric, pack

PROFILES = building.PROFILES
FRAMES = {"report-character"}
CHECKS = FRAMES | {"report-return"}
MODRINTH = {
    "b0VVmLcA": "SimpleBackups-1.20.1-3.1.19.jar",
    "9no1HuPN": "spark-1.10.199-fabric.jar",
    "XGW2fviP": "spark-1.10.53-fabric.jar",
    "cALUj9l1": "spark-1.10.109-fabric.jar",
    "gonLOAU1": "spark-1.10.170-fabric.jar",
}


def projects(mc, loader):
    pins = {"connectivity": "connectivity", "cupboard": "cupboard", "spark": "spark"}
    if mc != "1.21.11" and (mc, loader) != ("1.20.1", "fabric"):
        pins["in-control"] = "incontrol"
    if loader != "fabric":
        pins["simple-backups"] = "simplebackups"
    if mc in ("1.20.1", "1.21.1") or (mc, loader) == ("26.3", "neoforge"):
        pins["bad-wither-no-cookie-reloaded"] = "bwncr"
        if loader == "fabric":
            pins["cloth-config"] = "cloth-config"
    return pins


def coverage(mc, loader):
    mods = projects(mc, loader).values()
    reports = ["packets", "ticks"]
    if "incontrol" in mods:
        reports.append("days")
    if "bwncr" in mods:
        reports.extend(("listen", "quiet"))
    if "simplebackups" in mods:
        reports.extend(("pause", "unpause"))
    frames = {f"report-{name}-{step}": "net.minecraft.client.gui.screens.ChatScreen"
              for name in reports for step in ("query", "feedback")}
    checks = {f"report-{name}-{step}" for name in reports for step in ("open", "query", "submit", "feedback", "close")}
    if "simplebackups" in mods:
        frames.update({"report-paused": "", "report-resumed": ""})
        checks.update(("report-paused", "report-resumed"))
        if mc in ("1.20.1", "1.21.1"):
            for state in ("report-paused", "report-resumed"):
                frames[state + "-debug"] = ""
                checks.update((state + "-debug", state + "-hide"))
    return frames, checks


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, projects(mc, loader), MODRINTH, ("Native", "Shared"))


def stage(mc, game, *, atm10=False):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    if atm10:
        # Both the event used to draw the notice and its visibility outside F3 changed.
        pins = {str(p["project"]): p for p in pack.read_lock("atm10")["files"]}
        for entry in files:
            pin = pins[entry["project_id"]]
            entry.update(version_id=str(pin["file"]), filename=pin["path"].rsplit("/", 1)[-1],
                         size=pin["size"], sha512=pin["sha512"])
    expected = {}
    for pin in files:
        name = pin["filename"][:-4]
        mod = pin["mod"]
        if mod == "spark":
            expected[mod] = name.split("-")[1]
        elif mod == "bwncr":
            expected[mod] = "4.0.5" if mc == "26.3" else name.rsplit("-", 1)[1]
        elif mod in ("incontrol", "simplebackups") or loader == "forge":
            expected[mod] = name.split("-", 1)[1]
        else:
            expected[mod] = name.rsplit("-", 1)[1]
    # Bad Wither No Cookie 4.0.5 needs NeoForge 26.3.0.102. In Control also exceeds the base runtime.
    runtime = "26.3.0.102" if mc == "26.3" else catalogfiles.runtime(mc, loader)
    return ("21.1.268" if atm10 else runtime), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}


class Pack:
    PROFILES = ("1.21.1",)
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, atm10=True)
