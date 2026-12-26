"""Real block openings for candidate automatic windows from both pack exports."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
FRAMES = CHECKS = ()
COMMON = {
    "cold": ("auroral:cold_brewing_stand", "auroral:cold_brewing_stand", "ColdBrewingStandScreen"),
    "collect": ("itemcollectors:advanced_collector", "itemcollectors:filter_collector_container", "WidgetContainerScreen"),
    "solder": ("morered:soldering_table", "morered:soldering_table", "SolderingScreen"),
    "infuser": ("undergarden:infuser", "undergarden:infuser", "InfuserScreen"),
}
ATM10 = {
    "pot": ("botanypots:terracotta_botany_pot", "botanypots:basic_pot_menu", "BotanyPotScreen"),
    "hopper": ("botanypots:terracotta_hopper_botany_pot", "botanypots:hopper_pot_menu", "BotanyPotScreen"),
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
    "pot": 38, "hopper": 51, "cheese": 40, "jar": 37, "spice": 37,
    "filter": 37, "multi": 63, "loader": 37, "mill": 37,
}


def slots(label):
    return SLOTS[label.removeprefix("host-")]


def routes(mc):
    return {"host-" + key: entry for key, entry in (COMMON | (ATM10 if mc == "1.21.1" else ATM11)).items()}


def stage(mc, game):
    old = mc == "1.21.1"
    source = "atm10" if old else "atm11"
    lock = pack.read_lock(source)
    ids = {1422678, 395620, 438332, 454372, 387638, 379849}
    expected = dict(auroral="1.21.1-1.1.6" if old else "26.1.2-1.5.12",
                    itemcollectors="1.1.13", supermartijn642corelib="1.1.29",
                    morered="6.0.0.3" if old else "26.1.2.3", undergarden="0.9.7" if old else "0.9.9")
    if old:
        ids.update({353928, 228525, 1023259, 1130473})
        expected.update(botanypots="21.1.44", bookshelf="21.1.81", prickle="21.1.11", herbsandharvest="1.21.1-30")
    files = [pin for pin in lock["files"] if pin["project"] in ids]
    if {p["project"] for p in files} != ids:
        raise ValueError("Incomplete automatic window dependencies")
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files}
