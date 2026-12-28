"""Enchantment Industry 1.x ships an interactive guide specific to Forge 1.20.1."""
from . import catalogfiles, create, fabric, forge

PROFILES = ("1.20.1",)
ITEM = "create_enchantment_industry:enchanting_guide"
MENU = ITEM + "_for_blaze"
SCREEN = "plus.dragons.createenchantmentindustry.content.contraptions.enchanting.enchanter.EnchantingGuideScreen"
MACHINE = {"blaze-placed", "blaze-changed"}
FRAMES = {"blaze-guide", "blaze-filled", "blaze-selected"} | MACHINE
CHECKS = {"blaze-guide-" + k for k in ("captured-session", "client-lock", "server-lock",
                                     "session-closed", "released", "menu-type")}
CHECKS.update(("blaze-label-fits", "blaze-guide-layout", "blaze-guide-publisher", "blaze-guide-artwork",
               "blaze-shift", "blaze-shift-server", "blaze-clear", "blaze-copy", "blaze-filled", "blaze-selected", "blaze-saved", "blaze-install", "blaze-placed",
               "blaze-changed", "blaze-done", "blaze-machine"))


def stage(mc, game):
    runtime, expected, receipt = create.stage(mc, game)
    mod = "create_enchantment_industry"
    pin, = catalogfiles.inputs(mc, "forge", {"create-enchantment-industry": mod}, {})
    receipt["artifacts"] = [*forge.artifacts(game, receipt["files"]), fabric.artifact(pin, game)]
    expected[mod] = "1.4.1-for-create-6.0.8"
    return runtime, expected, receipt
