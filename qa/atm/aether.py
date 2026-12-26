"""The original Aether menus and bundled equipment providers, distinct from Aether II."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
BLOCKS = {"aether-" + key: "aether:" + key for key in ("altar", "freezer", "incubator")}
CYCLES = {label + "-" + state: block for label, block in BLOCKS.items()
          for state in ("recipes", "placed", "burning", "advanced", "finished")}
BOOK = "aether:book_of_lore"
ITEMS = {"aether-lore": BOOK}
PAGES = ("aether-lore-loaded", "aether-lore-next", "aether-lore-back")
FABRIC = {
    "1.20.1": (6800393, "aether-1.20.1-1.5.2-beta.9-fabric.jar", 51365899,
               "d2093416bca0680446dd15abbc923976e8636006bbca5685307baf70ae89aec2"
               "129d34d96fce1c5f6b4d838724fdb7f0e15cf50d1a8f3348e3dc6435293e8bee"),
    "1.21.1": (7062820, "aether-1.21.1-1.5.11-fabric.jar", 40931095,
               "de78675eb2719965cb1378113cc443c43039ff706ed70824355267f40286ab3a"
               "bfb3065778ab711a43615c818362dad5e4dca672c3568d90b14b1a86a9037e04"),
}
ACCESSORIES = {"project_id": "jtmvUHXj", "version_id": "mee7rWXz",
               "filename": "accessories-fabric-1.0.0-beta.49+1.20.1.jar",
               "sha512": "0192a74390679bc294922281dd021fa0686303dbfda25c86b0d5f5771b392221"
                         "854816927b8865fe7c29100110a16b460dba2d6218c3202b150ff75515425ce6"}


# The standalone wearables profile has no optional renderer. Aether exercises
# the other side of the Fabric beta49 integration with Sodium and Indium.
RENDERER = [
    {"project_id": "AANobbMI", "version_id": "OihdIimA", "filename": "sodium-fabric-0.5.13+mc1.20.1.jar",
     "sha512": "81c64f9c2d3402dfa43ee54d8f5a054f5243bfb08984e3addcab9fe885073c79"
               "c43c1c8c41e8f30b625d26a656f82a8e5f370bbbbf222ff1c08f4b324edb7ea4"},
    {"project_id": "Orvt0mRa", "version_id": "nQHYSjxO", "filename": "indium-1.0.36+mc1.20.1.jar",
     "sha512": "7c5a1851f1fc08ae69318e151d07151fabba6cda2a24616c9251e1a4e5b96945"
               "3e88b97d60f926271d60e3511bfc6fa05a64a108466efb7f29bec4519547e0c9"},
]


def renderer_args(profile):
    if profile == "aether-1.20.1-fabric":
        return ["-I", "functional-tests/atm-reference/legacy-renderer.init.gradle"]
    return []


def stage_forge(directory):
    # This release's name says NeoForge, but its manifest uses Forge 47 and bundles Curios.
    pin = {"project": 255308, "file": 6134920, "path": "mods/aether-1.20.1-1.5.2-neoforge.jar",
           "size": 39746319, "sha512": "e45d040345b86b7bb9f4548477937932c3fc2bcb72bad0f0246b50282eaf445f"
                                       "70c8af8264ee6290bc24ef9981802f791c0ee0cb9b710b07d1d99bf360f48131"}
    pack.download(pin, directory)
    return "47.4.0", {"aether": "1.20.1-1.5.2-neoforge", "curios": "5.6.1+1.20.1"}, {"source": "forge", "files": [pin]}


def stage(mc, game):
    if mc == "1.20.1":
        return stage_forge(game)
    lock = pack.read_lock("atm10")
    files = [f for f in lock["files"] if f["project"] in (255308, 532610)]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], {"aether": "1.5.10", "accessories": "1.1.0-beta.48+1.21.1",
                              "cumulus_menus": "2.0.7", "nitrogen_internals": "1.1.25"}, {
        "source": "atm10", "files": files}
