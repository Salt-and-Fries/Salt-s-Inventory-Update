"""Recover a real operator backup. Only the modern release exposes a preview."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
BLOCKS = {}
FRAMES = {"ep-fall", "ep-highlight", "ep-restored"}
CHECKS = FRAMES | {"ep-respawn", "ep-locate", "ep-clear", "ep-grave", "ep-grave-server", "ep-save",
                   "ep-denied", "ep-denied-clean", "ep-conserved"}
PREVIEW = "dev.satherov.epitaphs.client.screen.PreviewScreen"
OLDER = {"project": 1325482, "file": 8741091, "path": "mods/epitaphs-2.2.0_neoforge_1.21.1.jar",
         "size": 233390, "sha512": "a40c9c7dffcc3e895c9f94a043170ada56428753afbce04a66298a66820f5248"
                                    "dd7427ddba5d2082587deb8c3266fecbe32b5845b3b53bbd4eebeed389766688"}


def stage(version, game):
    older = version == "1.21.1"
    lock = pack.read_lock("atm10" if older else "atm11")
    pin = OLDER if older else next(f for f in lock["files"] if f["project"] == OLDER["project"])
    pack.download(pin, game)
    return lock["neoforge"], {"epitaphs": "2.2.0" if older else "2.4.0"}, {"files": [pin]}
