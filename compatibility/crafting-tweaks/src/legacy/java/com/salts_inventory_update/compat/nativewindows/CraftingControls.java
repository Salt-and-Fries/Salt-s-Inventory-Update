package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Minecraft input and texture types on the legacy client. */
final class CraftingControls extends CraftingButtons {
    private final ResourceLocation channel, atlas;

    static void install(ResourceLocation channel, ResourceLocation atlas) {
        Bindings bindings = Bindings.bind();
        DesktopClientApi.registerBuiltinAttachment(channel, DesktopWorkspaceWindow.Kind.CRAFTING,
                () -> new CraftingControls(bindings, channel, atlas));
        DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/inventory"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new CraftingControls(bindings, channel, atlas));
        DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new CraftingControls(bindings, channel, atlas));
        if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("extendedcrafting")
                || com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("ae2"))
            DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/additional"),
                    DesktopWorkspaceWindow.Kind.OTHER, CraftingButtons::additionalTable,
                    () -> new CraftingControls(bindings, channel, atlas));
    }

    private CraftingControls(Bindings bindings, ResourceLocation channel, ResourceLocation atlas) {
        super(bindings);
        this.channel = channel;
        this.atlas = atlas;
    }

    @Override protected boolean shifted() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }

    @Override protected void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, int u, int v, int w, int h) {
        c.texture(atlas, x, y, u, v, w, h, w, h, 256, 256);
    }

    @Override protected boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data) {
        return c.sendPayload(channel, data);
    }

    @Override protected boolean sendToGrid(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data) {
        return c.sendCraftingPayload(channel, data, CraftingButtons::acceptsTable);
    }

    @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, KeyEvent e) {
        return shortcut(c, slot, false, e.key(), e.scancode(), e.modifiers());
    }

    @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, MouseButtonEvent e) {
        return mouseShortcut(c, slot, e.button());
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent e, boolean twice) {
        return click(c, e.x(), e.y(), e.button());
    }
}
