"""Classic Pipes inventory editors and the connected request terminal."""
from . import pack


PROFILES = {"1.20.1": "47.4.29", "1.21.1": "atm10", "1.21.11": "21.11.42", "26.1.2": "atm11", "26.2": "26.2.0.90"}
MOD = "classicpipes"
PKG = "jagm.classicpipes.client.screen."
# File ID, size and SHA-512 for the matching publisher archives.
FABRIC = {
    "1.20.1": (8668687, 767072,
        "0517f4db26cd4463dd3d79e3677eba14ef285f7b6759b5ba6b09c5ac9e6e0913"
        "6c9ed33850c1f4807dfbae8223bfd6ad3840ae536aee0d7fff17c85fdea631ab"),
    "1.21.1": (8668691, 751297,
        "f2f1cbbee906618e6d5b77547629b708da767a5ec00ad9b8149af57e0ea14d1f"
        "e1b0da20fc2807b7086c3cb33c862185a981296bf0611fa9f020f63ae166d0a1"),
    "1.21.11": (7853069, 746784,
        "b6c5ed9d7f6e4c03cb1225afd1d4ebaa57cf03a6dd3ae03241a5dc56b16461a7"
        "ed07a414a6978214031a60a654835372e147242b90e8fd15658c10fb56025d01"),
    "26.1.2": (8668701, 795400,
        "54fb2d9fc7fac36eacd874f530018af4248d2f11c2a7d8a6e9534a1dc13cc75b"
        "74673ece47898a34d2f2e08763d930c9e5d596519b1d5b8ecc89ba4bb2bfd996"),
    "26.2": (8668707, 777793,
        "6bef3911732da07d60dddf764d9dd671eb1b50713855a3748f103461ca9fff60"
        "e199d84e3352032cac5f6d1ef7ec465ba556e3bfa84f81325380d79e1882a555"),
}
FORGE_FAMILY = {
    "1.20.1": (8668708, 776366,
        "a27e6a6f8bc5050933dd73368e7b2f038a5b1cbf5c43b00d80adc469ac99f54a"
        "b9bf0de48a6e0e807eb9815d38f6fac6f17a2aa6bfc2547ae98438085fffa339"),
    "1.21.1": (8668742, 740803,
        "3dee5eae85bf7c10acc96db26a51f0592eb83157a64df2983704c2cecef132b6"
        "dd9c97cf4646b1e5e73bf9d262741a0a1e747d1005336d31ec5958b049dec4a7"),
    "1.21.11": (7853083, 738468,
        "3c911d354a8b665e72b3b3d6e1ceaf51d09bec69718022536a03b0d782fc4133"
        "749fe337d1362386be0b7d25d7a4e7b3158ddc74087ad95dab4cdcadfb47d96c"),
    "26.1.2": (8668755, 762363,
        "8c410cb35c1dd046c8f8c6e79104454f21ea5c2cf433301564cee080b3e58654"
        "906a03257152da6ee3266151d419e99f93a53bcae1af62683991cbd3772a7bad"),
    "26.2": (8668761, 762190,
        "43cc168574f8768318c9e6a90aee4aacb763290ceeced89e1728d56b889fa24a"
        "e24da67b9974a4f6cb01cd4ff33c2785561f9dcc07f5d701e8d5be69456cfe30"),
}
CELLS = {"diamond": 90, "diamond_fluid": 90, "advanced_copper": 45, "advanced_copper_fluid": 45,
         "routing": 45, "provider": 45, "stocking": 45, "matching": 36, "storage": 36,
         "recipe": 46, "request": 0}
BLOCKS = {"classic-" + key: f"{MOD}:{key}_pipe" for key in CELLS}
FRAMES = {"classic-provider-sample": "classic-provider",
          **{"classic-request-" + state: "classic-request" for state in
             ("updated", "amount", "return", "one", "stock", "next", "page", "search", "filtered")}}


def route(label):
    key = label.removeprefix("classic-")
    name = "request" if key == "request" else key + "_pipe"
    screen = "".join(part.title() for part in name.split("_")) + "Screen"
    return PKG + screen, f"{MOD}:{name}", CELLS[key]


def release(version):
    return "1.1.0" if version == "1.21.11" else "1.1.7"


def stage(version, game):
    source = runtime = PROFILES[version]
    if source in ("atm10", "atm11"):
        runtime = pack.read_lock(source)["neoforge"]
    file, size, digest = FORGE_FAMILY[version]
    loader = "forge" if version == "1.20.1" else "neoforge"
    name = f"{MOD}-{loader}-{version}-{release(version)}.jar"
    pin = {"project": 1351745, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
    pack.download(pin, game)
    expected, receipt = {MOD: release(version)}, {"source": source, "files": [pin]}
    if source in ("atm10", "atm11"):
        from . import catalog
        catalog.stage(version, game, expected, receipt)
    return runtime, expected, receipt
