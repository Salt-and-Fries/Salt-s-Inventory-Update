"""The 1.2.0 Routers endpoints with optional Mekanism filtering enabled."""

from . import fieldnet, pack

PROFILES = ("1.21.1",)


def blocks(mc):
    return {"bbl-" + name: "routers:" + name for name in fieldnet.ROUTERS[mc]}


def stage(mc, game):
    lock = pack.read_lock("atm10")
    mek, = (pin for pin in lock["files"] if pin["path"].endswith(f"/Mekanism-{mc}-10.7.19.85.jar"))
    router, = (pin for pin in fieldnet.PINS[mc] if pin[0] == 1334500)
    project, file, filename, size, digest = router
    files = [dict(project=project, file=file, path="mods/" + filename, size=size, sha512=digest), mek]
    for pin in files:
        pack.download(pin, game)
    expected = {"routers": fieldnet.RELEASES[mc][2], "mekanism": "10.7.19"}
    return lock["neoforge"], expected, {"source": "atm10", "files": files}
