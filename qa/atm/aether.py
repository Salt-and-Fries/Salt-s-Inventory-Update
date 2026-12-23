"""The original Aether menus and bundled equipment providers, distinct from Aether II."""
from . import forge, pack

BLOCKS = {"aether-" + key: "aether:" + key for key in ("altar", "freezer", "incubator")}
BOOK = "aether:book_of_lore"
ITEMS = {"aether-lore": BOOK}
PAGES = ("aether-lore-loaded", "aether-lore-next", "aether-lore-back")
FABRIC = {
    "1.20.1": (6800393, "aether-1.20.1-1.5.2-beta.9-fabric.jar", 51365899,
               "d2093416bca0680446dd15abbc923976e8636006bbca5685307baf70ae89aec2"
               "129d34d96fce1c5f6b4d838724fdb7f0e15cf50d1a8f3348e3dc6435293e8bee"),
    "1.21.1": (7062820, "aether-1.21.1-1.5.4-fabric.jar", 40512547,
               "13058bed503e8ce20f9858a90c70893431a6b8a811c228b9280c0c222e79a679"
               "689cc82a2926c7782fea7e42216651b093d1b4fdb847445636615471c5f8f255"),
}
ACCESSORIES = {"project_id": "jtmvUHXj", "version_id": "mee7rWXz",
               "filename": "accessories-fabric-1.0.0-beta.49+1.20.1.jar",
               "sha512": "0192a74390679bc294922281dd021fa0686303dbfda25c86b0d5f5771b392221"
                         "854816927b8865fe7c29100110a16b460dba2d6218c3202b150ff75515425ce6"}


def stage_forge(directory):
    # This release's name says NeoForge, but its manifest uses Forge 47 and bundles Curios.
    pin = {"project": 255308, "file": 6134920, "path": "mods/aether-1.20.1-1.5.2-neoforge.jar",
           "size": 39746073, "sha512": "60b23e439b244645eafda5f3ddd620ac37e94bd75441d2deea9c328e1e154362"
                                       "f48b08aff1959849a7428ae7664422723fdbdb12aaeddfd56409ba4b54a7eaaf"}
    pack.download(pin, directory)
    return "47.4.0", {"aether": "1.20.1-1.5.2-neoforge"}, forge.artifacts(directory, [pin])


def stage(game):
    lock = pack.read_lock("atm10")
    files = [f for f in lock["files"] if f["project"] in (255308, 532610)]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], {"aether": "1.5.10", "accessories": "1.1.0-beta.48+1.21.1",
                              "cumulus_menus": "2.0.7", "nitrogen_internals": "1.1.25"}, {
        "source": "atm10", "files": files}
