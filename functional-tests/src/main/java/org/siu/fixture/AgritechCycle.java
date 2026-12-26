package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Real AgriTech work on both clients. Only the source capacitor starts precharged. */
public enum AgritechCycle {
    BASIC, ADVANCED, COMPOSTER, SILO, SPREADER;

    public static final String SOIL = "agritechevolved:infused_farmland";
    private static final String CAPACITOR = "agritechevolved:capacitor_tier1";
    private static final String PLANTER = "agritechevolved:basic_planter";

    public static AgritechCycle find(String label) {
        return switch (label) {
            case "ate-basic_planter" -> BASIC;
            case "ate-advanced_planter" -> ADVANCED;
            case "ate-composter" -> COMPOSTER;
            case "ate-silo" -> SILO;
            case "ate-fertilizer_spreader" -> SPREADER;
            default -> null;
        };
    }

    // The advanced planter places two upgrade sockets between its soil and fertilizer.
    private int fertilizer() { return this == ADVANCED ? 40 : 38; }

    public record Recipe(int x, int y, String category) {
        public boolean selected(Object screen) {
            return JeiLookup.selected(screen, "com.misterd.agritechevolved.compat.jei." + category + "RecipeCategory");
        }
    }

    /** Exercise the bottom clickable pixel, including the inclusive powered-machine bounds. */
    public Recipe recipe(String version) {
        if (!version.equals("1.21.1") && !version.equals("26.1.2")) return null;
        return switch (this) {
            case BASIC -> new Recipe(43, 71, "Planter");
            case ADVANCED -> new Recipe(34, 73, "Planter");
            case COMPOSTER -> new Recipe(88, 72, "Compost");
            default -> null;
        };
    }

    public int[] inputs() { return this == BASIC || this == ADVANCED ? new int[]{37, fertilizer()} : new int[0]; }

    public int source(int slot) { return slot == 37 ? 10 : 11; }

    public String input(int slot) { return slot == 37 ? SOIL : AgritechCapacitor.FUEL; }

    public void start(ServerPlayer player, AbstractContainerMenu menu, Function<String, Block> blocks,
                      Function<String, Item> items) {
        if ((this == BASIC || this == ADVANCED) && (!menu.getSlot(36).getItem().is(Items.WHEAT_SEEDS)
                || !menu.getSlot(37).getItem().is(items.apply(SOIL))
                || !menu.getSlot(fertilizer()).getItem().is(items.apply(AgritechCapacitor.FUEL))))
            throw new IllegalStateException("Incomplete planter inputs");
        if (this == BASIC) return;
        if (read(menu, "getEnergyStored").intValue() != 0 || output(menu, items) != 0)
            throw new IllegalStateException("Machine worked without its power source");

        var level = player.level();
        var pos = machine(menu).getBlockPos();
        if (this == SILO || this == SPREADER) {
            int range = range(menu);
            // Use the Y boundary to keep the two controls loaded independently
            // of client view distance. Stone under each stops passive export.
            for (boolean outside : new boolean[]{false, true}) {
                var target = target(pos, range, outside);
                level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(target.below(), Blocks.STONE.defaultBlockState(), 3);
                level.setBlock(target, blocks.apply(PLANTER).defaultBlockState(), 3);
                if (this != SILO) continue;
                var neighbor = planter(player, target);
                try {
                    for (int i = 36; i <= 38; i++) {
                        var stack = new ItemStack(i == 36 ? Items.WHEAT_SEEDS : items.apply(input(i)));
                        var slot = neighbor.getSlot(i);
                        if (slot.hasItem() || !slot.mayPlace(stack))
                            throw new IllegalStateException("Invalid boundary planter slot " + i);
                        slot.set(stack);
                    }
                } finally {
                    neighbor.removed(player);
                }
            }
        }
        level.setBlock(pos.below(), blocks.apply(CAPACITOR).defaultBlockState(), 3);
        var capacitor = level.getBlockEntity(pos.below());
        try {
            int charge = read(capacitor, "getMaxEnergyStored").intValue() / 2;
            capacitor.getClass().getMethod("forceSetEnergy", int.class).invoke(capacitor, charge);
            if (charge <= 0 || read(capacitor, "getEnergyStored").intValue() != charge)
                throw new IllegalStateException("Failed to charge source capacitor");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing capacitor source", failure);
        }
    }

