"""Exact release pins for Creative groups selected from the shared UI audit."""
import csv
import json
from pathlib import Path

from . import fabric


def inputs(mc, loader, projects, modrinth, scopes=("Shared",)):
    audit = fabric.LOCK.parent / "atm"
    with Path(__file__).with_name("routes.csv").open(encoding="utf8") as routes:
        curse = {row["file"]: row for row in csv.DictReader(routes) if row["project"] in projects}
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
            if release in curse:
                file = curse[release]
                pin.update(project_id=file["curseforge"], filename=file["name"], size=int(file["bytes"]), curseforge=True)
            else:
                pin.update(project_id=project, filename=modrinth[release])
            files[mod] = pin
    if files.keys() != set(projects.values()):
        raise ValueError(f"Incomplete Creative pins for {mc}:{loader}: {set(projects.values()) - files.keys()}")
    return list(files.values())


def runtime(mc, loader):
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = (t for t in json.loads(fabric.LOCK.read_bytes())["targets"]
                   if t["minecraft"] == mc and t["loader"] == loader)
        runtime = target["qa_runtime"][loader]
    return runtime
