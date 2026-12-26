"""Exercise the two provider panels, including the two shared Forge-family targets."""
import json
from pathlib import Path

from . import aether, curios, fabric, forge, pack


PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = tuple(curios.TARGETS)
FRAMES = set()
CHECKS = set()
TOGGLES = ("curios-rightmost-toggle", "curios-scrolling-rightmost-toggle")
CURIO_FRAMES = {"curios-" + suffix for suffix in (
    "equipment-all-types", "equipment-item", "cosmetics", "cosmetic-item", "overflow",
    "overflow-small-viewport", "overflow-scrolled", "joined-bottom-right", "shrunk")}
CURIO_FRAMES.update(label + suffix for label in TOGGLES for suffix in ("-before", "-off"))
CURIO_CHECKS = {"curios-" + suffix for suffix in (
    "native-types", "shortcut-repeat-does-not-close", "equal-width", "four-pixel-gap",
    "server-ring-100", "server-ring-8", "stale-click-fixture-index", "stale-click-fixture-stack",
    "cosmetics-present", "all-native-types-displayed", "native-slot-received",
    "scroll-offset-positive", "top-tab-on-screen", "reaches-right-wall", "reaches-bottom-wall",
    "late-click-rejected-safely", "late-click-cursor-preserved", "owner-closes-panel",
    "diamond-conservation", "other-stack-preserved", "cursor-empty")}
CURIO_CHECKS.update(label + "-" + check for label in TOGGLES for check in (
    "native-toggle-present", "rightmost-column", "all-eight-pixels-inside-clip", "no-item-pickup"))
ACCESSORY_FRAMES = {"wearables-open", "wearables-equipped", "wearables-hidden", "wearables-moved"}
ACCESSORY_CHECKS = {"wearables-pairs", "wearables-owner", "wearables-equipped-server", "wearables-hidden-server",
                    "wearables-move", "wearables-return", "wearables-owner-close", "wearables-recovered"}
PAIRED = {"wearables-curios", "wearables-accessories"}


class Embedded:
    """Aether's nested 5.6.1 with the shared general slot pack in addition to its private slots."""
    PROFILES = ("1.20.1",)
    FRAMES = CURIO_FRAMES | {"cloud-inventory", "cloud-open", "cloud-ring", "cloud-provider"}
    CHECKS = CURIO_CHECKS | {"cloud-embedded", "cloud-owned", "cloud-isolated", "cloud-return", "cloud-conserved"}
    stage = staticmethod(aether.stage)


def native(mc, expected):
    result = {}
    if "curios" in expected:
        package = "gui" if mc in PINS else "screen"
        screen = "CuriosScreenV2" if expected["curios"] == "5.14.1+1.20.1" else "CuriosScreen"
        result["wearables-curios"] = f"top.theillusivec4.curios.client.{package}.{screen}"
    if "accessories" in expected:
        root = "io.wispforest.accessories.client.gui."
        result["wearables-open"] = root + "AccessoriesScreen"
        if mc == "1.21.1":
            result["wearables-style"] = root + "ScreenVariantSelectionScreen"
            result["wearables-experimental"] = root + "AccessoriesExperimentalScreen"
    return result


def fabric_inputs(mc):
    if mc == "1.20.1":
        project, version, name, digest = fabric.CLOTH_CONFIG
        return [aether.ACCESSORIES, dict(project_id=project, version_id=version, filename=name, sha512=digest)]
    return [*PINS[mc]["fabric"], fabric.OWO]


def stage(version, game):
    runtime, release, receipt = curios.resolve(version)
    expected = {"curios": release}
    for pin in receipt["files"]:
        pack.download(pin, game)
    if version in PINS:
        legacy = version == "1.20.1"
        loader = "forge" if legacy else "neoforge"
        expected.update({"accessories": "1.0.0-beta49+1.20.1", "cloth_config": "11.1.136"} if legacy else
                        {"accessories": "1.1.0-beta.54+1.21.1", "owo": "0.12.15.6-beta.1+1.21"})
        receipt["artifacts"] = forge.artifacts(game, receipt["files"]) if legacy else []
        receipt["artifacts"].extend(fabric.artifact(pin, game) for pin in PINS[version][loader])
    return runtime, expected, receipt