    public boolean running(AbstractContainerMenu menu) {
        if (this != BASIC && read(menu, "getEnergyStored").intValue() <= 0) return false;
        return switch (this) {
            case BASIC -> read(machine(menu), "getGrowthProgress").floatValue() >= 0.25F;
            case ADVANCED -> read(menu, "getGrowthProgress").floatValue() >= 0.25F;
            case COMPOSTER -> read(menu, "getProgress").intValue() * 4 >= read(menu, "getMaxProgress").intValue()
                    && read(menu, "getProgress").intValue() > 0;
            case SILO, SPREADER -> true;
        };
    }

    public int output(AbstractContainerMenu menu, Function<String, Item> items) {
        if (this == SPREADER) return 16 - menu.getSlot(36).getItem().getCount();
        int slot = productSlot(menu, items);
        return slot < 0 ? 0 : menu.getSlot(slot).getItem().getCount();
    }

    public int productSlot(AbstractContainerMenu menu, Function<String, Item> items) {
        int first = switch (this) {
            case BASIC -> 39;
            case ADVANCED -> 41;
            case COMPOSTER -> 48;
            case SILO -> 36;
            case SPREADER -> throw new IllegalStateException("A spreader exports to neighboring planters");
        };
        int end = first + (this == SILO ? 63 : this == COMPOSTER ? 3 : 12);
        var product = product(items);
        for (int i = first; i < end; i++) if (menu.getSlot(i).getItem().is(product)) return i;
        return -1;
    }

    private Item product(Function<String, Item> items) {
        return this == COMPOSTER ? items.apply("agritechevolved:biomass") : Items.WHEAT;
    }

    public boolean completed(AbstractContainerMenu menu, Function<String, Item> items) {
        if (!menu.getCarried().isEmpty()) return false;
        int count = output(menu, items);
        if (this == SPREADER) return count == 16;
        if (this == COMPOSTER) return count == 1 && !menu.getSlot(36).hasItem();
        return count > 0 && (this == SILO || !menu.getSlot(fertilizer()).hasItem());
    }

    public boolean collected(Player player, AbstractContainerMenu menu, Function<String, Item> items, int amount) {
        return amount > 0 && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && output(menu, items) == 0 && player.getInventory().countItem(product(items)) == amount;
    }

    public boolean verified(ServerPlayer player, AbstractContainerMenu menu, Function<String, Item> items,
                            int amount) {
        if (!completed(menu, items) || output(menu, items) != amount) return false;
        if (this == BASIC) return true;
        var pos = machine(menu).getBlockPos();
        var capacitor = player.level().getBlockEntity(pos.below());
        if (read(capacitor, "getEnergyStored").intValue() >= read(capacitor, "getMaxEnergyStored").intValue() / 2)
            return false;
        if (this != SILO && this != SPREADER) return true;
        int range = range(menu);
        for (boolean outside : new boolean[]{false, true}) {
            var neighbor = planter(player, target(pos, range, outside));
            try {
                var fertilizer = neighbor.getSlot(38).getItem();
                if (this == SILO) {
                    if (!fertilizer.isEmpty() || (BASIC.output(neighbor, items) > 0) != outside) return false;
                } else if (outside ? !fertilizer.isEmpty()
                        : !fertilizer.is(Items.BONE_MEAL) || fertilizer.getCount() != amount) return false;
            } finally {
                neighbor.removed(player);
            }
        }
        return true;
    }

    private int range(AbstractContainerMenu menu) {
        int expected = this == SILO && menu.getSlot(99).hasItem() ? 32 : 16;
        int range = read(machine(menu), "getRange").intValue();
        if (range != expected) throw new IllegalStateException("Unexpected " + this + " range " + range);
        return range;
    }

    private static BlockPos target(BlockPos pos, int range, boolean outside) {
        return outside ? pos.above(range + 1).west() : pos.above(range).east();
    }

    private static AbstractContainerMenu planter(ServerPlayer player, BlockPos pos) {
        var provider = (MenuProvider) player.level().getBlockEntity(pos);
        var menu = provider.createMenu(0, player.getInventory(), player);
        if (menu == null) throw new IllegalStateException("Missing boundary planter " + pos);
        return menu;
    }

    private static BlockEntity machine(AbstractContainerMenu menu) {
        try {
            return (BlockEntity) menu.getClass().getField("blockEntity").get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the AgriTech menu's block entity", failure);
        }
    }

    private static Number read(Object source, String method) {
        try {
            return (Number) source.getClass().getMethod(method).invoke(source);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read AgriTech " + method, failure);
        }
    }
}
