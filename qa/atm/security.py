"""Owned Security Craft devices. Placement uses the normal block callbacks."""
from . import pack

RUNTIME = {"1.20.1": "47.4.0", "1.21.11": "21.11.42", "26.1.2": "26.1.2.130",
           "26.2": "26.2.0.93", "26.3": "26.3.0.119"}
PROFILES = ("1.21.1", *RUNTIME)
PROJECT = 64760
ROOT = "net.geforcemods.securitycraft.screen."
PINS = {
    "1.20.1": (8336490, 4995865, "587aa59ec4cdada8537d91c6353526f189aff9ece4df2d29cd5b1f0942c09971"
                                "3b319c0890016f2b75218aab243ec5a45f411f97c5df0f5b383b521883096208"),
    "1.21.11": (8336503, 5485545, "3c3742450e8e9a32022478420cc2ad42d810dc153b198ee791885d9d276995ad"
                                 "8cddc4951f643144853db19b655b8107ed0328502b7e8f640c3530dd2444c0c6"),
    "26.1.2": (8336505, 5509171, "f3e2f1d52f092b46b0254cde94b38599eb34a3c94c645f5f91b551160001a6ab"
                                "4d963aa4383f0371aee7c7a02bb01f84c83812b39da94ff753fff2a54da8eff4"),
    "26.2": (8611828, 5635388, "5225e3a8e4e5e68cccde3128bfeaa4478052eb9949ea1386a37ce0dc0b830446"
                              "09b37288e7a8c736a4b8df53dd2cc742aab4d8c22f331d3e0f33498f594b152b"),
    "26.3": (9139293, 5680875, "099284428d25b79b1464f5b4dcb9f6de4e98be939983f49c6a3d8a4ad5f41079"
                              "aa800803504085285acb890daf289bb119fe2621ea290cdd8088babfc0830432"),
}
BLOCKS = {"sc-" + path: "securitycraft:" + path for path in (
    "block_change_detector", "block_pocket_manager", "projector", "keycard_reader", "trophy_system",
    "secure_trading_station", "security_camera", "laser_block", "inventory_scanner", "alarm")}
BLOCKS["sc-storage"] = "securitycraft:inventory_scanner"
BLOCKS["sc-stock"] = "securitycraft:secure_trading_station"
BLOCKS["sc-walls"] = "securitycraft:block_pocket_manager"
TRANSFERS = ("sc-security_camera", "sc-keycard_reader", "sc-inventory_scanner", "sc-storage", "sc-projector", "sc-alarm",
             "sc-secure_trading_station", "sc-stock", "sc-walls")
ACTIVE = (*TRANSFERS, "sc-laser_block")
ITEMS = {"sc-held-" + path: "securitycraft:" + path for path in (
    "keycard_holder", "universal_block_reinforcer_lvl3", "disguise_module")}
VISITS = ("1.21.1", "26.1.2")
BOOK = ("security-book", "security-book-next", "security-book-restored")
PEER_CHECKS = ("peer-owner", "allowlisted", "peer-open", "peer-revoked", "peer-blocked")
DISGUISE = "sc-held-disguise_module"
VISIT_FRAMES = {**dict.fromkeys((DISGUISE + "-" + state for state in
                                ("second", "edited", "first", "restored")), DISGUISE),
                "sc-storage-confiscated": "sc-storage"}
KEYPADS = {"lock-" + path: "securitycraft:" + path for path in (
    "briefcase", "keypad_furnace", "keypad_smoker", "keypad_blast_furnace")}


def keypad_frames():
    frames = {}
    for label, device in KEYPADS.items():
        case = device == "securitycraft:briefcase"
        for state in ("setup", "confirm"):
            name = "BriefcasePasscodeScreen" if case else ("SetPasscodeScreen" if state == "setup" else "CheckPasscodeScreen")
            frames[label + "-" + state] = (device, ROOT + name, "", 0)
        for suffix in (("", "-loaded") if case else ("", "-loaded", "-lit", "-cooked")):
            frames[label + suffix] = (device, ROOT + "ItemInventoryScreen$Briefcase" if case else screen(device),
                                      "securitycraft:briefcase_inventory" if case else device, 48 if case else 39)
    return frames


def menu(source):
    return {"securitycraft:security_camera": "securitycraft:single_lens",
            "securitycraft:universal_block_reinforcer_lvl3": "securitycraft:block_reinforcer",
            "securitycraft:alarm": "securitycraft:customize_block",
            "securitycraft:keycard_reader": "securitycraft:keycard_setup"}.get(source, source)


def screen(source):
    path = menu(source).split(":")[1]
    if path == "keycard_holder":
        return ROOT + "ItemInventoryScreen$KeycardHolder"
    kind = "KeycardReader" if path == "keycard_setup" else path.title().replace("_", "")
    return ROOT + kind + "Screen"


def stage(version, game):
    release = "1.10.2.1-beta4" if version == "26.3" else "1.10.2.1"
    if version == "1.21.1":
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        pin = next(entry for entry in lock["files"] if entry["project"] == PROJECT)
    else:
        runtime = RUNTIME[version]
        number, size, digest = PINS[version]
        pin = {"project": PROJECT, "file": number, "path": f"mods/[{version}] SecurityCraft v{release}.jar",
               "size": size, "sha512": digest}
    pack.download(pin, game)
    return runtime, {"securitycraft": release}, {"files": [pin]}
