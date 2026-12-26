package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Start with a visible half-charge, then require real generation through the adjacent burner. */
public final class AgritechCapacitor {
    private AgritechCapacitor() {}

    public static final String BURNER = "agritechevolved:biomass_burner";
    public static final String FUEL = "agritechevolved:compacted_biomass";

    public static void fuel(ServerPlayer player, AbstractContainerMenu menu, Block burner, ItemStack fuel) {
        try {
            var capacitor = (BlockEntity) menu.getClass().getField("blockEntity").get(menu);
            int capacity = read(menu, "getMaxEnergyStored");
            if (capacity <= 0 || read(menu, "getEnergyStored") != 0)
                throw new IllegalStateException("Expected an empty AgriTech capacitor");
            capacitor.getClass().getMethod("forceSetEnergy", int.class).invoke(capacitor, capacity / 2);
            if (read(menu, "getEnergyStored") != capacity / 2)
                throw new IllegalStateException("Failed to prepare a half-full AgriTech capacitor");

            // Each station starts on a stone foundation. The next station replaces this burner.
            var pos = capacitor.getBlockPos().below();
            var level = player.level();
            level.setBlock(pos, burner.defaultBlockState(), 3);
            if (!(level.getBlockEntity(pos) instanceof MenuProvider provider))
                throw new IllegalStateException("Missing biomass burner at " + pos);
            var source = provider.createMenu(0, player.getInventory(), player);
            if (source == null) throw new IllegalStateException("Missing biomass burner menu");
            try {
                var input = source.getSlot(36);
                if (input.hasItem() || !input.mayPlace(fuel))
                    throw new IllegalStateException("Biomass burner refused " + fuel);
                input.set(fuel);
            } finally {
                source.removed(player);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the AgriTech capacitor", failure);
        }
    }

    public static boolean charging(AbstractContainerMenu menu, int tier) {
        int capacity = read(menu, "getMaxEnergyStored");
        int stored = read(menu, "getEnergyStored");
        return read(menu, "getTier") == tier && read(menu, "getTransferRate") > 0
                && capacity > 0 && stored > capacity / 2 && stored <= capacity;
    }

    private static int read(AbstractContainerMenu menu, String field) {
        try {
            return (int) menu.getClass().getMethod(field).invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the AgriTech capacitor's " + field, failure);
        }
    }
}
