"""Curios runtimes and immutable releases shared by equipment profiles."""
from . import pack, relics


TARGETS = {
    "1.20.1": ("47.4.0", "5.14.1"),
    "1.21.1": ("atm10", "9.6.1"),
    "1.21.11": ("21.11.42", "14.0.0"),
    "26.1.2": ("atm11", "15.0.1"),
    "26.2": ("26.2.0.90", "16.0.1"),
    "26.3": ("26.3.0.100", "17.0.2"),
}
CURIOS = {
    "1.21.11": (7642217, 438685, "f23f03079091aca8287302803cc0fd8b238f91d85ac07dd6a5502fcadcd473ba"
                                "b5202ae3ad9de42963bcd8535ba79eefc4e86129f016659dd5eda513b959f6ca"),
    "26.2": (10294098, 441888, "6f654a900f629ffff339bd53dc1d71971b7aa73e5d7f22b5654c102a3fe79254"
                              "67e41886d7ecf35e7e34ef3a3542903b4d6fd705a16b3c3af58b27284606bf40"),
    "26.3": (9822276, 431794, "c643b99e9e1600d0de5a04bd35fb1def89b04254ddb3564d78ffbea13a29cb19"
                             "32e6c299880afc20af97f38601bf96806165f2c6066ee70cbe8c3d36528ae1d1"),
}


def pin(project, filename, identity):
    file_id, size, digest = identity
    return {"project": project, "file": file_id, "path": "mods/" + filename, "size": size, "sha512": digest}


def resolve(version, project=None, filename=None, releases=None, *, with_curios=True):
    """Resolve Curios alone or with the equipment provider under test."""
    runtime, release = TARGETS[version]
    source = runtime if runtime.startswith("atm") else None
    if source:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        entries = {entry["project"]: entry for entry in lock["files"]}
        files = [] if project is None else [entries[project]]
        if with_curios:
            files.append(entries[309927])
    else:
        files = [] if project is None else [pin(project, filename, releases[version])]
        if with_curios:
            if version == "1.20.1":
                files.append(next(entry for entry in relics.FORGE if entry["project"] == 309927))
            else:
                separator = "+" if version == "1.21.11" else "-"
                files.append(pin(309927, f"curios-neoforge-{release}{separator}{version}.jar", CURIOS[version]))
    return runtime, release + "+" + version, {"source": source, "files": files}
