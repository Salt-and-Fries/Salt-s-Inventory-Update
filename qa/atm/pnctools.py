"""Portable PneumaticCraft menus and the five Charging Station upgrade screens."""
from . import pnc

PROFILES = pnc.PROFILES
stage = pnc.stage
CHARGER = pnc.PREFIX + "charging_station"
UPGRADES = {"armor": "PneumaticArmor", "drone": "Drone", "minigun": "Minigun",
            "jackhammer": "Jackhammer", "amadron": "Amadron"}
BLOCKS = {"pnc-upgrade-" + device: CHARGER for device in UPGRADES}
ITEMS = {"pnc-held-" + device: pnc.PREFIX + device for device in (
    "jackhammer", "minigun", "logistics_frame_active_provider", "logistics_frame_passive_provider",
    "logistics_frame_storage", "logistics_frame_default_storage", "logistics_frame_requester")}
SCREENS = {"jackhammer_setup": "JackHammerSetupScreen", "minigun_magazine": "MinigunMagazineScreen",
           "logistics_frame_provider": "semiblock.LogisticsProviderScreen",
           "logistics_frame_storage": "semiblock.LogisticsStorageScreen",
           "logistics_frame_requester": "semiblock.LogisticsRequesterScreen"}


def tool(item):
    device = item.removeprefix(pnc.PREFIX)
    name = {"jackhammer": "jackhammer_setup", "minigun": "minigun_magazine"}.get(
        device, device.replace("active_", "").replace("passive_", "").replace("default_", ""))
    return pnc.PREFIX + name, pnc.PKG + SCREENS[name]


FILTER = "pnc-held-logistics_frame_active_provider"
PICKERS = {"pnc-item-picker": pnc.PKG + "ItemSearcherScreen",
           "pnc-fluid-picker": pnc.PKG + "semiblock.LogisticsLiquidFilterScreen"}
FILTERED = {"pnc-item-filtered", "pnc-fluid-filtered"}


def route(label):
    if label in PICKERS or label in FILTERED:
        source = ITEMS[FILTER]
        menu, screen = tool(source)
        if label == "pnc-item-picker":
            menu = pnc.PREFIX + "item_searcher"
        return source, menu, PICKERS.get(label, screen)
    if label in ITEMS:
        return ITEMS[label], *tool(ITEMS[label])
    if label.endswith("-editor"):
        device = label.removeprefix("pnc-upgrade-").removesuffix("-editor")
        return CHARGER, pnc.PREFIX + "charging_" + device, pnc.PKG + "upgrademanager." + UPGRADES[device] + "UpgradeScreen"
    return CHARGER, CHARGER, pnc.PKG + "ChargingStationScreen"


FRAMES = {label + suffix for label in BLOCKS for suffix in ("-editor", "-back")}
