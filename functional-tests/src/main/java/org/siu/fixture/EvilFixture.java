package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Build real hollow structures before using their controllers. */
public final class EvilFixture {
    public static final String BOOK = "evilcraft:origins_of_darkness";
    public static final String CRAFTER = "evilcraft:exalted_crafter_wooden";
    private EvilFixture() {}

    /** The shipped dark power gem recipe takes 250 mB over 200 ticks on all six releases. */
    public static final String INFUSER = "evil-blood_infuser";

    public enum Infusion {
        UPGRADE("upgrade", 9, 3, "evilcraft:promise_tier_1", true),
        FILL("fill", 10, 0, "evilcraft:bucket_blood", true),
        WORK("work", 11, 1, "evilcraft:dark_gem", true),
        OUTPUT("output", 11, 2, "evilcraft:dark_power_gem", false),
        BUCKET("bucket", 10, 0, "minecraft:bucket", false),
        REMOVE("remove", 9, 3, "evilcraft:promise_tier_1", false);

        public final String label, id;
        public final int playerSlot, slot;
        public final boolean insert;

        Infusion(String label, int playerSlot, int slot, String id, boolean insert) {
            this.label = "evil-infuse-" + label;
            this.playerSlot = playerSlot;
            this.slot = slot;
            this.id = id;
            this.insert = insert;
        }

        // EmptyFluidContainerInTankTickAction drops a changed container at the
        // machine after the NeoForge ItemAccess port. FluidUtil kept a single bucket in slot 0.
        public static boolean ejectsBucket(String version) {
            return switch (version) {
                case "1.20.1", "1.21.1" -> false;
                case "1.21.11", "26.1.2", "26.2", "26.3" -> true;
                default -> throw new IllegalArgumentException("Unreviewed infuser release " + version);
            };
        }

        public static void supply(ServerPlayer player, AbstractContainerMenu menu, Function<String, Item> items) {
            player.getInventory().clearContent();
            for (var step : values()) if (step.insert)
                player.getInventory().setItem(step.playerSlot, new ItemStack(items.apply(step.id)));
            player.inventoryMenu.broadcastFullState();
            menu.broadcastChanges();
        }

        public static boolean stocked(Player player, Function<String, Item> items) {
            for (var step : values()) if (step.insert && !player.getInventory().getItem(step.playerSlot).is(items.apply(step.id)))
                return false;
            return true;
        }

        public boolean changed(Player player, AbstractContainerMenu menu, Item item, boolean ejects) {
            if (!insert) return !menu.getSlot(slot).hasItem() && player.getInventory().getItem(playerSlot).is(item)
                && (this != REMOVE || !enabled(menu));
            if (this == FILL && ejects) {
                var source = player.getInventory().getItem(playerSlot);
                return (source.isEmpty() || source.is(Items.BUCKET)) && !menu.getSlot(slot).hasItem() && amount(menu) == 1000;
            }
            if (!player.getInventory().getItem(playerSlot).isEmpty()) return false;
            return switch (this) {
                case UPGRADE -> menu.getSlot(slot).getItem().is(item) && enabled(menu);
                case FILL -> menu.getSlot(slot).getItem().is(Items.BUCKET) && amount(menu) == 1000;
                case WORK -> menu.getSlot(slot).getItem().is(item) && progressing(menu);
                default -> throw new IllegalStateException(name());
            };
        }

        public static boolean finished(AbstractContainerMenu menu, Item gem) {
            return menu.getSlot(2).getItem().is(gem) && !menu.getSlot(1).hasItem() && amount(menu) == 750;
        }

        public static boolean balanced(ServerPlayer player, BlockPos pos, AbstractContainerMenu menu,
                                       Function<String, Item> items, boolean ejects) {
            var inventory = player.getInventory();
            int buckets = inventory.countItem(Items.BUCKET);
            for (var drop : player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    player.getBoundingBox().inflate(6))) {
                if (drop.getItem().is(Items.BUCKET)) buckets += drop.getItem().getCount();
            }
            if (buckets != 1) return false;
            for (var step : values()) if (!step.insert) {
                if (step == BUCKET && ejects) continue;
                var stack = inventory.getItem(step.playerSlot);
                if (!stack.is(items.apply(step.id)) || stack.getCount() != 1) return false;
            }
            for (int i = 0; i < 7; i++) if (menu.getSlot(i).hasItem()) return false;
            try {
                var machine = player.level().getBlockEntity(pos);
                var tank = machine.getClass().getMethod("getTank").invoke(machine);
                return (int) tank.getClass().getMethod("getFluidAmount").invoke(tank) == 750
                    && !enabled(menu) && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing server infuser tank", failure);
            }
        }

