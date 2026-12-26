package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The RFTools Storage transfer contains the result first and nine sample cells.
 * Resolve the receiver from the live menu, including tablets linked to another dimension. */
public final class McJtyGrid {
    private McJtyGrid() {}

    public static final String CHANNEL = "sendrecipe";
    public static String handler(String menu) {
        return switch (menu) {
            case "modular_storage" -> "mcjty.rftoolsstorage.compat.jei.StorageRecipeTransferHandler";
            case "storage_scanner" -> "mcjty.rftoolsstorage.compat.jei.StorageScannerRecipeTransferHandler";
            case "storage_scanner_remote" -> "mcjty.rftoolsstorage.compat.jei.RemoteStorageScannerRecipeTransferHandler";
            default -> "";
        };
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        var id = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type));
        DesktopServerApi.registerNativePayload(type, id.withPath(CHANNEL),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) McJtyGrid::apply);
    }

    record Pattern(List<ItemStack> cells, BlockPos pos) {}

    // RFTools writes JEI views positionally, even when a crafting extension
    // declared the output last. Keep empty input cells in their original order.
    static <T> List<T> transferOrder(List<T> layout, List<T> inputs, T output) {
        if (layout.size() == inputs.size() + 1 && layout.get(0) == output) return layout;
        var cells = new ArrayList<T>(inputs.size() + 1);
        cells.add(output);
        cells.addAll(inputs);
        return List.copyOf(cells);
    }

    static Pattern read(FriendlyByteBuf input, int count, Supplier<ItemStack> item, boolean optionalPosition) {
        if (count != 10) throw new IllegalArgumentException("Invalid RFTools sample count");
        var cells = new ArrayList<ItemStack>(count);
        for (int i = 0; i < count; i++) cells.add(item.get());
        if (optionalPosition && !input.readBoolean()) throw new IllegalArgumentException("Missing RFTools destination");
        var pos = input.readBlockPos();
        if (input.isReadable()) throw new IllegalArgumentException("Trailing RFTools samples");
        return new Pattern(cells, pos);
    }

    private static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || !context.carriedStack().isEmpty() || player.isSpectator()
                || !(menu instanceof McJtyMenus.PlayerSlots owner) || owner.siu$inventory() != player.getInventory()
                || !menu.stillValid(player)) {
            context.reject("Unavailable RFTools crafting grid");
            return;
        }
        var pattern = McJtyPattern.decode(context);
        try {
            // The packet only carries a position. Never resolve a remote scanner in
            // the player's current world or let a replacement inherit a pending transfer.
            if (!(menu.getClass().getMethod(McJtyPattern.TILE_GETTER).invoke(menu) instanceof BlockEntity tile)
                    || tile.isRemoved() || !pattern.pos().equals(tile.getBlockPos())
                    || !(tile.getLevel() instanceof ServerLevel level) || !level.isLoaded(pattern.pos())
                    || level.getBlockEntity(pattern.pos()) != tile) {
                context.reject("Stale RFTools crafting grid");
                return;
            }
            var cells = pattern.cells();
            if (cells.get(0).isEmpty() || !McJtyPattern.matches(level, cells)) {
                context.reject("RFTools pattern does not match a server recipe");
                return;
            }
            tile.getClass().getMethod("setGridContents", List.class).invoke(tile, cells);
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("RFTools Storage grid API changed", failure);
        }
    }
}
