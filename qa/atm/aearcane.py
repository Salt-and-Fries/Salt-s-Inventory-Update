"""Applied Thaumaturge with both terminal hosts, real parts and the Thaumometer dependencies."""

from . import ae2, aekeys, pack, scans


PORT = {"project": 1718689, "file": 9979840, "path": "mods/appliedthaumaturge-1.21.1-1.1.1-BETA.jar",
        "size": 1476301, "sha512": "4a393e9b93273f2de17804dc396300bf2e5c1461e685c5df05235b45afcc0f0b"
                                 "55dae5d50d558075a7349883a4695db418bde3b03cb321c520da00ed1c00c94e"}
# The audit selected the stable 26.1.2 release. ATM11 separately pins a newer beta.
AUDIT_PROFILE = "aearcanestable-26.1.2"
STABLE = {"project": 1718689, "file": 9090736, "path": "mods/appliedthaumaturge-1.0.0.jar",
          "size": 1469452, "sha512": "2132a9581e887de2825d32896be2fac07b580331bdc8119d38934499b1ad8a42"
                                    "95d5ce259e0e61363cac1ae2c3bf81a58d14e854c709bb49dd324eef478d052a"}
NS = "appliedthaumaturge:"
CLIENT = "com.traverse.appliedthaumaturge.client."
WIRELESS = "com.traverse.appliedthaumaturge.integration.wtlib.client."
STANDARD = "appeng.client.gui.implementations."
BLOCKS = {"ae2-arcane_assembler": NS + "arcane_assembler"}
PARTS = ("arcane_terminal", "arcane_inscriber", "essentia_import_bus", "essentia_export_bus",
         "essentia_storage_bus", "essentia_level_emitter", "essentia_terminal")
CELL = NS + "portable_essentia_cell_1k"
ITEMS = {"ae2-wireless_arcane_terminal": NS + "wireless_arcane_terminal",
         "ae2-wireless_essentia_terminal": NS + "wireless_essentia_terminal", "ae2-essentia": CELL,
         **{"ae2-part-" + part: NS + part for part in PARTS}}
MENUS = {CELL: NS + "portable_essentia_cell", NS + "essentia_storage_bus": "ae2:storagebus",
         NS + "essentia_terminal": "ae2:item_terminal"}
SCREENS = {CELL: aekeys.TERMINAL, NS + "arcane_terminal": CLIENT + "ArcaneTermScreen",
           NS + "arcane_inscriber": CLIENT + "ArcaneInscriberScreen",
           NS + "wireless_arcane_terminal": WIRELESS + "ArcaneWTScreen",
           NS + "wireless_essentia_terminal": WIRELESS + "EssentiaWTScreen",
           NS + "essentia_storage_bus": STANDARD + "StorageBusScreen",
           NS + "essentia_import_bus": STANDARD + "IOBusScreen",
           NS + "essentia_export_bus": STANDARD + "IOBusScreen",
           NS + "essentia_level_emitter": STANDARD + "StorageLevelEmitterScreen",
           NS + "essentia_terminal": aekeys.TERMINAL}
CHECKS = {key + "-item-menu" for key in ITEMS} | {"ae2-essentia-key", "ae2-essentia-authority"}
CHECKS.update({"ae2-arcane-interrupted", "ae2-arcane-virtual", "ae2-arcane-scan-authority"})
CHECKS.update({"ae2-arcane-craft-authority", "ae2-arcane-substitutions-authority", "ae2-essentia-threshold-authority"})
CHECKS.update(f"{label}-{probe}" for label in {*ITEMS, *BLOCKS} for probe in ("full-title", "title-clearance"))
CHECKS.update(f"ae2-part-essentia_{name}-essentia-name" for name in ("import_bus", "export_bus", "storage_bus", "terminal"))
SCANS = {"ae2-arcane-scan", "ae2-arcane-learned"}
ACTIONS = {"ae2-arcane-recipe": ITEMS["ae2-part-arcane_terminal"], "ae2-arcane-result": ITEMS["ae2-part-arcane_terminal"],
           "ae2-arcane-substitutions": ITEMS["ae2-part-arcane_inscriber"],
           "ae2-essentia-threshold": ITEMS["ae2-part-essentia_level_emitter"]}
for label, terminal in (("ae2-arcane-vis", "ae2-part-arcane_terminal"), ("ae2-wireless-vis", "ae2-wireless_arcane_terminal")):
    ACTIONS.update(dict.fromkeys((label, label + "-low", label + "-craft"), ITEMS[terminal]))
    CHECKS.update(label + "-" + stage for stage in ("attempt", "refused", "price", "debit", "authority"))
for bus in ("import", "export", "storage"):
    label = f"ae2-essentia-{bus}"
    ACTIONS.update(dict.fromkeys((label + "-bound", label + "-clear"), ITEMS[f"ae2-part-essentia_{bus}_bus"]))
    CHECKS.update((label + "-filtered", label + "-authority"))


def stage(version, game, *, stable=False):
    if stable and version != "26.1.2":
        raise ValueError("The stable audit release is for NeoForge 26.1.2")
    source, pins = ae2.PINS[version]
    runtime, expected, receipt = scans.stage(version, game)
    expected.update({key: pins[key] for key in ("ae2", "guideme", "ae2wtlib", "ae2wtlib_api")})
    expected["appliedthaumaturge"] = "1.21.1-1.1.1-BETA" if version == "1.21.1" else "1.2.1-BETA"
    files = {entry["project"]: entry for entry in pack.read_lock(source)["files"]}
    target = PORT if version == "1.21.1" else files[1718689]
    if stable:
        target = STABLE
        expected["appliedthaumaturge"] = "1.0.0"
    additions = [files[223794], files[1173950], files[459929], target]
    for pin in additions:
        pack.download(pin, game)
    receipt["files"].extend(additions)
    return runtime, expected, receipt
