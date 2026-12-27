"""Power meter and single-panel monitor, with GuideME on the two pack versions."""
from . import pack, pipez

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = {"meter-transfer", "meter-ports", "meter-powered"}
TABS = {"meter-graph", "meter-redstone", "meter-configuration", "meter-return",
        "meter-pause", "meter-invert", "meter-normal", "meter-limit"}
CHECKS = {"meter-server", "meter-mode", "meter-restore", "meter-server-restored", "meter-top-server",
          "meter-ports-server", "meter-power-server", "meter-disconnect-server"}


def blocks(version):
    kinds = ("meter",) if version == "1.20.1" else ("meter", "monitor")
    return {"meter-" + name: "energymeter:" + name for name in kinds}


def stage(version, game):
    if version == "1.20.1":
        files = [{"project": 532169, "file": 7676339, "path": "mods/energymeter-forge-1.20.1-1.0.1.jar",
                  "size": 129341, "sha512": "16c021ac5a91e97b5b06f2c7e1d929d05f11fbf0db6aa3938e5fbce3d97b71ab"
                                            "acc3ad5dd8ce541ff0b4347eb50a6b7e9c3052079f64f126ebed255a7a7215a9"}]
        loader, expected = "47.4.0", {"energymeter": "1.20.1-1.0.1"}
    else:
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        pins = {p["project"]: p for p in lock["files"]}
        files = [pins[532169], pins[1173950]]
        loader = lock["neoforge"]
        expected = {"energymeter": version + "-0.6.0", "guideme": "21.1.22" if version == "1.21.1" else "26.1.17-beta"}
    for pin in files:
        pack.download(pin, game)
    if version == "1.20.1":
        # The legacy meter samples only with a valid adjacent energy source or a Pipez connection.
        _, mods, receipt = pipez.stage(version, game)
        expected.update(mods)
        files.extend(receipt["files"])
    return loader, expected, {"files": files}
