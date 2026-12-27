package com.salts_inventory_update.compat.enderio;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.enderio.mixin.CoordinateAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Ender IO 6 uses an empty menu and writes a new sheet once on server removal. */
public final class ForgeCoordinates {
    public static final ResourceLocation RENAME = ResourceIds.of("salts_inventory_compat", "enderio/rename");
    static final String MENU = "enderio:coordinate";

    private ForgeCoordinates() {}

    static Item sourceItem(CoordinateAccess editor) {
        return BuiltInRegistries.ITEM.get(ResourceIds.of("enderio",
                editor.siu$printout() ? "location_printout" : "coordinate_selector"));
    }

    private record Source(int slot, Item item, CompoundTag selection) {
        boolean matches(ItemStack candidate) {
            return candidate.is(item) && (selection == null || selection.equals(candidate.getTagElement("CoordinateSelection")));
        }
    }

    private static Source source(Player player, AbstractContainerMenu menu) {
        var editor = (CoordinateAccess) menu;
        var item = sourceItem(editor);
        var inventory = player.getInventory();
        for (int slot : new int[]{inventory.selected, Inventory.SLOT_OFFHAND}) {
            var stack = inventory.getItem(slot);
            if (!stack.is(item)) continue;
            if (!editor.siu$printout()) return new Source(slot, item, null);
            var selection = stack.getTagElement("CoordinateSelection");
            if (selection != null && editor.siu$name().equals(stack.getHoverName().getString()))
                return new Source(slot, item, selection.copy());
        }
        throw new IllegalStateException("Coordinate editor lost its source");
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        NativeMenuSupport.bindNative(type, true);
        DesktopItemSources.register(type, (player, menu) -> {
            var source = source(player, menu);
            return new DesktopItemSources.Source(source.slot, MENU + "/" + source.slot,
                    player.getInventory().getItem(source.slot), source::matches);
        });
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Source>() {
            @Override public Source createState(DesktopServerSessionContext<AbstractContainerMenu, Source> context) {
                return source(context.player(), context.menu());
            }
        });
        DesktopServerApi.registerNativePayload(type, RENAME, (DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu>) context -> {
            if (!context.visible() || !(context.state() instanceof Source source) || !context.menu().stillValid(context.player()))
                return;
            var stack = context.player().getInventory().getItem(source.slot);
            byte[] data = context.data();
            if (!source.matches(stack) || data.length > 150) {
                context.reject("Changed coordinate source or oversized label");
                return;
            }
            String name = new String(data, StandardCharsets.UTF_8);
            if (name.length() > 50 || !Arrays.equals(data, name.getBytes(StandardCharsets.UTF_8))) {
                context.reject("Invalid coordinate label");
                return;
            }
            var editor = (CoordinateAccess) context.menu();
            editor.siu$setName(name);
            // The original updateName iterates both hands, including a different printout.
            if (editor.siu$printout()) {
                if (name.isBlank()) stack.resetHoverName();
                else stack.setHoverName(Component.literal(name).withStyle(ChatFormatting.AQUA));
                context.player().getInventory().setChanged();
            }
            context.broadcastChanges();
        });
    }
}
