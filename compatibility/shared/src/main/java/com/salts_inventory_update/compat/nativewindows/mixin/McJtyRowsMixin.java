package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The menu parks hundreds of slots offscreen. The scrolled widget tree alone
 * knows the matching slot after sorting, grouping and filtering. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsstorage.modules.modularstorage.client.GuiModularStorage", remap = false)
abstract class McJtyRowsMixin extends AbstractContainerScreen<AbstractContainerMenu> implements McJtyWindows.Rows {
    protected McJtyRowsMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow(aliases = {"m_97744_", "getHoveredSlot"})
    public abstract @Nullable Slot findSlot(double x, double y);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$bindRows(CallbackInfo ci) {
        if (menu instanceof McJtyWindows.StorageList owner) owner.siu$rows(this);
    }

    @Override public @Nullable Slot siu$resolve(double x, double y) {
        return findSlot(leftPos + x, topPos + y);
    }
}
