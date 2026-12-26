package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 20.0.1 opens a shared cache entry as an editable tree. Later versions use parseRaw here. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbfiltersystem.registry.item.SmartFilterItem", remap = false)
abstract class SmartFilterDraftMixin {
    @Inject(method = "getFilter", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private static void siu$editorDraft(ItemStack stack, CallbackInfoReturnable<Object> callback) {
        var cached = callback.getReturnValue();
        // Leave InvalidFilter and the publisher's diagnostic path alone.
        if (cached == null || !cached.getClass().getName().equals("dev.ftb.mods.ftbfiltersystem.filter.compound.RootFilter")
                || !DesktopClientApi.isDesktopAvailable()) return;
        try {
            var encoded = stack.getItem().getClass().getMethod("getFilterString", ItemStack.class).invoke(null, stack);
            var parse = Class.forName("dev.ftb.mods.ftbfiltersystem.util.FilterParser").getDeclaredMethod("parseRaw", String.class);
            parse.setAccessible(true);
            callback.setReturnValue(parse.invoke(null, encoded));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open a private Smart Filter draft", failure);
        }
    }
}
