"""EvilCraft with its own Cyclops dependency, without Integrated Dynamics."""
from . import cyclops

PROFILES = cyclops.PROFILES
MOD = "evilcraft"
PACKAGE = "org.cyclops.evilcraft.client.gui.container.ContainerScreen"
BLOCKS = {"evil-" + name: MOD + ":" + name for name in (
    "blood_infuser", "blood_chest", "spirit_reanimator", "sanguinary_environmental_accumulator",
    "spirit_furnace", "colossal_blood_chest")}
ITEMS = {"evil-item-" + name: MOD + ":" + name for name in (
    "primed_pendant", "exalted_crafter", "exalted_crafter_wooden", "exalted_crafter_empowered",
    "exalted_crafter_wooden_empowered", "origins_of_darkness")}
PAGES = dict.fromkeys(("evil-next", "evil-previous"), MOD + ":origins_of_darkness")
CRAFTING = dict.fromkeys(("evil-toggle", "evil-recipe", "evil-result", "evil-balance", "evil-return"),
                         MOD + ":exalted_crafter_wooden")
INFUSION = dict.fromkeys(("evil-infuse-upgrade", "evil-infuse-fill", "evil-infuse-work", "evil-infuse-done"),
                         MOD + ":blood_infuser")


def menu(source):
    return MOD + ":exalted_crafter" if source.startswith(MOD + ":exalted_crafter_") else source


def stage(mc, game):
    return cyclops.stage(mc, game, MOD)
