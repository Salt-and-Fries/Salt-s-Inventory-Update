"""The four altar tiers, a learned paper and the native tome reader in ATM10."""
from . import pack

MOD = "astralsorcery"
ROOT = "hellfirepvp.astralsorcery.client.screen."
PROFILES = {"1.21.1": "atm10"}
SLOTS = {"illumination": 45, "resonance": 53, "luminance": 70, "radiance": 70}
BLOCKS = {"astral-" + name: MOD + ":altar_" + name for name in SLOTS}
TOME = MOD + ":tome"
PAPER = MOD + ":constellation_paper"
PAPERS = MOD + ":tome_papers"
FRAMES = set(BLOCKS) | {name + "-grid" for name in BLOCKS} | {"astral-tome", "astral-pages", "astral-paper"}
FRAMES.update({"astral-luminance-focused", "astral-radiance-focused", "astral-expanded"})
WORLD = {"astral-preview", "astral-return-preview", "astral-clear-preview"}
FRAMES.update(WORLD | {"astral-inventory"})
CHECKS = {name + "-" + step for name in BLOCKS for step in
          ("captured-session", "menu-type", "window-size-positive", "api-definition", "inserted", "restored", "session-closed")}
CHECKS.update({"astral-tome-native", "astral-pages-source", "astral-paper-server", "astral-paper-native", "astral-return"})
CHECKS.update(f"astral-{tier}-{phase}" for tier in ("luminance", "radiance")
              for phase in ("reject", "focused-server", "unfocused-server"))
CHECKS.update({"astral-preview-visible", "astral-preview-removed", "astral-return-preview", "astral-inventory"})
CHECKS.update({"astral-relay-45", "astral-relay-68", "astral-relays-server"})


def stage(version, game):
    lock = pack.read_lock(PROFILES[version])
    files = [pin for pin in lock["files"] if pin["project"] in (241721, 316833, 309927)]
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], {MOD: "2.0.3", "observerlib": "1.10.3", "curios": "9.6.1+1.21.1"}, {
        "source": "atm10", "files": files
    }
