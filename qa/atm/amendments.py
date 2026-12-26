"""Lectern editing and automatic pickup with Amendments and Moonlight."""
import json
from pathlib import Path
from . import pack

PROFILES = {
    "1.20.1": ("47.4.0", "1.20-2.2.6", "1.20-2.16.40"),
    "1.21.1": ("atm10", "1.21-2.3.7", "1.21.1-3.9.6"),
    "26.1.2": ("26.1.2.130", "26.1.2-3.1.1", "26.1.2-4.4.5"),
}
BOOK = "net.mehvahdjukaar.amendments.client.gui.LecternBookEditScreen"
SIGNER = "net.mehvahdjukaar.amendments.client.gui.LecternBookSignScreen"
FRAMES = {"amendments-edit", "amendments-second", "amendments-reopen", "amendments-title"}
CHECKS = {"amendments-native", "amendments-server", "amendments-return", "amendments-signed"}


def pins(version):
    return json.loads(Path(__file__).with_name("amendments.json").read_bytes())[version]


def stage(version, game):
    source, mod, core = PROFILES[version]
    if source == "atm10":
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        records = [f for f in lock["files"] if f["project"] in (896746, 499980)]
    else:
        runtime = source
        records = pins(version)
    for record in records:
        pack.download(record, game)
    return runtime, {"amendments": mod, "moonlight": core}, {"source": source, "files": records}
