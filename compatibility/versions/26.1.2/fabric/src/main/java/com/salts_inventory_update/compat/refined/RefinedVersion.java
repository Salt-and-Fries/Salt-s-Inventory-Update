package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.api.support.slotreference.PlayerSlotReference;
import com.refinedmods.refinedstorage.common.support.packet.c2s.UseSlotReferencedItemPacket;
import com.refinedmods.refinedstorage.common.support.packet.c2s.GridAutocraftingTasksSubscriptionPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTaskAddedPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTaskRemovedPacket;
import com.refinedmods.refinedstorage.common.support.packet.s2c.GridAutocraftingTasksUpdatePacket;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class RefinedVersion {
    private RefinedVersion() {}

    static Identifier button(boolean hovered) {
        return Identifier.fromNamespaceAndPath("minecraft", hovered ? "widget/button_highlighted" : "widget/button");
    }

    static Identifier id() {
        return Identifier.fromNamespaceAndPath("salts_inventory_compat", "refinedstorage/windows");
    }

    static void bindGrid(MenuType<AbstractContainerMenu> type) {
        RefinedWindows.bind(type, GridAutocraftingTasksSubscriptionPacket.PACKET_TYPE,
                GridAutocraftingTasksSubscriptionPacket.STREAM_CODEC, GridAutocraftingTasksSubscriptionPacket::handle);
    }

    static void registerUpdates() {
        RefinedUpdates.register(GridAutocraftingTaskAddedPacket.PACKET_TYPE, GridAutocraftingTaskAddedPacket.class,
                GridAutocraftingTaskAddedPacket.STREAM_CODEC, GridAutocraftingTaskAddedPacket::handle);
        RefinedUpdates.register(GridAutocraftingTaskRemovedPacket.PACKET_TYPE, GridAutocraftingTaskRemovedPacket.class,
                GridAutocraftingTaskRemovedPacket.STREAM_CODEC, GridAutocraftingTaskRemovedPacket::handle);
        RefinedUpdates.register(GridAutocraftingTasksUpdatePacket.PACKET_TYPE, GridAutocraftingTasksUpdatePacket.class,
                GridAutocraftingTasksUpdatePacket.STREAM_CODEC, GridAutocraftingTasksUpdatePacket::handle);
    }

    static PlayerSlotReference activatedSlot(UseSlotReferencedItemPacket packet) {
        return packet.playerSlotReference();
    }

    static ItemStack resolve(PlayerSlotReference slot, Player player) {
        return slot.get(player);
    }

    static final class View extends RefinedClient.Template {
        private record StorageTitle(Component original, Language language, Component translated) {}
        private StorageTitle storageTitle;

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            var original = context.originalTitle();
            // Refined Types 1.0.3 requests block.* but only ships these storage names under item.*.
            if (!(original.getContents() instanceof TranslatableContents text) || text.getArgs().length != 0
                    || !text.getKey().startsWith("block.refinedtypes.") || !text.getKey().endsWith("_storage_block")
                    || !original.getSiblings().isEmpty()) return original;
            var language = Language.getInstance();
            if (storageTitle == null || storageTitle.original() != original || storageTitle.language() != language) {
                String item = "item." + text.getKey().substring("block.".length());
                var translated = !language.has(text.getKey()) && original.getString().equals(text.getKey()) && language.has(item)
                        ? Component.translatable(item).setStyle(original.getStyle()) : original;
                storageTitle = new StorageTitle(original, language, translated);
            }
            return storageTitle.translated();
        }

        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
            if (event.isEscape()) return leaveFlowDetails(context);
            return gridShortcut(context, key -> key.matches(event), screen -> screen.keyPressed(event));
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            Identifier channel, byte[] data) {
            applyUpdate(context, channel.toString(), data);
        }
    }
}
