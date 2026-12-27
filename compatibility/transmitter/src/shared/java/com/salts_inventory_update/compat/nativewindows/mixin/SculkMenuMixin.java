package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.SculkAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Exactly the vanilla menus targeted by the publisher's ContainerMenuMixin. */
@Mixin({AbstractFurnaceMenu.class, BeaconMenu.class, BrewingStandMenu.class, CartographyTableMenu.class,
        ChestMenu.class, CraftingMenu.class, DispenserMenu.class, EnchantmentMenu.class, GrindstoneMenu.class,
        HopperMenu.class, ItemCombinerMenu.class, LoomMenu.class, ShulkerBoxMenu.class, StonecutterMenu.class})
abstract class SculkMenuMixin implements SculkAccess.Target {
    @Unique private ItemStack siu$transmitter;

    @Override public void siu$bindTransmitter(ItemStack stack) {
        siu$transmitter = stack;
    }

    @WrapMethod(method = {"stillValid", "method_7597", "m_6875_"}, remap = false, require = 1)
    private boolean siu$validateLink(Player player, Operation<Boolean> valid) {
        if (!(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server))
            return valid.call(player);
        var menu = (AbstractContainerMenu) (Object) this;
        if (siu$transmitter == null) {
            if (!DesktopSessions.hasOpenSessionMatching(server, candidate -> candidate == menu))
                return valid.call(player);
            siu$transmitter = ItemStack.EMPTY;
        }
        // A matching block at the same coordinates cannot grant access to the old inventory.
        if (!siu$transmitter.isEmpty() && !menu.slots.isEmpty() && menu.getSlot(0).container instanceof BlockEntity owner) {
            var level = owner.getLevel();
            if (level == null || owner.isRemoved() || !level.hasChunkAt(owner.getBlockPos())
                    || level.getBlockEntity(owner.getBlockPos()) != owner) return false;
        }
        var previous = SculkAccess.CHECKING.get();
        SculkAccess.CHECKING.set(siu$transmitter);
        try {
            return valid.call(player);
        } finally {
            SculkAccess.CHECKING.set(previous);
        }
    }
}
