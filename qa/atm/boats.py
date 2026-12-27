"""Fireproof Boats. Original 1.20.1 Forge release and both exact ATM builds."""

from . import pack

PROFILES = {"1.20.1": None, "1.21.1": "atm10", "26.1.2": "atm11"}
FORGE = {"project": 830962, "file": 4962737, "path": "mods/fireproofboats-1.20.1-1.0.3.jar", "size": 42562,
         "sha512": "d4b526fe255ffab471ca0d5ee33ad131d02dc0ed00ce47eb51e834a6f9cef312"
                   "2022b7b8f1e1db1db5ce64664e6ee776c3a14b73b5e62e9d53e199738e1726f7"}
SHARED_FRAMES = {"boats-sneak", "boats-riding", "boats-return"}
SHARED_CHECKS = {"boats-route", "boats-carried", "boats-authority", "boats-ridden", "boats-quick", "boats-balance",
                 "boats-reopened", "boats-removed"}
FRAMES = SHARED_FRAMES | {"boats-second", "boats-second-return"}
CHECKS = SHARED_CHECKS | {"boats-second-owner", "boats-second-return-owner", "boats-reach"}


def stage(version, game):
    source = PROFILES[version]
    if source:
        lock = pack.read_lock(source)
        pin, = [entry for entry in lock["files"] if entry["project"] == 830962]
        runtime = lock["neoforge"]
    else:
        pin, runtime = FORGE, "47.4.0"
    pack.download(pin, game)
    return runtime, {"fireproofboats": version + ("-1.0.4" if source else "-1.0.3")}, {"source": source, "files": [pin]}
