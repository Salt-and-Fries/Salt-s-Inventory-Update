"""Place and equip a Training Dummy through the publisher's item and stick interaction."""
from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
FRAMES = {"dummy-open", "dummy-equipped", "dummy-configured", "dummy-reopened"}
CHECKS = {"dummy-route", "dummy-gear-server", "dummy-persisted", "dummy-layout", "dummy-returned", "dummy-closed"}
MENU = "trainingdummy:dummy"
SPAWNER = "trainingdummy:dummy_spawner"


def stage(version, destination, *, curios=True):
    lock = pack.read_lock(PROFILES[version])
    files = []
    if version == "1.21.1":
        # The older port is in scope through the ATM11 project, not in ATM10 itself.
        files.append(dict(project=1650278, file=10267966, size=799984,
                          path="mods/trainingdummy-1.12.0-mc21.1.jar",
                          sha512="cafe306c9bfa0747cef13206968a2f852a5fff13ae90b534a1ff14209fbe226c"
                                 "7a143f62e47f0eff33dcf20f8fc7cb13c1e5cd196dfb7ca1690be46b04294ca9"))
    else:
        dummy, = [f for f in lock["files"] if f["project"] == 1650278]
        files.append(dummy)
    expected = {"trainingdummy": "1.12.0+mc21.1" if version == "1.21.1" else "1.12.0+mc26.1.2"}
    if curios:
        accessory, = [f for f in lock["files"] if f["project"] == 309927]
        files.append(accessory)
        expected["curios"] = "9.6.1+1.21.1" if version == "1.21.1" else "15.0.1+26.1.2"
    for pin in files:
        pack.download(pin, destination)
    return lock["neoforge"], expected, {"files": files}
