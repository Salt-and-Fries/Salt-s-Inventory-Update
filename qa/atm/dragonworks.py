"""The original Create line uses Dragons Plus and two unrelated generations of Enchantment Industry."""
from . import catalogfiles, create, fabric, pack

PROFILES = create.PROFILES
CHECKS = {"tabs-close"}
FRAMES = set()


def views(loader):
    pages = ["ending", "freezing", "sanding", "dyefan", "autodye"]
    pages.extend(("disenchanting",) if loader == "forge" else ("grinding", "printing"))
    return {"tabs-" + name + suffix for name in pages for suffix in ("", "-tip")}


def addons(mc, loader, pack_release=False):
    projects = {"create-dragons-plus": "create_dragons_plus"}
    if not pack_release:
        projects["create-enchantment-industry"] = "create_enchantment_industry"
    return catalogfiles.inputs(mc, loader, projects, {})


def stage(mc, game, pack_release=False):
    # The NeoForge release hides all fan sanding without a quicksand provider.
    # Both observers supply the same test-only c:quicksands tag for vanilla sand.
    runtime, expected, receipt = create.with_browser(mc, game)
    loader = "forge" if mc == "1.20.1" else "neoforge"
    expected["create_dragons_plus"] = "1.11.9"
    expected["create_enchantment_industry"] = "1.4.1-for-create-6.0.8" if loader == "forge" else "2.4.2"
    if pack_release:
        release, = [p for p in pack.read_lock("atm10")["files"] if p["file"] == 9104664]
        pack.download(release, game)
        receipt["files"].append(release)
        expected["create_enchantment_industry"] = "2.5.4b"
    receipt["artifacts"].extend(fabric.artifact(p, game) for p in addons(mc, loader, pack_release))
    return runtime, expected, receipt


class Pack:
    PROFILES = ("1.21.1",)
    CHECKS = CHECKS
    FRAMES = FRAMES

    @staticmethod
    def stage(mc, game):
        return stage(mc, game, pack_release=True)
