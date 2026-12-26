"""Twilight Forest's uncrafting table, Keepsake Casket and Skull Chest."""
from . import pack

PACKS = {"1.21.1": ("atm10", "4.8.3345"), "26.1.2": ("atm11", "4.9.4068")}
PINS = {
    "1.20.1": ("47.4.0", "4.3.2508", (5468648, "twilightforest-1.20.1-4.3.2508-universal.jar", 23332091,
            "340b42ca27cac8c011a97eff5999b675e5f7e13f9d5b035ca94767ce3868d216"
            "8dd3ad81448a2d5e7bdf06cf08ed6b4bcf90edf8df68e452d222448868aa6a7c")),
    "26.2": ("26.2.0.93", "4.10.4067", (10175100, "twilightforest-26.2.0-4.10.4067-universal.jar", 26369135,
            "cd4866e02b73eef750193797867bd9151dd355605f38d227de67e68f5cdbbd04"
            "b9aa27a7a90e375bd15d27f93022427972d6f28aaae2b89549eea38b14551cde")),
    "26.3": ("26.3.0.102", "4.11.4066", (10175198, "twilightforest-26.3.0-4.11.4066-universal.jar", 26389045,
            "8ecfe55ab3ef6380917566b9ea86da7b1a932c7321c16005670c9d350805b7d2"
            "0728577ee85e19d8e66536481d1c91877ec4126ace8267a6fbb77ade369be441")),
}
FABRIC = {
    "1.21.1": (9348759, "twilightforest-fabric-1.21.1-4.8.796.jar", 30864070,
            "87c5249e9c50ab36c0db8116a4555cf3ebe3dd1a1c4eb7cde9fef13f1a3040e6"
            "cd951d6cbc5f86ca0867e69283796a8bb90b2e471192f59732359a82c5fe3d89"),
    "26.1.2": (10175045, "twilightforest-fabric-26.1.2-4.9.855.jar", 27083005,
            "752a29658bd3d79ec35b0839c6c149e1faaff01234b1beea5dba7c4de2c27c17"
            "0b8531293d61fa5362fa516f41a9cb1a7e0abe75c01c88df2c49d8df79473726"),
    "26.2": (10175134, "twilightforest-fabric-26.2.0-4.10.854.jar", 26525532,
            "1540a7d42f1a74fd39113ebd5630b993887535aef61db2eafeac7323907eaffb"
            "07c579cf8a70969db97167f587a98922b91fd039c0a94f54d27b86b3e17e3729"),
}
PROFILES = (*PACKS, *PINS)
BLOCKS = {"tf-uncraft": "twilightforest:uncrafting_table"}
STATES = {"tf-preview", "tf-rebuilt", "tf-placed"}
BOOK = {"tf-book", "tf-search"}
FRAMES = set(BLOCKS) | STATES
CHECKS = {"tf-uncraft-" + suffix for suffix in
          ("menu-type", "api-definition", "captured-session", "session-closed", "slots")}
CHECKS.update(f"tf-{control}-{direction}-{action}" for control in ("disassemble", "part", "assemble")
              for direction in ("next", "prev") for action in ("authority", "wheel"))
CHECKS.update({"tf-unfunded", "tf-charge", "tf-pickaxe-server", "tf-table-server"})
BOOK_CHECKS = {"tf-book-open", "tf-book-focus", "tf-book-search", "tf-book-select", "tf-book-hide"}
GRID_CHECKS = {"tf-grid-compact", "tf-planks", "tf-plank-11", "tf-plank-12", "tf-plank-14", "tf-plank-15", "tf-grid-select"}


def storage(mc):
    cases = {"tf-casket": "twilightforest:keepsake_casket"}
    if mc != "1.20.1":
        cases["tf-skull"] = "twilightforest:skull_chest"
    return cases


def states(mc):
    return STATES if mc == "1.20.1" else STATES | BOOK


def stage(version, game):
    if version in PACKS:
        source, release = PACKS[version]
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin, = (entry for entry in lock["files"] if entry["project"] == 227639)
    else:
        runtime, release, (file, name, size, digest) = PINS[version]
        pin = {"project": 227639, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
    pack.download(pin, game)
    return runtime, {"twilightforest": release}, {"files": [pin]}
