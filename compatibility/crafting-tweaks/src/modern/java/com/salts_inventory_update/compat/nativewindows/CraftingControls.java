package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.function.ToIntFunction;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Minecraft input and texture types on the modern client. */
final class CraftingControls extends CraftingButtons {
    private final Identifier channel, atlas;
    private final ToIntFunction<KeyEvent> nativeCode;

    static void install(Identifier channel, Identifier atlas, ToIntFunction<KeyEvent> nativeCode) {
        Bindings bindings = Bindings.bind();
        DesktopClientApi.registerBuiltinAttachment(channel, DesktopWorkspaceWindow.Kind.CRAFTING,
                () -> new CraftingControls(bindings, channel, atlas, nativeCode));
        DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/inventory"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new CraftingControls(bindings, channel, atlas, nativeCode));
        DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new CraftingControls(bindings, channel, atlas, nativeCode));
        if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("extendedcrafting")
                || com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("ae2"))
            DesktopClientApi.registerBuiltinAttachment(channel.withPath("craftingtweaks/additional"),
                    DesktopWorkspaceWindow.Kind.OTHER, CraftingButtons::additionalTable,
                    () -> new CraftingControls(bindings, channel, atlas, nativeCode));
    }

    private CraftingControls(Bindings bindings, Identifier channel, Identifier atlas, ToIntFunction<KeyEvent> nativeCode) {
        super(bindings);
        this.channel = channel;
        this.atlas = atlas;
        this.nativeCode = nativeCode;
    }

    @Override protected boolean shifted() {
        return net.minecraft.client.Minecraft.getInstance().hasShiftDown();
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
        return shortcut(c, slot, false, e.key(), nativeCode.applyAsInt(e), e.modifiers());
    }

    @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, MouseButtonEvent e) {
        return mouseShortcut(c, slot, e.button());
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent e, boolean twice) {
        return click(c, e.x(), e.y(), e.button());
    }
}
