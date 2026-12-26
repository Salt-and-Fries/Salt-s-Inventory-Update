"""Compare actual pack menu registrations and SIU's handshake candidates.

This audit never opens a screen or treats a factory as proof of playability.
"""
from collections import Counter
import json

# These are the original, pinned *pack* registries. Counts include entries
# with no registered factory, e.g. menus opened by a private client packet.
ORIGINAL = {"atm10": (1259, 1237), "atm11": (1038, 1024)}
EXTRA = {
    "atm10": {"accessories_equipment", "aether_equipment", "curios_accessories", "ministrosity"},
    "atm11": {"curios_accessories"},
}
VANILLA = {"minecraft:" + name for name in (
    "anvil", "beacon", "blast_furnace", "brewing_stand", "cartography_table", "crafter_3x3", "crafting",
    "enchantment", "furnace", "generic_3x3", "grindstone", "hopper", "loom", "merchant", "shulker_box",
    "smithing", "smoker", "stonecutter", *(f"generic_9x{n}" for n in range(1, 7)),
)}
DESKTOP = "com.salts_inventory_update.client.InventoryDesktopScreen"
SCREENS = "net.minecraft.client.gui.screens.MenuScreens"


def compare(pack, root, out):
    native, desktop = (json.loads((root / role / "pack-menus.json").read_bytes())
                       for role in ("native", "desktop"))
    if (len(native), sum(bool(factory) for factory in native.values())) != ORIGINAL[pack]:
        raise ValueError(f"Unexpected original {pack} menu registry or factory count")
    expected = native | {"salts_inventory_compat:" + name: "" for name in EXTRA[pack]}
    for menu in VANILLA:
        if native.get(menu) != SCREENS:
            raise ValueError(f"Unexpected original screen owner for {menu}")
        expected[menu] = DESKTOP
    changed = sorted(menu for menu in expected.keys() | desktop.keys() if expected.get(menu) != desktop.get(menu))
    if changed:
        raise ValueError(f"Missing, added or replaced menu registrations in {pack}: {changed}")

    source = json.loads((root / "desktop" / "pack-capabilities.json").read_bytes())
    api, advertised = set(source["api"]), set(source["advertised"])
    if len(api) != len(source["api"]) or len(advertised) != len(source["advertised"]):
        raise ValueError("Duplicate menu capability")
    if not api <= advertised <= desktop.keys():
        raise ValueError(f"Missing API or unregistered capability: {sorted((api - advertised) | (advertised - desktop.keys()))}")
    automatic = {key for key, factory in native.items() if factory and not key.startswith("minecraft:")} - api
    if advertised - api != automatic:
        raise ValueError(f"Unexpected automatic menu coverage: {sorted((advertised - api) ^ automatic)}")

    routes = {}
    for menu, factory in sorted(desktop.items()):
        kind = ("API" if menu in api else "automatic" if menu in automatic else
                "vanilla desktop" if menu in VANILLA else "native" if factory else "no factory")
        routes[menu] = dict(candidate=kind, original=native.get(menu), desktop=factory)
    (root / "report" / "menu-routes.json").write_text(json.dumps(routes, indent=2) + "\n", encoding="utf8")
    print(f"\nAll {len(native)} original {pack.upper()} menu IDs retained. "
          f"{len(advertised)} advertised candidates. Actual opening and input require separate checks.\n", file=out)
    print("|Candidate|Count|\n|---|---:|", file=out)
    for name, count in sorted(Counter(row["candidate"] for row in routes.values()).items()):
        print(f"|{name}|{count}|", file=out)
