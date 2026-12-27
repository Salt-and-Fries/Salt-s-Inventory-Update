"""Original Macaw creative tabs. Use the exact archives from the shared UI audit."""
import csv
import json
from pathlib import Path

from . import fabric

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
PROJECTS = {
    "macaws-bridges": "mcwbridges",
    "macaws-doors": "mcwdoors",
    "macaws-fences-and-walls": "mcwfences",
    "macaws-holidays": "mcwholidays",
    "macaws-lights-and-lamps": "mcwlights",
    "macaws-paths-and-pavings": "mcwpaths",
    "macaws-roofs": "mcwroofs",
    "macaws-stairs": "mcwstairs",
    "macaws-trapdoors": "mcwtrpdoors",
    "macaws-windows": "mcwwindows",
}
FRAMES = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("category", "search")}
CHECKS = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("contents", "item", "label")}
# Only CurseForge publishes filenames in the repository's routes.csv.
MODRINTH = {
    "Bq7EECbr": "mcw-stairs-1.0.2-mc1.21.11neoforge.jar",
    "DXV1gXS5": "mcw-lights-1.1.5-mc1.21.11fabric.jar",
    "HVgsN2Tm": "mcw-trapdoors-1.1.5-mc1.21.11neoforge.jar",
    "HePuVuYI": "mcw-stairs-1.0.2-mc1.21.11fabric.jar",
    "I7jfeegR": "mcw-holidays-1.1.2-mc1.21.11neoforge.jar",
    "KQqPCHJC": "mcw-roofs-2.3.2-mc1.21.11fabric.jar",
    "KvcFYpyP": "mcw-fences-1.2.1-mc1.21.11fabric.jar",
    "RgddKk8C": "mcw-paths-1.1.1-mc1.21.11fabric.jar",
    "XYmXzoYz": "mcw-bridges-3.1.2-mc26.3neoforge.jar",
    "ZUByzxVa": "mcw-fences-1.2.1-mc1.21.11neoforge.jar",
    "e12JheY6": "mcw-roofs-2.3.2-mc1.21.11neoforge.jar",
    "egpB0ex4": "mcw-windows-2.4.2-mc1.21.11neoforge.jar",
    "htICLqtu": "mcw-bridges-3.1.2-mc26.3fabric.jar",
    "kAEQwCkH": "mcw-holidays-1.1.2-mc1.21.11fabric.jar",
    "smpXiL59": "mcw-trapdoors-1.1.5-mc1.21.11fabric.jar",
    "u5EEK1or": "mcw-paths-1.1.1-mc1.21.11neoforge.jar",
    "uriWt4r9": "mcw-windows-2.4.2-mc1.21.11fabric.jar",
    "z0S8HCIF": "mcw-lights-1.1.5-mc1.21.11neoforge.jar",
}


def inputs(mc, loader):
    audit = fabric.LOCK.parent / "atm"
    with Path(__file__).with_name("routes.csv").open(encoding="utf8") as routes:
        curse = {row["file"]: row for row in csv.DictReader(routes) if row["project"] in PROJECTS}
    files = {}
    with (audit / "route-files.csv").open(encoding="utf8") as records:
        for row in csv.DictReader(records):
            if row["project"] not in PROJECTS or row["scope"] != "Shared":
                continue
            if f"{mc}:{loader}" not in row["targets"].split():
                continue
            mod = PROJECTS[row["project"]]
            if mod in files:
                raise ValueError(f"Multiple releases selected for {mod}")
            _, project, _, release = row["upstream"].rsplit("/", 3)
            pin = dict(version_id=release, sha512=row["sha512"], mod=mod)
            if release in curse:
                file = curse[release]
                pin.update(project_id=file["curseforge"], filename=file["name"], size=int(file["bytes"]), curseforge=True)
            else:
                pin.update(project_id=project, filename=MODRINTH[release])
            files[mod] = pin
    if files.keys() != set(PROJECTS.values()):
        raise ValueError(f"Incomplete Macaw pins for {mc}:{loader}")
    return list(files.values())


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == mc and t["loader"] == loader)
        runtime = target["qa_runtime"][loader]
    # These two 2.3.3 Roofs archives declare 2.3.2 to NeoForge. Keep the exact
    # release IDs and SHA-512 pins independent of the reported mod version.
    expected = {pin["mod"]: "2.3.2" if pin["version_id"] in {"8286564", "9007606"}
                else pin["filename"].split("-")[2] for pin in files}
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
