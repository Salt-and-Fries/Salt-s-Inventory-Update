package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** MineColonies' native handlers read player.containerMenu. Apply their sample setters
 * only to the teaching session addressed by the authenticated desktop transport. */
final class ColonyLessons {
    static final String TRANSFER = "transfer_recipe_crafting_teaching";
    static final String SWITCH = "switch_recipe_crafting";

    private ColonyLessons() {}

    interface Decoder {
        Samples read(DesktopServerPayloadContext<AbstractContainerMenu> context);
    }

    record Samples(ItemStack[] items, boolean complete) {
        static Samples read(FriendlyByteBuf input, int count, Supplier<ItemStack> readItem) {
            if (count < 0 || count > 9) throw new IllegalArgumentException("Invalid lesson sample count");
            var items = new ItemStack[9];
            for (int n = 0; n < count; ++n) {
                int i = input.readInt();
                if (i < 0 || i >= items.length || items[i] != null)
                    throw new IllegalArgumentException("Invalid lesson slot");
                items[i] = readItem.get();
            }
            Arrays.setAll(items, i -> items[i] == null ? ItemStack.EMPTY : items[i]);
            boolean complete = input.readBoolean();
            if (input.isReadable()) throw new IllegalArgumentException("Trailing lesson data");
            return new Samples(items, complete);
        }
    }

    static void bind(MenuType<AbstractContainerMenu> type, String kind, Decoder reader) {
        var key = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type));
        DesktopServerApi.registerNativePayload(type, key.withPath(TRANSFER),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context ->
                        apply(context, kind, reader));
        if (kind.equals("Crafting"))
            DesktopServerApi.registerNativePayload(type, key.withPath(SWITCH),
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) ColonyLessons::cycle);
    }

    private static boolean valid(DesktopServerPayloadContext<AbstractContainerMenu> context, String kind) {
        return context.visible() && context.carriedStack().isEmpty() && !context.player().isSpectator()
                && context.menu().getClass().getName().equals(ColonyMenus.CONTAINER + kind)
                && context.menu().stillValid(context.player());
    }

    private static void cycle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        try {
            if (!valid(context, "Crafting") || context.data().length != 0
                    || !(boolean) menu.getClass().getMethod("canSwitchRecipes").invoke(menu)) {
                context.reject("Recipe switch unavailable");
                return;
            }
            menu.getClass().getMethod("switchRecipes").invoke(menu);
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("MineColonies recipe selection changed", failure);
        }
    }

    private static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, String kind, Decoder decoder) {
        if (!valid(context, kind)) {
            context.reject("Unavailable teaching session");
            return;
        }
        var menu = context.menu();
        var type = menu.getClass();
        var samples = decoder.read(context);
        var items = samples.items();
        try {
            switch (kind) {
                case "Crafting" -> {
                    boolean full = (boolean) type.getMethod("isComplete").invoke(menu);
                    int width = full ? 3 : 2;
                    if (samples.complete() != full || menu.slots.size() != width * width + 37) {
                        context.reject("Recipe does not fit the teaching grid");
                        return;
                    }
                    // Both editors use JEI's three-wide indexing. The first
                    // native slot holds only the preview, including for 2x2.
                    var click = type.getMethod("handleSlotClick", Slot.class, ItemStack.class);
                    for (int i = 0; i < width * width; ++i)
                        click.invoke(menu, menu.getSlot(i + 1), items[3 * (i / width) + i % width]);
                }
                case "CraftingFurnace" -> type.getMethod("setFurnaceInput", ItemStack.class).invoke(menu, items[0]);
                case "CraftingBrewingstand" -> {
                    type.getMethod("setInput", ItemStack.class).invoke(menu, items[0]);
                    type.getMethod("setContainer", ItemStack.class).invoke(menu, items[1]);
                }
                default -> throw new IllegalStateException("Unknown teaching menu " + kind);
            }
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("MineColonies teaching editor changed", failure);
        }
    }
}
