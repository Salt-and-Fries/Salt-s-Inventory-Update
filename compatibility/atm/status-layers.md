# Webbed overlay and colored health

## Unavailable Spider Overhaul target

The [publisher release list](https://api.modrinth.com/v2/project/jEnrr5I7/version) includes exactly one Fabric release tagged 1.21.11 in this audit. [1Utnq2NN](https://modrinth.com/mod/jEnrr5I7/version/1Utnq2NN) has a broad 1.21 range. [Its successor](https://modrinth.com/mod/jEnrr5I7/version/npdXGFbj) lists 1.21 and 1.21.1. The [CurseForge files](https://www.curseforge.com/minecraft/mc-mods/spider-overhaul/files/all) yielded no replacement for 1.21.11 in the inventory.

At `fb68f7295`, both [52230405399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52230405399) without SIU and [52230401405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52230401405) with SIU stop at the same CactusSpineDamageTypeMixin injection into LivingEntity. The method `hurtClient` cannot be found. The original client never opens a world or a config screen. No SIU window can repair that upstream combat mixin. The exact hash remains in [route-files.csv](route-files.csv). Preserve these two failures as the original comparison. An updated publisher pin must be reviewed before this hold can be removed. The separate 1.21.11 health checks are for Colorful Hearts alone and cannot be counted as a passing Spider Overhaul run.
