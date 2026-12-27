package com.salts_inventory_update.compat.xycraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** In 0.6.22 a negative (position hash + game time) can reach remainder
 * zero, but never five. Retain the ten-tick phase without changing the
 * original seed, fluid quantities or either inventory transaction. */
@Pseudo
@Mixin(targets = "tv.soaryn.xycraft.machines.content.multiblock.TankMultiBlock", remap = false)
abstract class TankPhaseMixin {
    @Unique private static final boolean siu$legacyPhase = ModList.get().getModContainerById("xycraft_machines")
            .map(mod -> mod.getModInfo().getVersion().toString().equals("0.6.22")).orElse(false);

    @ModifyExpressionValue(method = "tick", require = 0, allow = 1, at = @At(value = "FIELD",
            target = "Ltv/soaryn/xycraft/machines/content/multiblock/TankMultiBlock;seed:I"))
    private int siu$normalizePhase(int seed) {
        return siu$legacyPhase && seed < 0 ? Math.floorMod(seed, 10) : seed;
    }
}
