"""Sawmill and the seven Chipped workbenches, with production library versions."""
import json
from pathlib import Path

from . import amendments, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(amendments.PROFILES)
BENCHES = ("mason_table", "carpenters_table", "loom_table", "glassblower", "botanist_workbench",
           "alchemy_bench", "tinkering_table")
SAW = "host-sawmill"
MASON = "bench-mason_table"
FRAMES = {SAW, SAW + "-player", SAW + "-recipes", SAW + "-selected", SAW + "-result"}
CHECKS = {SAW + "-" + check for check in ("menu-type", "targets", "inventory", "paid-server", "session-closed")}


def routes(mc, loader):
    data = {SAW: ("sawmill:sawmill", "sawmill:sawmill", "net.mehvahdjukaar.sawmill.SawmillScreen")}
    if mc != "26.1.2":
        data.update({"bench-" + name: ("chipped:" + name, "chipped:workbench",
                     "earth.terrarium.chipped.client.screens.WorkbenchScreen") for name in BENCHES})
    return data


def pins(key):
    moonlight = pack.read_lock("atm10")["files"] if key == "1.21.1" else amendments.pins(key)
    core, = [pin for pin in moonlight if pin["project"] == 499980]
    return [*PINS[key], core]


def stage(mc, game):
    runtime, _, core = amendments.PROFILES[mc]
    if runtime == "atm10":
        runtime = pack.read_lock(runtime)["neoforge"]
    expected = {"moonlight": core, "sawmill": {
        "1.20.1": "1.20-1.4.11", "1.21.1": "1.21-1.9.3", "26.1.2": "26.1.2-1.9.4"}[mc]}
    if mc != "26.1.2":
        legacy = mc == "1.20.1"
        expected.update(chipped="3.0.7" if legacy else "4.0.2", athena="3.1.2" if legacy else "4.0.6",
                        resourcefullib="2.1.29" if legacy else "3.0.12")
    records = pins(mc)
    for record in records:
        pack.download(record, game)
    return runtime, expected, {"source": "curseforge", "files": records}
