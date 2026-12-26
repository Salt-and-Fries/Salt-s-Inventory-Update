"""Refurbished Furniture workstation and mail interactions, including non-inventory tools."""

from . import categories

PROFILES = categories.PROFILES
BLOCKS = {"workshop-workbench": "refurbished_furniture:workbench",
          "workshop-post_box": "refurbished_furniture:post_box"}
SCREENS = {"workshop-mat": "DoorMatScreen", "workshop-mat-painted": "DoorMatScreen",
           "workshop-computer": "ComputerScreen", "workshop-computer-ready": "ComputerScreen",
           "workshop-computer-program": "ComputerScreen",
           "workshop-name": "TextInputScreen", "workshop-workbench": "WorkbenchScreen",
           "workshop-search": "WorkbenchScreen", "workshop-crafted": "WorkbenchScreen",
           "workshop-post_box": "PostBoxScreen", "workshop-letter": "PostBoxScreen",
           "workshop-sent": "PostBoxScreen"}
FRAMES = set(SCREENS)
CHECKS = {name + "-" + action for name in BLOCKS for action in ("captured-session", "route", "session-closed")}
CHECKS.update(("workshop-mat-owner", "workshop-mat-saved", "workshop-computer-owner",
               "workshop-computer-launch-server", "workshop-computer-exit-server", "workshop-naming",
               "workshop-neighbors", "workshop-recipe", "workshop-take", "workshop-mailbox",
               "workshop-selected", "workshop-package", "workshop-reply"))


def stage(version, game):
    return categories.furniture(version, game)
