"""Creative entries for Potions Master and the Cucumber-based items and equipment."""
from . import catalogfiles, catalogitems, mystical, pack

POTIONS = {"1.20.1": "0.6.0", "1.21.1": "1.0.1", "26.1.2": "2.0.3", "26.3": "2.1.1"}
PROFILES = tuple(POTIONS)
FRAMES, CHECKS = catalogitems.transfers(("potionsmaster",))
ADDONS = {"mystical-agriculture-tiered-crystals": "matc", "iron-jetpacks": "ironjetpacks",
          "mystical-agradditions": "mysticalagradditions"}


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    runtime = catalogfiles.runtime(mc, loader)
    projects = {"potionsmaster": "potionsmaster"}
    expected = {"potionsmaster": POTIONS[mc]}
    files = []
    if mc in mystical.PROFILES:
        projects.update(ADDONS)
        if mc == "1.20.1":
            files.extend(mystical.FORGE)
            expected.update(cucumber="7.0.16", mysticalagriculture="7.0.24")
        else:
            ten = mc == "1.21.1"
            lock = pack.read_lock("atm10" if ten else "atm11")
            runtime = lock["neoforge"]
            files.extend(entry for entry in lock["files"] if entry["project"] in (272335, 246640))
            expected.update(cucumber="8.0.16" if ten else "9.0.8", mysticalagriculture="8.0.30" if ten else "9.0.12")
    for pin in catalogfiles.inputs(mc, loader, projects, {}, ("Shared", "Native")):
        if pin["mod"] != "potionsmaster":
            expected[pin["mod"]] = pin["filename"][:-4].rsplit("-", 1)[1]
        files.append(dict(project=int(pin["project_id"]), file=int(pin["version_id"]), path="mods/" + pin["filename"],
                          size=pin["size"], sha512=pin["sha512"]))
    for entry in files:
        pack.download(entry, game)
    return runtime, expected, {"files": files}
