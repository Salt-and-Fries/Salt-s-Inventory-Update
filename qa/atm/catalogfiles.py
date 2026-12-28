"""Resolve the audited project, loader and release to an exact hosted download."""
import csv
import json
from pathlib import Path

from . import fabric


def inputs(mc, loader, projects, modrinth, scopes=("Shared",)):
    audit = fabric.LOCK.parent / "atm"
    curse = {}
    catalogs = ("routes.csv", "inspection.csv") if "Inspect" in scopes else ("routes.csv",)
    for name in catalogs:
        with Path(__file__).with_name(name).open(encoding="utf8") as routes:
            curse.update({(row["project"], row["file"]): row for row in csv.DictReader(routes)
                          if row["project"] in projects})
    files = {}
    with (audit / "route-files.csv").open(encoding="utf8") as records:
        for row in csv.DictReader(records):
            if row["project"] not in projects or row["scope"] not in scopes:
                continue
            if f"{mc}:{loader}" not in row["targets"].split():
                continue
            mod = projects[row["project"]]
            if mod in files:
                raise ValueError(f"Multiple releases selected for {mod}")
            _, project, _, release = row["upstream"].rsplit("/", 3)
            pin = dict(version_id=release, sha512=row["sha512"], mod=mod)
            if row["upstream"].startswith(("https://www.curseforge.com/", "https://curseforge.com/")):
                file = curse[row["project"], release]
                pin.update(project_id=file["curseforge"], filename=file["name"], size=int(file["bytes"]), curseforge=True)
            else:
                pin.update(project_id=project, filename=modrinth[release])
            files[mod] = pin
    if files.keys() != set(projects.values()):
        raise ValueError(f"Incomplete release pins for {mc}:{loader}: {set(projects.values()) - files.keys()}")
    return list(files.values())


def shared_files(mc, projects):
    """Return exact standalone NeoForge library releases alongside the existing pack-style pins."""
    files = inputs(mc, "neoforge", projects, {})
    return {pin["mod"]: dict(project=int(pin["project_id"]), file=int(pin["version_id"]),
                             path="mods/" + pin["filename"], size=pin["size"], sha512=pin["sha512"])
            for pin in files}


def runtime(mc, loader):
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == mc and t["loader"] == loader)
        runtime = target["qa_runtime"][loader]
    return runtime
