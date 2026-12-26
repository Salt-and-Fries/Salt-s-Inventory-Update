"""Factory Manager and Advanced Peripherals via the players' own machines and glasses."""
from . import cc, fabric, forge, pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
SFM = "ca.teamdman.sfm.client.screen.ManagerScreen"
AP = "de.srendi.advancedperipherals."
MANAGER = "sfm:manager"
PAGES = {
    "sfm-logs": "ca.teamdman.sfm.client.screen.LogsScreen",
    "sfm-examples": "ca.teamdman.sfm.client.screen.ExamplesScreen",
    "sfm-edit": "ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV",
}
PROGRAM = {"sfm-program": PAGES["sfm-edit"], "sfm-running": SFM, "sfm-review": PAGES["sfm-edit"]}
INVENTORY = "advancedperipherals:memory_card_container"
GLASSES = "advancedperipherals:smart_glasses_container"
CARD_STATES = ("ap-insert", "ap-bound", "ap-cleared")
CARD_CHECKS = {"ap-inventory-menu-type", "ap-inventory-layout", "ap-inserted", "ap-restored", "ap-owners",
               "ap-owner-server", "ap-clear-server", "ap-reject", "ap-shift-in-server", "ap-shift-out-server",
               "ap-bound-shift-in-server", "ap-bound-shift-out-server", "ap-replaced-closed"}
PACK_RELEASE = "1.21.1-0.8.2a"
GLASSES_STATES = ("ap-MODULES", "ap-PERIPHERALS", "ap-module", "ap-speaker", "ap-glasses-reopen")
KEYBOARD_STATES = ("ap-computer", "ap-keyboard", "ap-echo")

FORGE = [
    {"project": 306935, "file": 8370236, "path": "mods/Super Factory Manager (SFM)-MC1.20.1-4.34.0.jar",
     "size": 1621085, "sha512": "24d9b158a348f590998fc02e067bb01559530b2b7ca7fe3efea5293d4f3c3d03"
                               "6e7a9fe5c8e310f73eb3818bdd5142453d8cfc98c558f627a3c5f0f5bdf5780d"},
    {"project": 431725, "file": 8228409, "path": "mods/AdvancedPeripherals-1.20.1-0.7.48r.jar",
     "size": 885438, "sha512": "2e7f830c0b52411df40a5209adfcb321940b005d2caa85f4ef106af5cef571e1"
                              "3cacbb14ee931f875c95264734c30d61731b6354e0bed7fd07b4e29ca4d942d9"},
]
COMPUTER = cc.PINS["1.20.1"]["forge"]


class Factory:
    """Forge pack slice independent of AP 0.7.48r's native stale-owner regression."""
    PROFILES = ("1.20.1",)

    @staticmethod
    def blocks(mc):
        return {"sfm-manager": MANAGER, "sfm-tunnel": "sfm:tunnelled_manager"}

    @staticmethod
    def stage(mc, game):
        return _forge(game, peripherals=False)


def blocks(mc):
    result = Factory.blocks(mc)
    if mc != "26.1.2":
        result["ap-inventory"] = "advancedperipherals:inventory_manager"
    return result


def items(mc):
    return {"ap-glasses": "advancedperipherals:smart_glasses"} if mc == "1.21.1" else {}


def menu(label):
    if label == "ap-glasses" or label in GLASSES_STATES:
        return GLASSES
    if label in KEYBOARD_STATES:
        return "advancedperipherals:keyboard_container" if label == "ap-keyboard" else "computercraft:computer"
    return INVENTORY if label == "ap-inventory" or label in CARD_STATES else MANAGER


def _forge(game, *, peripherals):
    pins = FORGE if peripherals else [pin for pin in FORGE if pin["project"] == 306935]
    expected = {"sfm": "4.34.0"}
    for pin in pins:
        pack.download(pin, game)
    artifacts = forge.artifacts(game, pins)
    if peripherals:
        artifacts.append(fabric.artifact(COMPUTER, game))
        expected.update(advancedperipherals="0.7.48r", computercraft=COMPUTER["version"])
    return "47.4.0", expected, {"source": "forge", "artifacts": artifacts}


def stage(mc, game):
    if mc == "1.20.1":
        return _forge(game, peripherals=True)
    expected = {"sfm": "4.34.0"}
    source = "atm10" if mc == "1.21.1" else "atm11"
    lock = pack.read_lock(source)
    files = [pin for pin in lock["files"] if pin["project"] in (306935, 431725)]
    for pin in files:
        pack.download(pin, game)
    receipt = {"source": source, "files": files}
    if source == "atm10":
        _, modules, receipt["computercraft"] = cc.stage(game)
        expected.update(modules, advancedperipherals=PACK_RELEASE)
    return lock["neoforge"], expected, receipt
