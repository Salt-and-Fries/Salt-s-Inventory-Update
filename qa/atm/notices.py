"""Native Toast Control blocking, inventory overlay and clearing on all three runtimes."""
from . import attributes, catalogfiles, fabric, forge, pack

PROFILES = tuple(attributes.PROFILES)
FRAMES = {"notice-blocked", "notice-world", "notice-inventory", "notice-cleared"}
CHECKS = FRAMES | {"notice-open", "notice-return"}


def stage(mc, game):
    source, _, placebo = attributes.PROFILES[mc]
    expected = {"placebo": placebo, "toastcontrol": {"1.20.1": "8.0.3", "1.21.1": "9.0.1", "26.1.2": "10.0.0"}[mc]}
    if mc != "1.20.1":
        lock = pack.read_lock(source)
        files = [entry for entry in lock["files"] if entry["project"] in (271740, 283644)]
        if len(files) != 2:
            raise ValueError("Missing Toast Control or Placebo")
        for entry in files:
            pack.download(entry, game)
        return lock["neoforge"], expected, {"source": source, "files": files}
    pack.download(forge.PLACEBO, game)
    pin, = catalogfiles.inputs(mc, "forge", {"toast-control": "toastcontrol"},
                               {"q8jNIVj8": "ToastControl-1.20.1-8.0.3.jar"}, ("Native",))
    return source, expected, {"artifacts": forge.artifacts(game, [forge.PLACEBO]) + [fabric.artifact(pin, game)]}


class Catalog:
    PROFILES = ("1.21.1",)
    FRAMES = FRAMES
    CHECKS = CHECKS

    @staticmethod
    def stage(mc, game):
        lock = pack.read_lock("atm10")
        placebo, = [entry for entry in lock["files"] if entry["project"] == 283644]
        pack.download(placebo, game)
        pin, = catalogfiles.inputs(mc, "neoforge", {"toast-control": "toastcontrol"},
                                   {"jXHDAUrd": "ToastControl-1.21.1-9.0.1.jar"}, ("Native",))
        return lock["neoforge"], {"toastcontrol": "9.0.1", "placebo": "9.9.4"}, {
            "artifacts": forge.artifacts(game, [placebo]) + [fabric.artifact(pin, game)]}
