"""Exercise all three Eternal Starlight machine/storage menus through their original block use."""

from . import pack

PROFILES = {"1.21.1": "atm10"}
BLOCKS = {"starlight-" + label: "eternal_starlight:" + block for label, block in (
    ("crate", "golem_steel_crate"), ("catalyst", "crystalborn_catalyst"), ("alloy", "alloy_furnace"),
    ("waxed", "waxed_alloy_furnace"), ("oxidized", "oxidized_alloy_furnace"))}
FRAMES = set(BLOCKS)
CHECKS = {name + "-" + action for name in BLOCKS for action in
          ("captured-session", "route", "all-slots", "pickup-balance", "return-balance", "session-closed")}
CHECKS.update(("starlight-crate-recount", "starlight-crate-released"))


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin, = [f for f in lock["files"] if f["project"] == 1080592]
    pack.download(pin, game)
    expected = {"eternal_starlight": "0.9.2-hotfix+1.21.1-neoforge"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": [pin]}
