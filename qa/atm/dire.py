"""Just Dire Things machines, portable containers, and held tool settings."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
PKG = "com.direwolf20.justdirethings.client.screens."
PREFIX = "justdirethings:"
# Block menu classes and count of real machine and sample cells beyond the player's 36.
MACHINES = {
    "BlockBreakerT1": 1, "BlockBreakerT2": 10, "BlockPlacerT1": 1, "BlockPlacerT2": 10,
    "BlockSwapperT1": 0, "BlockSwapperT2": 9, "ClickerT1": 1, "ClickerT2": 10,
    "DropperT1": 1, "DropperT2": 18, "EnergyTransmitter": 10, "ExperienceHolder": 0,
    "FluidCollectorT1": 1, "FluidCollectorT2": 10, "FluidPlacerT1": 1, "FluidPlacerT2": 10,
    "GeneratorT1": 1, "GeneratorFluidT1": 1, "InventoryHolder": 46, "ItemCollector": 9,
    "ParadoxMachine": 0, "PlayerAccessor": 0, "SensorT1": 1, "SensorT2": 9,
}
BLOCKS = {"dire-" + name.lower(): PREFIX + ("inventory_holder" if name == "InventoryHolder" else name.lower())
          for name in MACHINES}
TOOLS = {
    "FuelCanister": ("fuel_canister", "fuelcanister", 37),
    "PocketGenerator": ("pocket_generator", "pocketgenerator", 37),
    "PotionCanister": ("potion_canister", "potioncanister_container", 37),
    "ToolSetting": ("ferricore_pickaxe", "tool_settings", 41),
}
ITEMS = {"dire-" + name.lower(): PREFIX + item for name, (item, _, _) in TOOLS.items()}
ROUTES = {"dire-" + name.lower(): (PKG + name + "Screen",
                                   PREFIX + ("item_collector" if name == "ItemCollector" else name.lower())
                                   + "_container", 36 + slots)
          for name, slots in MACHINES.items()}
ROUTES.update({"dire-" + name.lower(): (PKG + name + "Screen", PREFIX + menu, slots)
               for name, (_, menu, slots) in TOOLS.items()})

COPIER = ("dire-copier", "dire-copier-selected", "dire-copier-reopen")
PORTABLE = {"dire-fuel-filled": "dire-fuelcanister", "dire-potion-filled": "dire-potioncanister",
            "dire-generator-burning": "dire-pocketgenerator"}
FRAMES = {**PORTABLE, "dire-breaker-settings": "dire-blockbreakert2",
          "dire-holder-sent": "dire-inventoryholder", "dire-holder-restored": "dire-inventoryholder",
          "dire-sensor-states": "dire-sensort2",
          **{"dire-tool-" + state: "dire-toolsetting" for state in ("upgraded", "disabled", "bound")}}


def stage(version, game):
    ten = version == "1.21.1"
    source = "atm10" if ten else "atm11"
    lock = pack.read_lock(source)
    files = [next(entry for entry in lock["files"] if entry["project"] == 1002348)]
    pack.download(files[0], game)
    return lock["neoforge"], {"justdirethings": "1.5.7" if ten else "1.6.11"}, {"source": source, "files": files}
