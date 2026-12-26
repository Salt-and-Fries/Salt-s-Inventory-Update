"""Optional AppliedE routes in MEGA Cells and ExtendedAE, outside the two normal packs."""
from . import ae2, pack


EXTRA = {
    "1.20.1": (
        (226410, 4901949, "ProjectE-1.20.1-PE1.0.1.jar", 2257347,
         "e9e1f01b227b0e001d8ed8cd6060e4bdda99ec7caa18f1e0f226dc79bf2c6ad5"
         "925a57d13d3459223a5ab717e2dbcbaa3d183fc79dfcce0c60bbc43e241ce084"),
        (1009940, 6092960, "appliede-0.14.3.jar", 227960,
         "540d52686b4ea40c6547c11014b86441e8b01690c269b5098254674d3a16e170"
         "4cac03098ec6180c6bf28592099011d27e52f8bbc4fe7f09d04e03649233b4ab"),
    ),
    "1.21.1": (
        (226410, 6611984, "ProjectE-1.21.1-PE1.1.0.jar", 2426228,
         "d8bd0e707c66df4e8dc40fbdd8454b41e78b6354302dcd52a277091e004ef843"
         "2fffa9a33f5da40c09ec80d8b4bb3f15ddc594cf891a026d6ba775677864fb58"),
        (1009940, 6500056, "appliede-1.0.8-beta.jar", 218117,
         "a80c6c3fbff9589d0f5e086b737f29ba9136ecf659c03457fe580d8e62803ee3"
         "e9dc6a7d6338570fb09c686e50205898eba8964ed7b0ebeaa9ebfecf3b2b7469"),
    ),
}
SCREENS = {
    "ae2-ex_emc_interface": "com.glodblock.github.extendedae.xmod.appliede.guis.GuiExEMCInterface",
    "ae2-mega_emc_interface": "gripe._90.appliede.client.screen.EMCInterfaceScreen",
}
BUS = "com.glodblock.github.extendedae.client.gui.GuiExIOBus"


def owner(version):
    return "expatternprovider" if version == "1.20.1" else "extendedae"


def blocks(version):
    return {"ae2-ex_emc_interface": owner(version) + ":ex_emc_interface",
            "ae2-mega_emc_interface": "megacells:mega_emc_interface"}


def items(version):
    return {"ae2-part-" + key: owner(version) + ":" + key
            for key in ("ex_emc_import_bus_part", "ex_emc_export_bus_part")}


def menu(version, source):
    prefix, key = source.split(":")
    return ("ae2" if version == "1.20.1" else prefix) + ":" + key.removesuffix("_part")


def stage(version, game):
    source, pins = ae2.PINS[version]
    expected = {k: pins[k] for k in ("ae2", "guideme", "glodium", "megacells", owner(version))}
    projects = (223794, 1173950, 957920, 622112, 892005)
    if version == "1.20.1":
        runtime = "47.4.0"
        expected.update(projecte="1.0.1", appliede="0.14.3", cloth_config=pins["cloth_config"])
        projects += (348521,)  # MEGA Cells 2.4.6 requires Cloth Config at load time.
        base = [entry for entry in ae2.FORGE_FILES if entry[0] in projects]
        selected = []
    else:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        expected.update(projecte="1.1.0", appliede="1.0.8-beta")
        base = []
        files = {item["project"]: item for item in lock["files"]}
        selected = [files[project] for project in projects]
    selected.extend(dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                    for project, file, name, size, digest in (*base, *EXTRA[version]))
    for item in selected:
        pack.download(item, game)
    return runtime, expected, {"source": source, "files": selected}
