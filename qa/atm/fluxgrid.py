"""Both Flux Networks builds keep network administration in one provider-owned menu."""
from . import pack

PROFILES = {"1.20.1": "7.2.1.15", "1.21.1": "8.0.0"}
FORGE = {"project": 248020, "file": 5234697, "path": "mods/FluxNetworks-1.20.1-7.2.1.15.jar", "size": 515573,
         "sha512": "d8bba4f929cc7a167a97541c42c5085e0a239a5fe8386611cfd7775ad9b6bac4c27e775d00858068279b466f54e7b3c37271373931976f9bbdb28bf6382111be"}
MOD = "fluxnetworks"
PREFIX = "sonar.fluxnetworks.client.gui."
MENU = MOD + ":flux_menu"
BLOCKS = {"fn-" + name: MOD + ":" + name for name in (
    "flux_plug", "flux_point", "basic_flux_storage", "herculean_flux_storage",
    "gargantuan_flux_storage", "flux_controller")}
ITEMS = {"fn-" + name: MOD + ":" + name for name in ("flux_configurator", "admin_configurator")}
ROUTES = {**dict.fromkeys(BLOCKS, (MENU, PREFIX + "GuiFluxDeviceHome", 0)),
          **dict.fromkeys(ITEMS, (MENU, PREFIX + "GuiFluxAdminHome", 0))}
ACTIONS = {
    "fn-edited": "GuiFluxDeviceHome", "fn-edited-reopen": "GuiFluxDeviceHome",
    "fn-network-private": "tab.GuiTabCreate", "fn-network-select": "tab.GuiTabSelection", "fn-network-home": "GuiFluxDeviceHome",
    "fn-joined-home": "GuiFluxDeviceHome",
    **{"fn-joined-" + tab.lower(): "tab.GuiTab" + tab for tab in ("Wireless", "Connections", "Statistics", "Members", "Settings")},
}
FRAMES = set(ROUTES) | set(ACTIONS) | {"fn-name-tip"}
FRAMES.update(("fn-surge-on", "fn-surge-off"))
CHECKS = {label + suffix for label in ROUTES for suffix in ("-provider", "-return")}
CHECKS.update(("fn-surge-on-server", "fn-surge-off-server", "fn-edited-server", "fn-network-server",
               "fn-network-energy", "fn-joined-server"))
for page in ("selection", "wireless", "connections", "statistics", "members", "settings", "create", "home"):
    FRAMES.add("fn-" + page)
    CHECKS.add("fn-" + page + "-owner")


def stage(version, game):
    if version == "1.21.1":
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        file = next(item for item in lock["files"] if item["project"] == FORGE["project"])
    else:
        runtime, file = "47.4.0", FORGE
    pack.download(file, game)
    return runtime, {MOD: PROFILES[version]}, {"source": "atm10" if version == "1.21.1" else "forge", "files": [file]}
