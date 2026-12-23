"""Owned Ice and Fire CE mounts in both saddle and cargo configurations."""
from .myths import PREFIX, PROFILES, stage

MOUNTS = ("dragon", "hippocampus", "hippogryph", "hippocampus_chest", "hippogryph_chest")
FRAMES = {"iaf-" + name for name in MOUNTS}
CHECKS = ({label + suffix for label in FRAMES for suffix in ("-route", "-transferred", "-removed")}
          | {label + "-capacity" for label in FRAMES if label.startswith("iaf-hippo")}
          | {"iaf-portrait"} | {f"iaf-stat-{row}" for row in range(6)})


def mounts(version):
    routes = {}
    for name in MOUNTS:
        menu = name.removesuffix("_chest")
        # Only the newer unchested hippocampus omits its three cargo rows.
        slots = 41 if menu == "dragon" else 39 if name == "hippocampus" and version != "1.20.1" else 54
        routes["iaf-" + name] = ("iceandfire:" + menu, PREFIX + menu.title() + "Screen", slots)
    return routes
