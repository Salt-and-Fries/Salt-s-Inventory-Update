"""The original Aether menus and bundled equipment providers, distinct from Aether II."""
from . import pack

PROFILES = ("1.20.1", "1.21.1")
BLOCKS = {"aether-" + key: "aether:" + key for key in ("altar", "freezer", "incubator")}
CYCLES = {label + "-" + state: block for label, block in BLOCKS.items()
          for state in ("recipes", "placed", "burning", "advanced", "finished")}
TITLE = ("net.minecraft.client.gui.screens.TitleScreen", "com.aetherteam.aether.client.gui.screen.menu.",
         "com.aetherteam.aetherii.client.gui.screen.menu.")
CHOOSER = "com.aetherteam.cumulus.client.gui.screen.MenuSelectionScreen"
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


def stage_forge(directory):
    # This release's name says NeoForge, but its manifest uses Forge 47 and bundles Curios.
    pin = {"project": 255308, "file": 6134920, "path": "mods/aether-1.20.1-1.5.2-neoforge.jar",
           "size": 39746319, "sha512": "e45d040345b86b7bb9f4548477937932c3fc2bcb72bad0f0246b50282eaf445f"
                                       "70c8af8264ee6290bc24ef9981802f791c0ee0cb9b710b07d1d99bf360f48131"}
    pack.download(pin, directory)
    return "47.4.0", {"aether": "1.20.1-1.5.2-neoforge", "curios": "5.6.1+1.20.1"}, {"source": "forge", "files": [pin]}


def libraries(mc):
    frames = {"cumulus-title": TITLE, "cumulus-return": TITLE,
              "nitrogen-ability": "net.minecraft.client.gui.screens.inventory.InventoryScreen"}
    if mc == "1.20.1":
        frames["cumulus-theme"] = "com.aetherteam.aether.client.gui.screen.menu.AetherTitleScreen"
    else:
        frames.update({"cumulus-list": CHOOSER, "cumulus-select": CHOOSER})
    return frames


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
