"""Real block openings for candidate automatic windows from both pack exports."""
import json
from pathlib import Path

from . import ae2, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.3")
MORE_RED = {
    "1.20.1": ("47.4.0", "4.0.0.4", "morered-1.20.1-4.0.0.4.jar", 4691333, 756905,
               "f7597a4cb98d40bfb9bc344a1389db6a498b339ae10cdc710a3ab83ed993788c"
               "c332b899f3876b0dec79e12c57dd93fb72b950c240cae4ac818f68d7fa48f48f"),
    "1.21.11": ("21.11.44", "21.11.3", "morered-21.11.3.jar", 7538463, 1650282,
                "f22c46c6c0dbf823f6ea8511e379c63a35582b40a7a4f6e2ffa99952da28750b"
                "be6dcc9720240c5286e4c788359168d575a74d3212ceb5aa5d897c5cd650a78f"),
}
FRAMES = CHECKS = ()
GUIDE_FRAMES = tuple("host-guide-" + step for step in ("cover", "contents", "intro", "bookmark", "back"))
GUIDEME = dict.fromkeys(("guideme-index", "guideme-chapter", "guideme-back", "guideme-forward"),
                        "guideme.internal.screen.GuideScreen")


def guide_book(scenario, mc, expected):
    return (scenario == "hosted" and "auroral" in expected
            or scenario == "aenet" and mc in ("1.20.1", "26.2") and "fabricloader" not in expected)


COMMON = {
    "cold": ("auroral:cold_brewing_stand", "auroral:cold_brewing_stand", "ColdBrewingStandScreen"),
    "collect": ("itemcollectors:advanced_collector", "itemcollectors:filter_collector_container", "WidgetContainerScreen"),
    "solder": ("morered:soldering_table", "morered:soldering_table", "SolderingScreen"),
    "infuser": ("undergarden:infuser", "undergarden:infuser", "InfuserScreen"),
}
ATM10 = {
    "pot": ("botanypots:terracotta_botany_pot", "botanypots:basic_pot_menu", "BotanyPotScreen"),
    "hopper": ("botanypots:terracotta_hopper_botany_pot", "botanypots:hopper_pot_menu", "BotanyPotScreen"),
    "oak": ("botanypots:green_terracotta_hopper_botany_pot", "botanypots:hopper_pot_menu", "BotanyPotScreen"),
    "cheese": ("herbsandharvest:cheese_shelf", "herbsandharvest:cheese_shelf_menu", "CheeseShelfScreen"),
    "jar": ("herbsandharvest:jar", "herbsandharvest:jar_menu", "JarScreen"),
    "spice": ("herbsandharvest:spice_jar", "herbsandharvest:spice_jar_menu", "SpiceJarScreen"),
}
ATM11 = {
    "filter": ("morered:filter", "morered:filter", "SingleSlotMenuScreen"),
    "multi": ("morered:multifilter", "morered:multifilter", "StandardSizeContainerScreenFactory$StandardSizeContainerScreen"),
    "loader": ("morered:loader", "morered:loader", "LoaderScreen"),
    "mill": ("morered:stonemill", "morered:stonemill", "SingleSlotMenuScreen"),
}


SLOTS = {
    "cold": 41, "collect": 45, "solder": 37, "infuser": 40,
    "pot": 38, "hopper": 51, "oak": 51, "cheese": 40, "jar": 37, "spice": 37,
    "filter": 37, "multi": 63, "loader": 37, "mill": 37,
}


def infuser_frames(mc):
    return ("infuser-book-open", "infuser-book-search" if mc == "1.21.1" else "infuser-book-ghost",
            "host-totem-product")


def product_frames(label):
    if label == "host-cold":
        return (label + "-tooltip", label + "-working", label + "-product")
    if label == "host-infuser":
        return (label + "-working", label + "-product")
    if label in ("host-cheese", "host-pot", "host-hopper", "host-oak"):
        return (label + "-product",)
    return ()


def slots(label, mc):
    if mc == "1.20.1" and label in ("host-hopper", "host-oak"):
        return 50  # The older pot has no harvest tool cell.
    return SLOTS[label.removeprefix("host-")]


def routes(mc, loader):
    if mc == "1.20.1" or loader == "fabric":
        entries = {key: ATM10[key] for key in ("pot", "hopper", "oak")}
        if mc == "1.20.1":
            entries = {key: (block, "botanypots:pot_menu", screen) for key, (block, _, screen) in entries.items()}
        if loader == "forge":
            entries["solder"] = COMMON["solder"]
    elif mc == "1.21.11":
        entries = {key: COMMON[key] for key in ("cold", "solder")} | ATM11
    elif mc == "26.3":
        entries = {"cold": COMMON["cold"]}
    else:
        entries = COMMON | (ATM10 if mc == "1.21.1" else ATM11)
    return {"host-" + key: entry for key, entry in entries.items()}


def stage(mc, game):
    if mc in MORE_RED or mc == "26.3":
        files = list(PINS[mc]["forge" if mc == "1.20.1" else "neoforge"])
        if mc == "26.3":
            runtime, expected = "26.3.0.119", {"auroral": "26.3-1.5.12", "guideme": ae2.PINS[mc][1]["guideme"]}
            project, file, name, size, digest = next(row for row in ae2.EXTRA_FILES[mc] if row[0] == 1173950)
            files.append(dict(project=project, file=file, size=size, sha512=digest, path="mods/" + name))
        else:
            runtime, release, name, file, size, digest = MORE_RED[mc]
            files.append(dict(project=387638, file=file, size=size, sha512=digest, path="mods/" + name))
            expected = {"morered": release}
            if mc == "1.20.1":
                expected.update(botanypots="13.0.43", botanytrees="9.0.20", bookshelf="20.2.15", undergarden="0.8.14")
            else:
                expected.update(auroral="1.21.11-1.0.4", guideme="21.11.1-beta")
        for pin in files:
            pack.download(pin, game)
        return runtime, expected, {"source": "curseforge", "files": files}
    old = mc == "1.21.1"
    source = "atm10" if old else "atm11"
    lock = pack.read_lock(source)
    ids = {1422678, 395620, 438332, 454372, 387638, 379849, 1173950}
    expected = dict(auroral="1.21.1-1.1.6" if old else "26.1.2-1.5.12",
                    guideme=ae2.PINS[mc][1]["guideme"], itemcollectors="1.1.13", supermartijn642corelib="1.1.29",
                    morered="6.0.0.3" if old else "26.1.2.3", undergarden="0.9.7" if old else "0.9.9")
    if old:
        ids.update({353928, 411357, 228525, 1023259, 1130473, 398521})
        expected.update(farmersdelight="1.3.4", botanytrees="21.1.7")
        expected.update(botanypots="21.1.44", bookshelf="21.1.81", prickle="21.1.11", herbsandharvest="1.21.1-30")
    files = [pin for pin in lock["files"] if pin["project"] in ids]
    if {p["project"] for p in files} != ids:
        raise ValueError("Incomplete automatic window dependencies")
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files}
