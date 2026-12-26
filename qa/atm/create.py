"""Create's original registry, including the 1.20.1 Fabric release."""
from . import pack, tanks


PROFILES = ("1.20.1", "1.21.1")
ROOT = "com.simibubi.create.content."
FABRIC = {
    "project_id": "Xbc0uyRg", "version_id": "HAqwA6X1",
    "filename": "create-fabric-6.0.8.1+build.1744-mc1.20.1.jar",
    "sha512": "6edaddb93bc87bf8204376d3ceddd3e3dfec1d716556a5925802f2ade59ce5a6"
              "60ded50088fa94188842ff83fc29445363dfa5d423e425b1574092833b6fa896",
}


def stage(version, game):
    if version == "1.20.1":
        release, file_id, size, digest = tanks.FORGE_MOUNTED["create"]
        pin = {"path": f"mods/create-{version}-{release}.jar", "file": file_id, "size": size, "sha512": digest}
        runtime, source = tanks.PORT_PROFILES[version][0], "curseforge"
    elif version == "1.21.1":
        lock = pack.read_lock("atm10")
        pin, = [f for f in lock["files"] if f["project"] == 328085]
        runtime, source, release = lock["neoforge"], "atm10", "6.0.10"
    else:
        raise ValueError(f"Missing Create release on {version}")
    pack.download(pin, game)
    return runtime, {"create": release}, {"source": source, "files": [pin]}

