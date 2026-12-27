"""Modern Dynamics item and fluid IO on the same pipe face as the original client."""
from . import pack

IN_PACK = {"1.21.1": ("atm10", "0.9.6"), "26.1.2": ("atm11", "26.1.2.1")}
PINS = {
    "26.2": ("26.2.0.93", "26.2.0", 9565960, 701931,
             "00167fe09c7097b38c3df9fe7c8c098e7abcaa3d2502aacb0ea5c534dc364257"
             "383fbd358b4a1119619957f11067a948e45102fa8ba012bafa3d18ac7e73a48c"),
    "26.3": ("26.3.0.102", "26.3.1", 9567172, 702192,
             "61c478411a3bb07371ae2b0bdbd3784415f75c6baae1710dd2ba999f61304f45"
             "772860cdee5bb676396f53ea29ed8c2a5426df9c38766d0ec664ff4757d92393"),
}
PROFILES = (*IN_PACK, *PINS)
BLOCKS = {f"pipe-md-{kind}-{part}": f"moderndynamics:{kind}_pipe"
          for kind in ("item", "fluid") for part in ("extractor", "attractor", "filter")}
EXTRACTOR = "pipe-md-item-extractor"
EXTRACTORS = {"pipe-md": EXTRACTOR, "pipe-md-fluid": "pipe-md-fluid-extractor"}
STATES = {f"{name}-{state}": owner for name, owner in EXTRACTORS.items()
          for state in ("sample", "signal", "folded")}
STATES.update({name + "-reopen": name for name in EXTRACTORS.values()})
STATES["pipe-md-fluid-refilled"] = EXTRACTORS["pipe-md-fluid"]
FRAMES = set(BLOCKS) | set(STATES)
CHECKS = {label + "-" + check for label in BLOCKS
          for check in ("menu-type", "api-definition", "captured-session", "session-closed", "inventory")}
CHECKS.update(f"{name}-{check}" for name in EXTRACTORS for check in ("upgrade", "authority", "cleared"))
CHECKS.update(name + "-restored" for name in EXTRACTORS.values())
CHECKS.update(name + "-signal-content" for name in EXTRACTORS)
CHECKS.update({"pipe-md-basic", "pipe-md-gated", "pipe-md-fluid-water"})
CHECKS.update(f"pipe-md-button-{button}-server"
              for button in ("less", "more", "limit", "match", "nbt", "route", "fluid_match"))


def stage(version, game):
    if version in IN_PACK:
        source, release = IN_PACK[version]
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin, = (entry for entry in lock["files"] if entry["project"] == 552758)
    else:
        runtime, release, file, size, digest = PINS[version]
        pin = {"project": 552758, "file": file, "path": f"mods/Modern-Dynamics-{release}.jar",
               "size": size, "sha512": digest}
    pack.download(pin, game)
    return runtime, {"moderndynamics": release}, {"files": [pin]}
