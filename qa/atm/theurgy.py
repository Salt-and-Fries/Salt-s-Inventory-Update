"""Theurgy item filters before and after the move into CodeDefinedGUI."""
from . import catalogfiles, pack
from .vitae import LIBRARIES_263

PROFILES = ("1.21.1", "26.1.2", "26.2", "26.3")
# These are the CodeDefinedGUI builds with both the JEI handler and the server message.
CATALOG = ("26.1.2", "26.3")
ROOT = "com.klikli_dev.theurgy.content.item.filter."
MODERN = "com.klikli_dev.codedefinedgui.premade.filter."
ITEMS = {"theurgy-list_filter": "theurgy:list_filter", "theurgy-attribute_filter": "theurgy:attribute_filter"}
OTHER_RELEASES = {
    "26.2": ("26.2.0.93", "1.118.1", "5.5.8", "2.5.0",
             {"project": 430636, "file": 8871342, "path": "mods/theurgy-26.2-neoforge-1.118.1.jar",
              "size": 7879304, "sha512": "6f3f390c475b2674a68baa92bc47f2db4e7b83bb56248fe1511614f71b5de249"
                                        "8d5f2ba747214c9bf91661bdb39de2dd870c053fa62d42eeb2430df001b7ce01"},
             {"project": 388172, "file": 9772352, "path": "mods/geckolib-neoforge-26.2-5.5.8.jar",
              "size": 1152910, "sha512": "36d2f90a74f68ace6f31a289fcdb6f07bcf70c890e9dc20c293c1f2dce59c597"
                                        "c00b5c2b75f0807d9bb66b9809248ea4c71724cf051898a880424fc7b02a5bca"},
             {"project": 538392, "file": 8806201, "path": "mods/modonomicon-26.2-neoforge-2.5.0.jar",
              "size": 2966788, "sha512": "07eac25a0fdc22187bb7108572ab9af094659cf3bd051d7855f4c351a25f3866"
                                        "7331d582d4b66269d54da26bac2c234ca7702e5f5eb3d9b1409fca3c9ed7f56f"}),
    "26.3": ("26.3.0.119", "1.122.0", "5.5.7", "2.26.0",
             {"project": 430636, "file": 9648861, "path": "mods/theurgy-26.3-neoforge-1.122.0.jar",
              "size": 8677685, "sha512": "1f3eb2f25eee9d0b9202804434ec38ae4ee5ada39c928fda38b4baaf1fbf9d35"
                                        "33888cfcf6ac18cdf9532f04d5c8e127b6b2d8ed021cba68891816326db8a7f8"},
             *LIBRARIES_263),
}


def menu(item, version):
    return item if version == "1.21.1" else item.replace("theurgy:", "codedefinedgui:")


def screen(item, version):
    prefix = ROOT if version == "1.21.1" else MODERN
    return prefix + ("ListFilterScreen" if item == "theurgy:list_filter" else "AttributeFilterScreen")


STANDALONE = {"26.1.2": "1.15.0", "26.3": "1.17.0"}


def stage(version, game, *, audited=False):
    if version in OTHER_RELEASES:
        # Theurgy lists Modonomicon as optional but its item registry extends ModonomiconCustomItemBase.
        runtime, mod, gecko, book, *files = OTHER_RELEASES[version]
        expected = {"theurgy": mod, "geckolib": gecko, "modonomicon": book}
        source = "neoforge"
    else:
        legacy = version == "1.21.1"
        source = "atm10" if legacy else "atm11"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        index = {pin["project"]: pin for pin in lock["files"]}
        files = [index[p] for p in (430636, 538392, 388172)]
        expected = {"theurgy": "1.80.1" if legacy else "1.119.0",
                    "modonomicon": "1.123.4" if legacy else "2.26.0", "geckolib": "4.9.6" if legacy else "5.5.3"}
    if version.startswith("26."):
        expected["codedefinedgui"] = "1.15.0" if version == "26.3" else "1.13.0"
    if audited:
        # JarJar must select the published copy over the older nested library.
        # On 26.2 the nested JAR already matches the audited file byte for byte.
        files.append(catalogfiles.shared_files(version, {"code-defined-gui": "codedefinedgui"})["codedefinedgui"])
        expected["codedefinedgui"] = STANDALONE[version]
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": files}
