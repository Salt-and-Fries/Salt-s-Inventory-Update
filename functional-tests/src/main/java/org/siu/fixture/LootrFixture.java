package org.siu.fixture;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** Let Lootr generate its own player-specific inventory from an unopened world container. */
public final class LootrFixture {
    public static final String TRAPPED = "loot-trapped_chest";
    public static final String SHULKER = "loot-shulker";
    private final List<ItemStack> contents = new ArrayList<>();
    private int first = -1;

    public static void place(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        var owner = level.getBlockEntity(pos);
        if (owner == null || !owner.getClass().getName().contains(".lootr."))
            throw new IllegalStateException("Missing Lootr block entity");
        try {
            var table = BuiltInLootTables.SIMPLE_DUNGEON;
            if (legacy(owner)) {
                owner.getClass().getMethod("setLootTable", table.getClass(), long.class).invoke(owner, table, 456123L);
            } else {
                owner.getClass().getMethod("setLootTable", table.getClass()).invoke(owner, table);
                owner.getClass().getMethod("setLootTableSeed", long.class).invoke(owner, 456123L);
            }
            owner.setChanged();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private static boolean legacy(Object owner) {
        return owner.getClass().getPackageName().endsWith(".lootr.block.entities");
    }

    private static Object read(Level level, BlockPos pos, String name, String field) {
        var owner = level.getBlockEntity(pos);
        if (owner == null) throw new IllegalStateException("Lost Lootr container at " + pos);
        try {
            if (!legacy(owner)) return owner.getClass().getMethod(name).invoke(owner);
            // In 1.20 the trapped chest inherits both opener fields from LootrChestBlockEntity.
            var source = owner.getClass();
            var declaring = source.getSimpleName().equals("LootrTrappedChestBlockEntity") ? source.getSuperclass() : source;
            var value = declaring.getDeclaredField(field);
            value.setAccessible(true);
            return value.get(owner);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static int openers(Level level, BlockPos pos) {
        var owner = level.getBlockEntity(pos);
        boolean shulker = owner != null && owner.getClass().getSimpleName().equals("LootrShulkerBlockEntity");
        var result = read(level, pos, "getPhysicalOpenerCount", shulker ? "openCount" : "openersCounter");
        return result instanceof net.minecraft.world.level.block.entity.ContainerOpenersCounter counter
                ? counter.getOpenerCount() : (int) result;
    }

    public static boolean lid(Level level, BlockPos pos, boolean open) {
        var status = read(level, pos, "getAnimationStatus", "animationStatus");
        return status == (open ? net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus.OPENED
                : net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus.CLOSED);
    }

    public static boolean powered(Level level, BlockPos pos, boolean open) {
        var state = level.getBlockState(pos);
        int strength = open ? 1 : 0;
        for (var side : Direction.values()) {
            if (state.getSignal(level, pos, side) != strength) return false;
            if (state.getDirectSignal(level, pos, side) != (side == Direction.UP ? strength : 0)) return false;
        }
        return true;
    }

    public static boolean marked(Level level, BlockPos pos, java.util.UUID player) {
        if ((boolean) read(level, pos, "isClientOpened", "opened")) return true;
        // Legacy Lootr also selects the opened texture when this client
        // is in the synced opener set. Other players' UUIDs do not count.
        var owner = level.getBlockEntity(pos);
        if (!legacy(owner)) return false;
        try {
            return ((java.util.Set<?>) owner.getClass().getMethod("getOpeners").invoke(owner)).contains(player);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean ownedBy(ServerPlayer player, AbstractContainerMenu menu, String version) {
        if (!(menu instanceof ChestMenu chest) || chest.getContainer().getContainerSize() != 27) return false;
        var inventory = chest.getContainer();
        var type = inventory.getClass();
        try {
            Object store;
            switch (type.getName()) {
                case "noobanidus.mods.lootr.common.data.LootrInventory" ->
                    store = type.getMethod(version.startsWith("1.") ? "getInfo" : "getInventoryStore").invoke(inventory);
                case "noobanidus.mods.lootr.data.SpecialChestInventory", "net.zestyblaze.lootr.data.SpecialChestInventory" -> {
                    var data = type.getDeclaredField("newChestData");
                    data.setAccessible(true);
                    store = data.get(inventory);
                }
                default -> { return false; }
            }
            // This lookup never creates a second loot inventory. Check both the authenticated
            // player's store and an unopened UUID after the first open and again after taking loot.
            var lookup = store.getClass().getMethod("getInventory", UUID.class);
            var playerId = player.getUUID();
            var unopened = new UUID(playerId.getMostSignificantBits(), playerId.getLeastSignificantBits() ^ 1L);
            return lookup.invoke(store, playerId) == inventory && lookup.invoke(store, unopened) == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect per-player Lootr inventory", failure);
        }
    }

    public void remember(AbstractContainerMenu menu) {
        for (int i = 0; i < 27; i++) {
            var stack = menu.getSlot(i).getItem();
            contents.add(stack.copy());
            if (first == -1 && !stack.isEmpty()) first = i;
        }
        if (first == -1) throw new IllegalStateException("Loot table was empty");
    }

    // The two logical sides own different dynamic registry holders. Compare complete
    // encoded stacks across them and keep ItemStack.matches for changes on a single side.
    public List<JsonElement> encoded(Level level) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
        return contents.stream().map(stack -> encode(ops, stack)).toList();
    }

    private static JsonElement encode(RegistryOps<JsonElement> ops, ItemStack stack) {
        if (stack.isEmpty()) return JsonNull.INSTANCE;
        return ItemStack.CODEC.encodeStart(ops, stack).result().orElseThrow(
                () -> new IllegalStateException("Cannot encode Lootr stack " + stack));
    }

    public record Book(ItemStack stack, JsonElement data) {}

    /** Exercise the 1.21.1 registry-backed component even when the dungeon rolls no enchanted book. */
    public static Book fortuneBook(Level level, int rank) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
        var data = JsonParser.parseString("""
                {"id":"minecraft:enchanted_book","count":1,
                 "components":{"minecraft:stored_enchantments":{"levels":{"minecraft:fortune":%d}}}}
                """.formatted(rank));
        var stack = ItemStack.CODEC.parse(ops, data).result().orElseThrow(
                () -> new IllegalStateException("Cannot create a Fortune " + rank + " book"));
        return new Book(stack, encode(ops, stack));
    }

    public int first() { return first; }
    public boolean matches(ItemStack stack) { return ItemStack.matches(stack, contents.get(first)); }
    public boolean persisted(AbstractContainerMenu menu) {
        return mismatch(menu).isEmpty();
    }

    public String mismatch(AbstractContainerMenu menu) {
        for (int i = 0; i < 27; i++) {
            var expected = i == first ? ItemStack.EMPTY : contents.get(i);
            var actual = menu.getSlot(i).getItem();
            if (!ItemStack.matches(actual, expected))
                return "Container slot " + i + " expected " + expected + ", got " + actual;
        }
        return "";
    }
}
