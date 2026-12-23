package com.salts_inventory_update.compat.neural.mixin;

import dev.shadowsoffire.hostilenetworks.gui.DeepLearnerMenu.DeepLearnerSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The publisher records the opening hand or Curios source on both ends. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.DeepLearnerMenu", remap = false)
public interface DeepLearnerSourceAccessor {
    @Accessor("source") DeepLearnerSource siu$source();
    @Accessor("deepLearner") ItemStack siu$deepLearner();
}
