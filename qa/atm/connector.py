"""Shift-use the Pipe Connector in air and persist the selected pathfinder across dismissal."""
from . import catalogfiles, fabric, pack

RELEASES = {"1.20.1": "0.3.9", "1.21.1": "0.5.30", "26.1.2": "0.6.13"}
PROFILES = tuple(RELEASES)
FRAMES = {"connector-open", "connector-astar", "connector-reopen", "connector-restored"}
CHECKS = FRAMES | {label + "-native" for label in FRAMES} | {
    "connector-close", "connector-exit", "connector-astar-server", "connector-restored-server"}


def stage(mc, game, audited=False):
    if mc == "26.1.2" and not audited:
        lock = pack.read_lock("atm11")
        pin, = (entry for entry in lock["files"] if entry["project"] == 846168)
        pack.download(pin, game)
        return lock["neoforge"], {"pipe_connector": "0.6.12"}, {"files": [pin], "source": "atm11"}
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin, = catalogfiles.inputs(mc, loader, {"pipe-connector": "pipe_connector"}, {}, ("Native",))
    return catalogfiles.runtime(mc, loader), {"pipe_connector": RELEASES[mc]}, {
        "artifacts": [fabric.artifact(pin, game)]}
