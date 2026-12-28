"""Extreme Reactors machine controllers, access ports, charging and sided IO."""
from . import pack

PROFILES = {"1.20.1": ("47.4.0", "2.1.48", "2.0.97"), "1.21.1": ("atm10", "2.4.21", "2.4.28")}
FORGE = [
    {"project": 247921, "file": 7344725, "path": "mods/ZeroCore2-1.20.1-2.1.48.jar", "size": 1341342,
     "sha512": "0fd88a355eb4659a420a1eabd09c71e30f6920d31ef0717eefc889af70428bd5d6a48b3cee1698961d641f2879c7592dd4d1a3bba14daa1f5747561f55c0b098"},
    {"project": 250277, "file": 7344727, "path": "mods/ExtremeReactors2-1.20.1-2.0.97.jar", "size": 2578824,
     "sha512": "85df9131c486f0c1f9458c728f30dcfe26b718c04958934c2ffd7a8cdf6407706dbc301cf26c858fffafae25df87b34fc49d809e195d2b8d3a2fc081f0c28d21"},
]
BLOCKS, ITEMS, ROUTES = {}, {}, {}
PREFIX = "it.zerono.mods.extremereactors.gamecontent.multiblock."


def _route(machine, part, screen, slots=0, *, menu=None, block=None):
    label = "er-" + machine + "-" + part
    prefix = "reinforced_" if machine in ("reactor", "turbine") else ""
    BLOCKS[label] = "bigreactors:" + prefix + machine + (block or part)
    ROUTES[label] = ("bigreactors:" + machine + (menu or part),
                     PREFIX + machine + ".client.screen." + machine.title() + screen + "Screen", slots)


for generator in ("reactor", "turbine"):
    _route(generator, "controller", "Controller")
    _route(generator, "chargingport", "ChargingPort", 38, block="chargingportfe")
    _route(generator, "redstoneport", "RedstonePort")
    _route(generator, "fluidport", "FluidPort", block="fluidport_forge_passive")
_route("reactor", "accessport", "SolidAccessPort", 38, block="solidaccessport")
_route("reactor", "accessportfluid", "FluidAccessPort", block="fluidaccessport")
_route("reactor", "controlrod", "ControlRod")
_route("fluidizer", "controller", "Controller")
_route("fluidizer", "solidinjector", "SolidInjector", 37)
_route("reprocessor", "controller", "Controller")
_route("reprocessor", "wasteinjector", "AccessPort", 37, menu="accessport")
_route("reprocessor", "outputport", "AccessPort", 37, menu="accessport")
_route("energizer", "controller", "Controller")
_route("energizer", "powerport", "PowerPort", block="powerportfe")
_route("energizer", "chargingport", "ChargingPort", 38, block="chargingportfe")

FRAMES = set(ROUTES)
FRAMES.update(("er-start", "er-stop", "er-cyanite", "er-charging", "er-ejected", "er-fuel-return", "er-waste-return"))
CHECKS = {label + "-formed" for label in ROUTES}
CHECKS.update(("er-start-server", "er-stop-server", "er-cyanite-server", "er-cyanite-conserved"))
CHECKS.update(("er-fueled", "er-generated", "er-charged-return",
               "er-fuel-inside", "er-waste-separate", "er-fuel-conserved", "er-waste-inside",
               "er-waste-manual", "er-waste-conserved", "er-sustained"))
for label, (_, _, count) in ROUTES.items():
    checks = ("layout", "conserved", "captured-session", "session-closed") if count else ("dashboard", "return")
    CHECKS.update(label + "-" + name for name in checks)
for operation in ("input", "output"):
    FRAMES.add("er-reactor-accessport-" + operation)
    CHECKS.add("er-reactor-accessport-" + operation + "-server")


def stage(version, game):
    source, lib, machines = PROFILES[version]
    if source == "atm10":
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [next(item for item in lock["files"] if item["project"] == row["project"]) for row in FORGE]
    else:
        runtime, files = source, FORGE
    for record in files:
        pack.download(record, game)
    return runtime, {"zerocore": f"{version}-{lib}", "bigreactors": f"{version}-{machines}"}, {
        "source": source, "files": files}
