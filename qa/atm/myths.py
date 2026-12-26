"""Ice and Fire Community Edition. Three elemental cores share a menu, not a texture."""
import json
from pathlib import Path

from . import forge, pack

PROFILES = {
    "1.20.1": {"iceandfire": "1.3.3", "uranus": "2.2.7", "jupiter": "2.3.7", "architectury": "9.2.14"},
    "1.21.1": {"iceandfire": "2.0-beta.17", "uranus": "2.4.1-bugfix", "jupiter": "2.3.7", "architectury": "13.0.12"},
    "26.1.2": {"iceandfire": "2.2.3", "uranus": "3.0", "jupiter": "2.4.3"},
}
PREFIX = "com.iafenvoy.iceandfire.screen.gui."
CORES = {"iaf-" + dragon: "iceandfire:dragonforge_" + dragon + "_core_disabled"
         for dragon in ("fire", "ice", "lightning")}
FORGES = {**CORES, "iaf-inlet": "iceandfire:dragonforge_fire_input"}
BLOCKS = {**FORGES, "iaf-lectern": "iceandfire:lectern", "iaf-podium": "iceandfire:podium_oak"}
ITEMS = {"iaf-bestiary": "iceandfire:bestiary"}
ROUTES = {
    **dict.fromkeys(FORGES, ("iceandfire:dragon_forge", PREFIX + "DragonForgeScreen", 39)),
    "iaf-lectern": ("iceandfire:iaf_lectern", PREFIX + "LecternScreen", 38),
    "iaf-podium": ("iceandfire:podium", PREFIX + "PodiumScreen", 37),
    "iaf-bestiary": ("iceandfire:bestiary", PREFIX + "bestiary.BestiaryScreen", 0),
}
ACTIONS = {"iaf-firing": "iaf-inlet", "iaf-forged": "iaf-inlet", "iaf-intro": "iaf-bestiary", "iaf-next": "iaf-bestiary"}
FRAMES = set(ROUTES) | set(ACTIONS) | {"iaf-learned"}
CHECKS = ({label + "-route" for label in ROUTES} | {label + "-server" for label in BLOCKS}
          | {label + "-caption" for label in FORGES}
          | {"iaf-" + turn + "-menu" for turn in ("intro", "next", "back", "index")} | {f"iaf-page-{row}" for row in range(3)}
          | {label + "-loaded" for label in (*CORES, "iaf-podium")} | {"iaf-funded", "iaf-bestiary-return"})


def pins(key):
    return json.loads(Path(__file__).with_suffix(".json").read_bytes())[key]


def stage(mc, game):
    if mc == "1.20.1":
        loader, source = "47.4.0", "forge"
        project, file, name, size, sha = forge.ARCHITECTURY
        files = [*pins(mc), {"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": sha}]
    else:
        source = "atm10" if mc == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        projects = [1040076, 1072905, 1010827]
        if mc == "1.21.1":
            projects.append(419699)
        files = [next(row for row in lock["files"] if row["project"] == project) for project in projects]
    for file in files:
        pack.download(file, game)
    return loader, PROFILES[mc], {"source": source, "files": files}
