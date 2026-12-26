"""NeoForge Witchery's entity-owned trading and contract screens."""
from .witchery import PROFILES, SCREENS, stage

FRAMES = {"deal-hobgoblin"}
CHECKS = {"deal-hobgoblin-route", "deal-hobgoblin-server", "deal-hobgoblin-return"}


def routes(mc):
    menus = {"deal-hobgoblin": (SCREENS + "HobgoblinTradingScreen", "witchery:hobgoblin_menu", 39)}
    if mc == "26.1.2":
        menus.update({"deal-imp": (SCREENS + "ImpTradeScreen", "witchery:imp_trade", 38),
                      "deal-demon": (SCREENS + "DemonContractScreen", "witchery:demon_contract", 36)})
    return menus
