package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ClassicQuarryMenus;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.yogpc.qp.machines.mover.ContainerMover", remap = false)
abstract class ClassicQuarryMoverMixin implements ClassicQuarryMenus.Mover {
    @Shadow(remap = false) private List<Enchantment> movable;
    @Shadow(remap = false) abstract void updateEnchantmentList();
    @Shadow(remap = false) public abstract void moveEnchant(Enchantment enchantment);

    @Override public void siu$transfer(Enchantment enchantment) {
        updateEnchantmentList();
        if (movable.contains(enchantment)) moveEnchant(enchantment);
    }
}