        private static boolean enabled(AbstractContainerMenu menu) {
            try {
                return (boolean) menu.getClass().getMethod("isUpgradeSlotEnabled", int.class).invoke(menu, 1);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing upgrade rail", failure);
            }
        }

        private static int amount(AbstractContainerMenu menu) {
            try {
                var fluid = menu.getClass().getMethod("getFluidStack").invoke(menu);
                return (int) fluid.getClass().getMethod("getAmount").invoke(fluid);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing synchronized fluid gauge", failure);
            }
        }

        /** Sample the translucent left half of the infuser glass, excluding the fluid at the bottom. */
        public static boolean glass(java.nio.file.Path path, int viewport, double left, double top) {
            try {
                var image = javax.imageio.ImageIO.read(path.toFile());
                double scale = image.getWidth() / (double) viewport;
                int rose = 0, ticks = 0;
                for (int y = 0; y < 32; y++) for (int x = 0; x < 6; x++) {
                    int rgb = image.getRGB((int) ((left + x) * scale), (int) ((top + y) * scale));
                    int red = rgb >> 16 & 255;
                    int blue = rgb & 255;
                    if (red > 100 && red < 230 && red - blue > 10) rose++;
                    if (red < 90 && blue < 65) ticks++;
                }
                return rose > 125 && ticks >= 5;
            } catch (java.io.IOException failure) {
                throw new IllegalStateException("Unable to inspect Blood Infuser glass", failure);
            }
        }

        private static boolean progressing(AbstractContainerMenu menu) {
            try {
                int total = (int) menu.getClass().getMethod("getMaxProgress", int.class).invoke(menu, 0);
                int tick = (int) menu.getClass().getMethod("getProgress", int.class).invoke(menu, 0);
                return total > 0 && tick >= total / 4 && tick < total;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing synchronized work progress", failure);
            }
        }
    }

    public static boolean returnToCrafter(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isReturnToInnerInventory").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read return setting", failure);
        }
    }

    public static boolean split(AbstractContainerMenu menu, int first) {
        var a = menu.getSlot(0).getItem();
        var b = menu.getSlot(1).getItem();
        return a.is(Items.OAK_PLANKS) && a.getCount() == first
            && b.is(Items.OAK_PLANKS) && b.getCount() == 4 - first;
    }

    public static boolean cleared(Player player, AbstractContainerMenu menu) {
        if (!returnToCrafter(menu) || !menu.getCarried().isEmpty()
                || player.getInventory().countItem(Items.OAK_PLANKS) != 0) return false;
        for (int i = 0; i < 10; i++) if (menu.getSlot(i).hasItem()) return false;
        int stored = 0;
        for (int i = 10; i < 37; i++) {
            var stack = menu.getSlot(i).getItem();
            if (stack.is(Items.OAK_PLANKS)) stored += stack.getCount();
        }
        return stored == 4;
    }

    public static boolean crafted(ServerPlayer player, AbstractContainerMenu menu, boolean original) {
        return original != returnToCrafter(menu) && CyclopsRecipe.planks(player.getInventory().getItem(9))
                && !menu.getSlot(0).hasItem() && !menu.getSlot(9).hasItem() && menu.getCarried().isEmpty();
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String id,
            Function<String, Block> block) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var casing = switch (id) {
            case "evilcraft:spirit_furnace" -> block.apply("evilcraft:dark_blood_brick");
            case "evilcraft:colossal_blood_chest" -> block.apply("evilcraft:reinforced_undead_planks");
            default -> null;
        };
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        if (casing != null) {
            for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) for (int z = -1; z <= 1; z++) {
                var target = pos.offset(x, y, z);
                if (target.equals(pos)) continue;
                var material = x == 1 && y == 1 && z == 0 ? Blocks.AIR : casing;
                level.setBlockAndUpdate(target, material.defaultBlockState());
            }
        }
        var controller = block.apply(id);
        level.setBlockAndUpdate(pos, controller.defaultBlockState());
        controller.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(controller.asItem()));
        player.inventoryMenu.broadcastFullState();
    }
}
