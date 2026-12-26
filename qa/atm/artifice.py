"""Iron's Arms 'n Artifice modifier menu through the publisher's inventory key."""

from . import ae2, pack


PROFILES = {"1.20.1": "47.4.0", "1.21.1": "atm10", "26.1.2": "atm11"}
ITEMS = {"artifice-flintlock": "irons_artifice:flintlock", "artifice-musket": "irons_artifice:musket"}
SCREEN = "io.redspace.irons_artifice.menu.GunModifierScreen"
FRAMES = set(ITEMS) | {"artifice-bullets"} | {label + "-loaded" for label in ITEMS}
CHECKS = {name + "-" + phase for name in ITEMS for phase in (
    "captured-session", "client-lock", "server-lock", "released", "menu-type", "api-definition",
    "sockets", "restored", "server-restored", "session-closed")}
CHECKS.update({"artifice-chest-captured-session", "artifice-bullets-server", "artifice-clear-server",
               "artifice-stored-server", "artifice-stored-clear-server", "artifice-transfer-server"})
ARTIFICE = {
    "1.20.1": (9618888, 2237694, "be7207c67b8057b4f495260667243a41e3c362a7836e86194b5cf6cd6823e280"
                                "d58e48c85398fb04a8fc660a792e7898bc1ea790c84c2131b63c7b0534e8b6d4"),
    "1.21.1": (9618954, 1612273, "f46bb3a07f7f3c7aeca7e288d526b4b69062f82503b1e008438338a6122d3ef5"
                                "270b72ff5a964e992d3a079d5ee6366887e0dc890c933fe92af23d556804057f"),
}
IRON_LIB = (1492763, 10346675, "irons_lib-1.20.1-2.5.0.jar", 1178616,
            "b2146d3b238517b8a42735b00a16775e1ddfbd7650f89873d8be6462a811bbea"
            "f6cd64a885a0b7002444857dc20ff281ce61fda5f024ec9a00ae0b2d93441ecd")

MOUSE_TWEAKS = (60089, 5338457, "MouseTweaks-forge-mc1.20.1-2.25.1.jar", 76237,
                "a3bb0272c0a1a3be9250dfee030bb8f86217fa6a32bd534be8c940fdd8c466c8"
                "00c2df85874877983ced36ecfc28c8ced6c0d42107c1ab621385b4be9a7c65eb")


def stage(version, game):
    runtime = PROFILES[version]
    source = runtime if runtime.startswith("atm") else None
    expected = {"irons_artifice": version + "-1.2.0", "irons_lib": version + "-2.5.0"}
    # Both packs use Mouse Tweaks. Its normal slot transfer must yield to
    # bullet selection and to vanilla bundle selection on modern clients.
    pins = []
    if source:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        projects = {1492763, 388172, 60089}
        expected["mousetweaks"] = "2.26.1" if source == "atm10" else "2.31"
        if source == "atm11":
            projects.add(1650193)
        pins.extend(entry for entry in lock["files"] if entry["project"] in projects)
        expected["geckolib"] = "4.9.6" if source == "atm10" else "5.5.3"
    else:
        expected.update(geckolib="4.8.6", mousetweaks="2.25.1")
        gecko, = (pin for pin in ae2.FORGE_FILES if pin[0] == 388172)
        for project, file, name, size, digest in (IRON_LIB, gecko, MOUSE_TWEAKS):
            pins.append({"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest})
    if version in ARTIFICE:
        file, size, digest = ARTIFICE[version]
        pins.append({"project": 1650193, "file": file, "path": f"mods/irons_artifice-{version}-1.2.0.jar",
                     "size": size, "sha512": digest})
    for pin in pins:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": pins}
