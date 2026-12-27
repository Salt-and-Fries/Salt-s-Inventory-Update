package org.siu.fixture;

import java.lang.reflect.Modifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Read the publisher's current count without forcing a recount or touching its open menu. */
public final class StorageOpeners {
    private StorageOpeners() {}

    public static boolean sortBalance(Player owner, AbstractContainerMenu menu, boolean manual, Item item) {
        int stored = menu.slots.subList(0, menu.slots.size() - 36).stream().map(slot -> slot.getItem())
                .filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
        return stored == (manual ? 0 : 5) && owner.getInventory().countItem(item) == (manual ? 5 : 0)
                && owner.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean lid(Level level, BlockPos pos, boolean open) {
        return level.getBlockEntity(pos) instanceof LidBlockEntity lid && lid.getOpenNess(1) == (open ? 1 : 0);
    }

    public static boolean personal(String name) {
        return name.equals("mek-personal_chest") || name.equals("mek-personal_barrel");
    }

    public static boolean personalLid(String name, Level level, BlockPos pos, boolean open) {
        return name.equals("mek-personal_chest") ? lid(level, pos, open)
                : level.getBlockState(pos).getValue(BlockStateProperties.OPEN) == open;
    }

    public static int count(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) throw new IllegalStateException("No storage block at " + pos);
        // Storage Delight names this stateManager on Fabric. Mekanism declares it on the parent.
        for (Class<?> owner = tile.getClass(); owner != null; owner = owner.getSuperclass()) {
            for (var field : owner.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !ContainerOpenersCounter.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    return ((ContainerOpenersCounter) field.get(tile)).getOpenerCount();
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException("Cannot read " + field, failure);
                }
            }
        }
        throw new IllegalStateException("No opener counter on " + tile.getClass().getName());
    }
}
