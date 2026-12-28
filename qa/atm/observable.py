"""Observable native controls and persisted normalization. Never upload a profile."""
from . import catalogfiles, fabric, forge, fzzy, oritech, pack

PROFILES = ("1.20.1", "1.21.1")
SCREENS = dict.fromkeys(("profiler-home", "profiler-sampler", "profiler-reopen"), "observable.client.ProfileScreen")
SCREENS.update(dict.fromkeys(("profiler-settings", "profiler-off", "profiler-retained"),
                             "observable.client.ClientSettingsGui"))
FRAMES = set(SCREENS)
CHECKS = FRAMES | {"profiler-off-close", "profiler-restore", "profiler-exit"}


def inputs(mc, loader):
    files = catalogfiles.inputs(mc, loader, {"observable": "observable"}, {}, ("Native",))
    files.append(fzzy.kotlin(mc, loader))
    if loader == "fabric":
        arch = fabric.ARCHITECTURY if mc == "1.20.1" else next(p for p in oritech.FABRIC if p[0] == "lhGA9TYQ")
        project, file, name, digest = arch
        files.append(dict(project_id=project, version_id=file, filename=name, sha512=digest, mod="architectury"))
    elif loader == "forge":
        project, file, name, size, digest = forge.ARCHITECTURY
        files.append(dict(project_id=str(project), version_id=str(file), filename=name,
                          size=size, sha512=digest, curseforge=True))
    else:
        pin, = (f for f in pack.read_lock("atm10")["files"] if f["project"] == 419699)
        files.append(fzzy.archive(pin, "architectury"))
    return files


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = dict(observable="4.4.1" if mc == "1.20.1" else "5.4.4",
                    architectury="9.2.14" if mc == "1.20.1" else "13.0.12",
                    kotlinforforge=files[1]["filename"].split("-")[1])
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
