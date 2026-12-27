package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Dungeon containers that share a vanilla chest menu but track openers on their own tile. */
public enum DungeonStorage {
    CASKET(45), SKULL(45), TREASURE(27), SENTRY(27);

    public final int size;

    DungeonStorage(int size) { this.size = size; }

    public static DungeonStorage of(String block) {
        return switch (block) {
            case "twilightforest:keepsake_casket" -> CASKET;
            case "twilightforest:skull_chest" -> SKULL;
            case "aether:treasure_chest" -> TREASURE;
            case "aether_ii:sentry_crate" -> SENTRY;
            default -> null;
        };
    }

    public void stock(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Container chest) || chest.getContainerSize() != size || !chest.isEmpty())
            throw new IllegalStateException("Expected an empty " + this + " with " + size + " slots");
        // Model an already unlocked dungeon. Only the publisher's normal right click can open it.
        if (this == TREASURE) {
            try {
                chest.getClass().getMethod("setLocked", boolean.class).invoke(chest, false);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot prepare an unlocked Aether treasure chest", error);
            }
        }
        chest.setItem(size - 1, new ItemStack(Items.DIAMOND, 5));
    }

    public boolean lid(Level level, BlockPos pos, boolean open) {
        return this == SENTRY ? level.getBlockState(pos).getValue(BlockStateProperties.OPEN) == open
                : StorageOpeners.lid(level, pos, open);
    }

    public boolean stored(Level level, BlockPos pos, ServerPlayer player, boolean open, String minecraft) {
        if (!(level.getBlockEntity(pos) instanceof Container chest) || chest.getContainerSize() != size) return false;
        int count;
        if (this == CASKET && minecraft.equals("1.20.1")) {
            try {
                var field = chest.getClass().getDeclaredField("numPlayersUsing");
                field.setAccessible(true);
                count = field.getInt(chest);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read Twilight Forest chest opener count", error);
            }
        } else count = StorageOpeners.count(level, pos);
        boolean correct = count == (open ? 1 : 0) && chest.getItem(size - 1).isEmpty() && chest.countItem(Items.DIAMOND) == 5
                && chest.getItem(0).is(Items.DIAMOND) && chest.getItem(0).getCount() == 5
                && player.containerMenu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
        // The next fixture replaces the casket in place. Prevent its verified stock
        // from dropping into the player's hotbar while the Skull Chest is open.
        if (correct && !open && this == CASKET) chest.removeItem(0, 5);
        return correct;
    }
}
