package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the spirit, sword and storage hints baked into the original machine surface. */
record OccultismMachine(String block) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        NativeWindowPolish.installTemplate("occultism", "occultism:otherworld_miner",
            () -> new OccultismMachine("dimensional_mineshaft"));
        NativeWindowPolish.installTemplate("occultism", "occultism:otherworld_butcher",
            () -> new OccultismMachine("dimensional_battlefield"));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        var original = context.originalTitle();
        return original.getString().equals(block) ? Component.translatable("block.occultism." + block) : original;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var layout = NativeWindowPolish.slots(context.nativeView());
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 72);
    }

    @Override public boolean nativeSlotBackground(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        return true;
    }
}
