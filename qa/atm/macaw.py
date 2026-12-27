"""Original Macaw creative tabs. Use the exact archives from the shared UI audit."""
from . import catalogfiles, fabric

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
PROJECTS = {
    "macaws-bridges": "mcwbridges",
    "macaws-doors": "mcwdoors",
    "macaws-fences-and-walls": "mcwfences",
    "macaws-holidays": "mcwholidays",
    "macaws-lights-and-lamps": "mcwlights",
    "macaws-paths-and-pavings": "mcwpaths",
    "macaws-roofs": "mcwroofs",
    "macaws-stairs": "mcwstairs",
    "macaws-trapdoors": "mcwtrpdoors",
    "macaws-windows": "mcwwindows",
}
FRAMES = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("category", "search")}
CHECKS = {mod + "-" + phase for mod in PROJECTS.values() for phase in ("contents", "item", "label")}
# Only CurseForge publishes filenames in the repository's routes.csv.
MODRINTH = {
    "Bq7EECbr": "mcw-stairs-1.0.2-mc1.21.11neoforge.jar",
    "DXV1gXS5": "mcw-lights-1.1.5-mc1.21.11fabric.jar",
    "HVgsN2Tm": "mcw-trapdoors-1.1.5-mc1.21.11neoforge.jar",
    "HePuVuYI": "mcw-stairs-1.0.2-mc1.21.11fabric.jar",
    "I7jfeegR": "mcw-holidays-1.1.2-mc1.21.11neoforge.jar",
    "KQqPCHJC": "mcw-roofs-2.3.2-mc1.21.11fabric.jar",
    "KvcFYpyP": "mcw-fences-1.2.1-mc1.21.11fabric.jar",
    "RgddKk8C": "mcw-paths-1.1.1-mc1.21.11fabric.jar",
    "XYmXzoYz": "mcw-bridges-3.1.2-mc26.3neoforge.jar",
    "ZUByzxVa": "mcw-fences-1.2.1-mc1.21.11neoforge.jar",
    "e12JheY6": "mcw-roofs-2.3.2-mc1.21.11neoforge.jar",
    "egpB0ex4": "mcw-windows-2.4.2-mc1.21.11neoforge.jar",
    "htICLqtu": "mcw-bridges-3.1.2-mc26.3fabric.jar",
    "kAEQwCkH": "mcw-holidays-1.1.2-mc1.21.11fabric.jar",
    "smpXiL59": "mcw-trapdoors-1.1.5-mc1.21.11fabric.jar",
    "u5EEK1or": "mcw-paths-1.1.1-mc1.21.11neoforge.jar",
    "uriWt4r9": "mcw-windows-2.4.2-mc1.21.11fabric.jar",
    "z0S8HCIF": "mcw-lights-1.1.5-mc1.21.11neoforge.jar",
}


def inputs(mc, loader):
    return catalogfiles.inputs(mc, loader, PROJECTS, MODRINTH)


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    runtime = catalogfiles.runtime(mc, loader)
    # These two 2.3.3 Roofs archives declare 2.3.2 to NeoForge. Keep the exact
    # release IDs and SHA-512 pins independent of the reported mod version.
    expected = {pin["mod"]: "2.3.2" if pin["version_id"] in {"8286564", "9007606"}
                else pin["filename"].split("-")[2] for pin in files}
    return runtime, expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
