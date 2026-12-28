"""Power the shell machines and operate the forge through its crouch-use menu."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
MOD = "playershells"
PACKAGE = "com.ultramega.playershells.gui."
BLOCKS = {"shell-centrifuge": "playershells:centrifuge", "shell-forge": "playershells:shell_forge"}
SCREENS = {"shell-centrifuge": "CentrifugeScreen", "shell-forge": "ShellForgeScreen"}
SLOTS = {"shell-centrifuge": 38, "shell-forge": 37}
STATES = {name + suffix: name for name in BLOCKS for suffix in ("-loaded", "-result")}
STATES.update({"shell-" + state: "shell-forge" for state in ("ready", "retiring", "empty")})
MODERN = {"shell-" + state: "shell-forge" for state in ("edit", "named", "confirm")}
WORLD = {"shell-cancel-wheel", "shell-depart-wheel", "shell-return-wheel",
         "shell-depart-arrived", "shell-return-arrived"}
FRAMES = set(BLOCKS) | set(STATES) | WORLD
CHECKS = {label + "-" + suffix for label in BLOCKS
          for suffix in ("menu-type", "slot-count", "api-definition", "captured-session", "session-closed", "inventory", "conserved")}
CHECKS.update(("shell-power", "shell-ready", "shell-retiring", "shell-empty", "shell-cleared"))

CHECKS.update(WORLD)
CHECKS.update({"shell-cancel", "shell-reopen", "shell-cancel-authority",
               "shell-depart-authority", "shell-return-authority", "shell-depart-select", "shell-return-select"})

OLDER = {"project": 1367394, "file": 8214750, "path": "mods/playershells-1.21.1-0.0.11.jar",
         "size": 249761, "sha512": "2fc438f4a630fa8d29bd435251ba515130726b6890b1ff70ebe11b38278608cd"
                                    "5df95342f4af16d7e627b4c8eba47bdd64b696342b843d745a75f5f4b86cc88e"}


def stage(version, game):
    older = version == "1.21.1"
    lock = pack.read_lock("atm10" if older else "atm11")
    pin = OLDER if older else next(f for f in lock["files"] if f["project"] == OLDER["project"])
    pack.download(pin, game)
    # One tick per percent, plus the older port's two additional ticks.
    # Creation consumes the full default buffer and still costs 64 DNA.
    path = game / "config/playershells-common.toml"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text("shellForgeCreationCooldown = 1\n", encoding="utf-8")
    return lock["neoforge"], {MOD: "1.21.1-0.0.11" if older else "26.1.2-1.0.2"}, {"files": [pin]}
