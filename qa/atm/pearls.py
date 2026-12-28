"""Normal and endless Gate Pearl tooltips with native modifier and wheel input."""
from . import attributes, catalogfiles, catalogitems, fabric, pack

PROFILES = tuple(attributes.PROFILES)
FRAMES, CHECKS = catalogitems.transfers(("nights", "blaze"))
VIEWS = {"pearl-" + name: "net.minecraft.client.gui.screens.inventory.InventoryScreen" for name in
         ("nights", "wave", "wave-next", "penalties", "rules", "blaze", "modifier", "modifier-next")}
CHECKS.update(VIEWS)
CHECKS.update(("pearl-closed", "pearl-wave-restored", "pearl-modifier-restored"))


def stage(mc, game):
    runtime, expected, receipt = attributes.stage(mc, game)
    expected["gateways"] = {"1.20.1": "4.2.6", "1.21.1": "5.1.0", "26.1.2": "6.0.2"}[mc]
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin, = catalogfiles.inputs(mc, loader, {"gateways-to-eternity": "gateways"},
                               {"5xh4aALL": "GatewaysToEternity-1.20.1-4.2.6.jar",
                                "FNtkt80G": "GatewaysToEternity-1.21.1-5.1.0.jar"}, ("Native",))
    receipt.setdefault("artifacts", []).append(fabric.artifact(pin, game))
    return runtime, expected, receipt


class Pack:
    PROFILES = ("1.21.1",)
    FRAMES = FRAMES
    CHECKS = CHECKS
    VIEWS = VIEWS

    @staticmethod
    def stage(mc, game):
        runtime, expected, receipt = attributes.stage(mc, game)
        pin, = [entry for entry in pack.read_lock("atm10")["files"] if entry["project"] == 417802]
        pack.download(pin, game)
        receipt["files"].append(pin)
        expected["gateways"] = "5.1.0"
        return runtime, expected, receipt
