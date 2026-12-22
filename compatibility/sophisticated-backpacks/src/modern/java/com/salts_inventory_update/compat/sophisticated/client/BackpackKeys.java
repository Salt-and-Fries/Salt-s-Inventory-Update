package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenPayload;

public record BackpackKeys(Predicate<InputConstants.Key> binding, BiConsumer<Integer, String> open)
        implements DesktopBuiltinAttachment {
    public static BackpackShortcuts register(MenuType<?> type) {
        var mapping = KeybindHandler.BACKPACK_OPEN_KEYBIND;
        // The native conflict context expects an AbstractContainerScreen. SIU supplies
        // the focused backpack window or a real player slot instead.
        return BackpackShortcuts.register(type,
                key -> key.equals(mapping.getKey()) && mapping.getKeyModifier().isActive(mapping.getKeyConflictContext()),
                (index, handler) -> ClientPacketDistributor.sendToServer(new BackpackOpenPayload(index, "", handler)),
                (context, index) -> SophisticatedBackpackClientPackets.send(context, new BackpackOpenPayload(index)));
    }

    @Override
    public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, KeyEvent event) {
        return BackpackShortcuts.inventory(context, slotId, key(event), binding, open);
    }

    @Override
    public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, MouseButtonEvent event) {
        return BackpackShortcuts.inventory(context, slotId, InputConstants.Type.MOUSE.getOrCreate(event.button()), binding, open);
    }

    static InputConstants.Key key(KeyEvent event) {
        return InputConstants.getKey(event);
    }
}
