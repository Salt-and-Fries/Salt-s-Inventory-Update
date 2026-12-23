"""EvilCraft with its own Cyclops dependency, without Integrated Dynamics."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
MOD = "evilcraft"
PACKAGE = "org.cyclops.evilcraft.client.gui.container.ContainerScreen"
BLOCKS = {"evil-" + name: MOD + ":" + name for name in (
    "blood_infuser", "blood_chest", "spirit_reanimator", "sanguinary_environmental_accumulator",
    "spirit_furnace", "colossal_blood_chest")}
ITEMS = {"evil-item-" + name: MOD + ":" + name for name in (
    "primed_pendant", "exalted_crafter", "exalted_crafter_wooden", "exalted_crafter_empowered",
    "exalted_crafter_wooden_empowered", "origins_of_darkness")}
PAGES = dict.fromkeys(("evil-next", "evil-previous"), MOD + ":origins_of_darkness")
CRAFTING = dict.fromkeys(("evil-toggle", "evil-recipe", "evil-result"), MOD + ":exalted_crafter_wooden")


def menu(source):
    return MOD + ":exalted_crafter" if source.startswith(MOD + ":exalted_crafter_") else source


def stage(mc, game):
    source = {"1.21.1": "atm10", "26.1.2": "atm11"}[mc]
    lock = pack.read_lock(source)
    expected = ({"cyclopscore": "1.30.4", MOD: "1.2.103"} if mc == "1.21.1" else
                {"cyclopscore": "1.31.8", MOD: "1.2.114"})
    files = []
    for project in (232758, 74610):
        entry, = [f for f in lock["files"] if f["project"] == project]
        pack.download(entry, game)
        files.append(entry)
    return lock["neoforge"], expected, {"source": source, "files": files}
