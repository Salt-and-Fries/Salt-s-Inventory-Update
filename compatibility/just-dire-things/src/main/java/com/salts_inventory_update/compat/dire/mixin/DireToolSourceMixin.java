package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.direwolf20.justdirethings.common.containers.ToolSettingContainer", remap = false)
abstract class DireToolSourceMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        // ToolSettingScreen picks this initial tool even on a hotkey open. No tool is required.
        ItemStack held = owner.getMainHandItem();
        if (held.getItem() instanceof ToggleableTool) return held;
        ItemStack offhand = owner.getOffhandItem();
        return offhand.getItem() instanceof ToggleableTool ? offhand : ItemStack.EMPTY;
    }
}
