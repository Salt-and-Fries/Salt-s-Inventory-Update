package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Shared published recipes. Only the initial altar charge and player supplies are seeded. */
public enum WitcheryProcess {
    WHEEL("witchery:spinning_wheel", 5, "minecraft:hay_block", "witchery:whiff_of_magic",
        List.of("witchery:golden_thread")),
    DISTILLERY("witchery:distillery", 7, "witchery:foul_fume", "witchery:wood_ash",
        List.of("witchery:oil_of_vitriol", "witchery:gypsum", "minecraft:slime_ball"));

    public final String block;
    public final int slots;
    public final List<String> inputs;
    public final List<String> outputs;

    WitcheryProcess(String block, int slots, String main, String other, List<String> outputs) {
        this.block = block;
        this.slots = slots;
        this.inputs = List.of(main, other);
        this.outputs = outputs;
    }

    public static WitcheryProcess forBlock(String id) {
        if (WHEEL.block.equals(id)) return WHEEL;
        if (DISTILLERY.block.equals(id)) return DISTILLERY;
        return null;
    }

    public void prepare(ServerPlayer player, Level level, BlockPos pos, Function<String, Item> items) {
        for (int i = 0; i < inputs.size(); ++i)
            player.getInventory().setItem(10 + i, new ItemStack(items.apply(inputs.get(i))));
        var source = (BlockItem) items.apply("witchery:altar");
        var altar = pos.east(5);
        if (level.getBlockState(altar).is(source.getBlock())) return;
        level.setBlock(altar.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(altar, source.getBlock().defaultBlockState(), 3);
        source.getBlock().setPlacedBy(level, altar, level.getBlockState(altar), player, new ItemStack(source));
    }

    /** Charge after the altar's first scan. The ordinary block ticks find and consume it. */
    public static boolean charge(Level level, BlockPos pos) {
        var altar = level.getBlockEntity(pos.east(5));
        if (altar == null) throw new IllegalStateException("Missing power source");
        try {
            var type = altar.getClass();
            type.getMethod("setMaxPower", int.class).invoke(altar, 2000);
            type.getMethod("setCurrentPower", int.class).invoke(altar, 2000);
            return (int) type.getMethod("getCurrentPower").invoke(altar) == 2000;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot charge the Witchery altar", error);
        }
    }

    public static boolean processing(AbstractContainerMenu menu) {
        try {
            float fraction = (float) menu.getClass().getMethod("getBurnProgress").invoke(menu);
            return fraction >= 0.2f && fraction < 1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Witchery progress data", error);
        }
    }

    private static boolean single(ItemStack stack, String id) {
        return stack.getCount() == 1 && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public boolean loaded(AbstractContainerMenu menu, int input) {
        return single(menu.getSlot(input).getItem(), inputs.get(input));
    }

    public Slot result(AbstractContainerMenu menu, String id) {
        for (int i = this == WHEEL ? 4 : 3; i < slots; ++i)
            if (single(menu.getSlot(i).getItem(), id)) return menu.getSlot(i);
        return null;
    }

    public boolean ready(AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty()) return false;
        int occupied = 0;
        for (int i = 0; i < slots; ++i) if (menu.getSlot(i).hasItem()) occupied++;
        if (occupied != outputs.size()) return false;
        for (var id : outputs) if (result(menu, id) == null) return false;
        return true;
    }

    public boolean collected(AbstractContainerMenu menu, Player player, Function<String, Item> items) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int i = 0; i < slots; ++i) if (menu.getSlot(i).hasItem()) return false;
        for (String id : outputs) if (player.getInventory().countItem(items.apply(id)) != 1) return false;
        for (String id : inputs) if (player.getInventory().countItem(items.apply(id)) != 0) return false;
        return this == WHEEL ? single(player.getInventory().getItem(9), "witchery:dream_weaver")
            : player.getInventory().countItem(items.apply("witchery:jar")) == 0;
    }
}
