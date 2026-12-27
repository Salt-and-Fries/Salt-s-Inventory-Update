"""Redstone Pen control boxes and the Little Big Redstone workbench and handhelds."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FABRIC = {
    "1.20.1": (5241814, "1.5.31", 487298,
               "0e1d73ac4fb8e5e9b165305a18d7b1c11a6f49b8fba591285715a1497163aba6"
               "26e55954dc8fc374d2f1dc38df8954fa3d0df1240f6592489dabedc4ace065b0"),
    "1.21.1": (6124552, "1.11.43", 511674,
               "306f28141871330802048b3c03b0e44a7f542e75ee7142fe05cbdcc955eeb28a"
               "c2d91abdbd7344359a7f412ca5d30ca0687952fa6ce0c97c36c6e58601eed529"),
}
PEN = "redstonepen:control_box"
PEN_FRAMES = ("pen-code", "pen-run", "pen-pause", "pen-copy", "pen-clear",
              "pen-paste", "pen-large", "pen-last", "pen-restore", "pen-reopen")
MOD = "little_big_redstone:"
TABLE = MOD + "white_microchip"
TOOLS = {MOD + "white_logic_array": MOD + "logic_array", MOD + "sequencer": MOD + "logic_config"}
LOGIC_FRAMES = {"logic-table-loaded": MOD + "microchip", "logic-array-loaded": MOD + "logic_array",
                "logic-mode": MOD + "logic_config", "logic-restored": MOD + "logic_config",
                "logic-notes": MOD + "note_board"}
NOTE_FRAMES = tuple(f"logic-note-{step}" for step in
                    ("grab", "place", "enlarge", "lift", "move", "reopen", "take", "return"))
LOGIC_FRAMES.update(dict.fromkeys(NOTE_FRAMES, MOD + "note_board"))
MENUS = {PEN: "redstonepen:ct_control_box", TABLE: MOD + "microchip", **TOOLS}


def blocks(mc, loader):
    result = {}
    if mc != "26.1.2":
        result["pen-box"] = PEN
    if loader == "neoforge":
        result["logic-table"] = TABLE
    return result


def items(loader):
    return {"logic-array": MOD + "white_logic_array", "logic-sequencer": MOD + "sequencer"} if loader == "neoforge" else {}


def menu(source):
    return MENUS[source]


def stage(mc, game):
    if mc == "1.20.1":
        files = [{"project": 461710, "file": 5242883, "path": "mods/redstonepen-1.20.1-neoforge-1.3.33.jar",
                  "size": 472125, "sha512": "822a425327f414f516558a041a752f05b16f278bf5e29d170dc5a11d5f17bea6"
                                            "5c9bb3ed294a15f5d6839d686098ac269ecd2242bd6228c0016e74226f8f9f3a"}]
        source, runtime = "forge", "47.4.0"
        expected = {"redstonepen": "1.3.33"}
    else:
        source = "atm10" if mc == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        files = [pin for pin in lock["files"] if pin["project"] in (461710, 1067672, 1173950, 1180560)]
        runtime = lock["neoforge"]
        expected = ({"redstonepen": "1.11.42", "little_big_redstone": "1.9.15-1.21.1",
                     "tesseract_api": "1.12.24-1.21.1", "guideme": "21.1.22"} if mc == "1.21.1" else
                    {"little_big_redstone": "1.9.13-26.1.2", "tesseract_api": "1.13.7-26.1.2",
                     "guideme": "26.1.17-beta"})
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": files}
