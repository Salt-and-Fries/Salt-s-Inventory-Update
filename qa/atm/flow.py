"""Modern Dynamics item and fluid IO on the same pipe face as the original client."""
from . import pack

PROFILES = ("1.21.1", "26.1.2")
BLOCKS = {f"pipe-md-{kind}-{part}": f"moderndynamics:{kind}_pipe"
          for kind in ("item", "fluid") for part in ("extractor", "attractor", "filter")}
FRAMES = set(BLOCKS)
CHECKS = {label + "-" + check for label in BLOCKS
          for check in ("menu-type", "api-definition", "captured-session", "session-closed", "inventory")}


def stage(version, game):
    ten = version == "1.21.1"
    lock = pack.read_lock("atm10" if ten else "atm11")
    pin, = (entry for entry in lock["files"] if entry["project"] == 552758)
    pack.download(pin, game)
    return lock["neoforge"], {"moderndynamics": "0.9.6" if ten else "26.1.2.1"}, {"files": [pin]}
