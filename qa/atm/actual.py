"""Actually Additions from ATM10, including the optional Patchouli booklet."""
from . import pack, patchouli

MOD = "actuallyadditions"
ROOT = "de.ellpeck.actuallyadditions.mod.inventory.gui."
PROFILES = {"1.21.1": "1.3.26"}
# Source registry path, menu suffix, original screen and total wire slots.
MACHINES = {
    "bio_reactor": ("bioreactor", "GuiBioReactor", 44),
    "breaker": ("breaker", "GuiBreaker", 45),
    "placer": ("breaker", "GuiBreaker", 45),
    "canola_press": ("canola_press", "GuiCanolaPress", 37),
    "coal_generator": ("coal_generator", "GuiCoalGenerator", 37),
    "coffee_machine": ("coffee_machine", "GuiCoffeeMachine", 47),
    "long_range_breaker": ("directional_breaker", "GuiDirectionalBreaker", 45),
    "dropper": ("dropper", "GuiDropper", 45),
    "enervator": ("enervator", "GuiEnervator", 43),
    "energizer": ("energizer", "GuiEnergizer", 43),
    "farmer": ("farmer", "GuiFarmer", 48),
    "feeder": ("feeder", "GuiFeeder", 37),
    "fermenting_barrel": ("fermenting_barrel", "GuiFermentingBarrel", 36),
    "firework_box": ("firework_box", "GuiFireworkBox", 0),
    "fluid_collector": ("fluid_collector", "GuiFluidCollector", 36),
    "fluid_placer": ("fluid_collector", "GuiFluidCollector", 36),
    "powered_furnace": ("furnace_double", "GuiFurnaceDouble", 40),
    "crusher": ("grinder", "CrusherScreen", 39),
    "crusher_double": ("grinder", "CrusherScreen", 42),
    "laser_relay_item_advanced": ("laser_relay_item_whitelist", "GuiLaserRelayItemWhitelist", 60),
    "vertical_digger": ("miner", "GuiMiner", 45),
    "oil_generator": ("oil_generator", "GuiOilGenerator", 36),
    "phantom_placer": ("phantom_placer", "GuiPhantomPlacer", 45),
    "phantom_breaker": ("phantom_placer", "GuiPhantomPlacer", 45),
    "ranged_collector": ("ranged_collector", "GuiRangedCollector", 54),
    "xp_solidifier": ("xpsolidifier", "GuiXPSolidifier", 38),
}
GEAR = {
    "travelers_sack": ("sack", "SackGui", 68),
    "void_sack": ("void_sack", "VoidSackGui", 41),
    "drill_blue": ("drill", "GuiDrill", 41),
    "filter": ("filter", "GuiFilter", 60),
}
BLOCKS = {"aa-" + path: MOD + ":" + path for path in MACHINES}
ITEMS = {"aa-" + path: MOD + ":" + path for path in (*GEAR, "crafter_on_a_stick")}
BOOK = MOD + ":booklet"
PAGE = "vazkii.patchouli.client.book.gui.GuiBookLanding"
ROUTES = {"aa-" + path: (MOD + ":" + menu + "_container", ROOT + screen, slots)
          for path, (menu, screen, slots) in {**MACHINES, **GEAR}.items()}
ROUTES["aa-crafter_on_a_stick"] = ("minecraft:crafting", "net.minecraft.client.gui.screens.inventory.CraftingScreen", 46)
ACTIONS = {"aa-xp-result": "aa-xp_solidifier", "aa-relay-filtered": "aa-laser_relay_item_advanced",
           **dict.fromkeys(("aa-coffee-stalled", "aa-coffee-brewing", "aa-coffee-done"), "aa-coffee_machine")}
FRAMES = set(ROUTES) | {"aa-book"} | set(ACTIONS)
CHECKS = {"aa-xp-reject", "aa-xp-five", "aa-xp-retained", "aa-xp-all", "aa-xp-balance",
          "aa-coffee-resupply", "aa-coffee-balance", "aa-relay-duplicate", "aa-relay-balance",
          "aa-fluid_collector-title", "aa-fluid_placer-title", "aa-drill_blue-restored", "aa-drill_blue-server-restored",
          "aa-book-return", "aa-firework_box-return", "aa-crafter_on_a_stick-return", "aa-crafter_on_a_stick-crafting"}
for path in (set(MACHINES) | set(GEAR)) - {"firework_box"}:
    CHECKS.update("aa-" + path + "-" + phase for phase in ("layout", "captured-session", "session-closed"))
for path in GEAR:
    CHECKS.update("aa-" + path + "-" + phase for phase in ("client-lock", "server-lock", "released"))
for path in ("travelers_sack", "void_sack", "filter"):
    CHECKS.add("aa-" + path + "-conserved")
    FRAMES.add("aa-" + path + "-sample")
FRAMES.update(("aa-drill_blue-speed", "aa-drill_blue-loaded", "aa-travelers_sack-nested", "aa-void_sack-nested"))
for path, keys in {"powered_furnace": ["isAutoSplit"], "crusher_double": ["isAutoSplit"],
                   "vertical_digger": ["onlyMineOres"], "ranged_collector": ["isWhitelist"],
                   "travelers_sack": ["autoInsert", "isWhitelist"], "void_sack": ["autoInsert", "isWhitelist"]}.items():
    for key in keys:
        FRAMES.add("aa-" + path + "-" + key)
        CHECKS.add("aa-" + path + "-" + key + "-server")


def stage(version, game):
    lock = pack.read_lock("atm10")
    files = [next(f for f in lock["files"] if f["project"] == project) for project in (228404, 306770)]
    for record in files:
        pack.download(record, game)
    return lock["neoforge"], {MOD: PROFILES[version], "patchouli": patchouli.PACKS[version][1]}, {
        "source": "atm10", "files": files}
