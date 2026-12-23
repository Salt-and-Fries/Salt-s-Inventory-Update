"""Real BHC held-item menus. The Vigor Bow opens on a sneaking swing."""

from . import pack, relics


PROFILES = {
    "1.20.1": ("47.4.0", "1.2.0", "5.14.1"),
    "1.21.1": ("atm10", "1.6.0", "9.6.1"),
    "1.21.11": ("21.11.42", "1.6.0", "14.0.0"),
    "26.1.2": ("atm11", "1.9.0", "15.0.1"),
    "26.2": ("26.2.0.90", "1.8.0", "16.0.1"),
    "26.3": ("26.3.0.100", "1.9.0", "17.0.2"),
}
BHC = {
    "1.20.1": (7773813, 131759, "3128c4444e246218591fb2c29a81919b07ff37e6d5749cbf6d6647615ea03cff"
                               "3ebd6a0a099a7f568b8ab86c49874aa59d36fd162bcc718c76f12b4f57b96d5f"),
    "1.21.11": (7773910, 188082, "cd33b0b76ea36d15240140d0882121c18da0b52753ad4aabcec3756b7f2332ee"
                                "1c6496c51e459239ce9645038f97185171330fcaf34679fbaf0f1b67005118ea"),
    "26.2": (8658519, 189496, "fef65beb2d16409007d33d7bf078f31b84e68cf1a968f8325413c448d1fe6fcc"
                             "bfd33c1d1cfdf641c638f988c1f8a91ef22b16daa1061cf424f701701e390160"),
    "26.3": (9019429, 189208, "a1e5eea36a1a0da3134b6862baa9ddcb499fce23635d7d3ba0006bd372abfd08"
                             "cbd05637229a60aee8605c5f28f348ebb638ecbea97bdcf2c4a454cde6f3f0d8"),
}
CURIOS = {
    "1.21.11": (7642217, 438685, "f23f03079091aca8287302803cc0fd8b238f91d85ac07dd6a5502fcadcd473ba"
                                "b5202ae3ad9de42963bcd8535ba79eefc4e86129f016659dd5eda513b959f6ca"),
    "26.2": (10294098, 441888, "6f654a900f629ffff339bd53dc1d71971b7aa73e5d7f22b5654c102a3fe79254"
                              "67e41886d7ecf35e7e34ef3a3542903b4d6fd705a16b3c3af58b27284606bf40"),
    "26.3": (9822276, 431794, "c643b99e9e1600d0de5a04bd35fb1def89b04254ddb3564d78ffbea13a29cb19"
                             "32e6c299880afc20af97f38601bf96806165f2c6066ee70cbe8c3d36528ae1d1"),
}


def items(version):
    names = ["heart_amulet", "soul_heart_amulet", "blade_of_vitality"]
    if version != "1.20.1":
        names.append("vigor_bow")
    return {"bhc-" + name: "bhc:" + name for name in names}


def screen(item):
    return "com.traverse.bhc.client.screens." + item.split(":")[1].title().replace("_", "") + "Screen"


def pin(project, filename, identity):
    file_id, size, digest = identity
    return {"project": project, "file": file_id, "path": "mods/" + filename, "size": size, "sha512": digest}


def stage(version, game):
    runtime, release, curios = PROFILES[version]
    name = version + "-" + release
    source = runtime if runtime.startswith("atm") else None
    if source:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [next(entry for entry in lock["files"] if entry["project"] == project) for project in (282947, 309927)]
    else:
        files = [pin(282947, f"baubley-heart-canisters-{name}.jar", BHC[version])]
        if version == "1.20.1":
            files.append(next(entry for entry in relics.FORGE if entry["project"] == 309927))
        else:
            separator = "+" if version == "1.21.11" else "-"
            files.append(pin(309927, f"curios-neoforge-{curios}{separator}{version}.jar", CURIOS[version]))
    for entry in files:
        pack.download(entry, game)
    return runtime, {"bhc": name, "curios": curios + "+" + version}, {"source": source, "files": files}
