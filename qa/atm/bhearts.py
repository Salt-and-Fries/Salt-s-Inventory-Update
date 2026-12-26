"""Real BHC held-item menus. The Vigor Bow opens on a sneaking swing."""

from . import curios, pack

AMULETS = ("bhc-heart_amulet", "bhc-soul_heart_amulet")


PROFILES = {
    "1.20.1": "1.2.0",
    "1.21.1": "1.6.0",
    "1.21.11": "1.6.0",
    "26.1.2": "1.9.0",
    "26.2": "1.8.0",
    "26.3": "1.9.0",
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


def items(version):
    names = [label.removeprefix("bhc-") for label in AMULETS] + ["blade_of_vitality"]
    if version != "1.20.1":
        names.append("vigor_bow")
    return {"bhc-" + name: "bhc:" + name for name in names}


def combat(version):
    if version not in ("1.21.1", "26.1.2"):
        return ()
    return tuple(f"combat-{name}-{state}" for name in items(version) if name not in AMULETS
                 for state in ("empty", "socketed"))


def screen(item):
    return "com.traverse.bhc.client.screens." + item.split(":")[1].title().replace("_", "") + "Screen"


def stage(version, game):
    name = version + "-" + PROFILES[version]
    runtime, accessory, receipt = curios.resolve(version, 282947, f"baubley-heart-canisters-{name}.jar", BHC)
    for entry in receipt["files"]:
        pack.download(entry, game)
    return runtime, {"bhc": name, "curios": accessory}, receipt
