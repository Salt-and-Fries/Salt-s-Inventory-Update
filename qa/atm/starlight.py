"""Exercise Eternal Starlight machines, storage, information screens and Gatekeeper trade."""

from . import categories, pack

PROFILES = {"1.21.1": "atm10"}
FABRIC = {
    "project_id": "1080592", "version_id": "9932328", "curseforge": True,
    "filename": "eternalstarlight-0.9.2-hotfix-1.21.1-fabric.jar", "size": 59590534,
    "sha512": "3287238d0e60627abb4fc7820342b21cdbf089bfbe27cbce97303e5f09d540be"
              "e99d1e3d45d515f5da985030cd0ddc02b1ee636fdf6f09e4ce3b042b6e23a208",
}
BLOCKS = {"starlight-" + label: "eternal_starlight:" + block for label, block in (
    ("crate", "golem_steel_crate"), ("catalyst", "crystalborn_catalyst"), ("alloy", "alloy_furnace"),
    ("waxed", "waxed_alloy_furnace"), ("oxidized", "oxidized_alloy_furnace"))}
PROCESS = {"starlight-catalyst-running": "starlight-catalyst", "starlight-alloy-coolant": "starlight-alloy",
           "starlight-alloy-running": "starlight-alloy",
           "starlight-alloy-result": "starlight-alloy"}
PAGES = {base + suffix: (owner, screen)
         for base, owner, screen in (("starlight-tablet", "book", "BookScreen"),
                                     ("starlight-eye", "seeking_eye", "SeekingEyeScreen"))
         for suffix in ("", "-next", "-back")}
PAGES.update({"gatekeeper-" + change: ("the_gatekeeper", "GatekeeperDialogueScreen")
              for change in ("dialogue", "refused", "permitted")})
MERCHANT = ("gatekeeper", "gatekeeper-pay")
CREATIVE = categories.STAR_FRAMES | {"categories-section-shift"}
FRAMES = set(BLOCKS) | set(PROCESS) | set(PAGES) | set(MERCHANT) | CREATIVE
CHECKS = {name + "-" + action for name in BLOCKS for action in
          ("captured-session", "route", "all-slots", "pickup-balance", "return-balance", "session-closed")}
CHECKS.update(("starlight-crate-recount", "starlight-crate-released", "starlight-alloy-coolant-route"))
CHECKS.update(categories.STAR_CHECKS | {"categories-closed"})
CHECKS.update(name + "-" + state for name in set(PROCESS.values()) for state in ("fuel", "authority"))
CHECKS.update(base + "-" + action for base in ("starlight-tablet", "starlight-eye")
              for action in ("open", "next", "back", "close", "retained"))
CHECKS.update("gatekeeper-" + action for action in (
    "ask", "refused", "confirm", "unlock", "again", "open", "bridge", "down", "up", "next",
    "row", "select", "cost", "take", "store", "close", "server"))


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    pin, = [f for f in lock["files"] if f["project"] == 1080592]
    pack.download(pin, game)
    expected = {"eternal_starlight": "0.9.2-hotfix+1.21.1-neoforge"}
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": [pin]}
