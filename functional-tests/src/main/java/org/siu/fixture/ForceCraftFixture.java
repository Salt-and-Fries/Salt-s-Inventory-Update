package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Force storage opens from the upstream V binding while a compatible tool is held. */
public final class ForceCraftFixture {
    public static final String PACK = "forcecraft:force_pack";
    public static final String FURNACE = "forcecraft:force_furnace";
    public static final String GRANT = "recipe give @a minecraft:smooth_stone";
    public static final String QUERY = "smooth stone";
    public static final String ROD = "forcecraft:force_rod";
    public static final String CARD = "forcecraft:item_card";

    public static final String TOME = "forcecraft:upgrade_tome";
    public static final String GUIDE = "fc-infuser-guide";

    public static String storageItem(String id) {
        return switch (id) {
            case PACK -> "minecraft:coal";
            case "forcecraft:force_belt" -> "minecraft:milk_bucket";
            default -> null;
        };
    }

    public record MachineAction(int playerSlot, String input, int target, int result, String expected) {
        public boolean delivered(AbstractContainerMenu menu, Player player, Function<String, Item> registry) {
            var stack = menu.getSlot(result).getItem();
            return player.getInventory().getItem(playerSlot).isEmpty() && stack.is(registry.apply(expected))
                    && stack.getCount() == 1 && (target == result || !menu.getSlot(target).hasItem());
        }
    }

    public static List<MachineAction> actions(String id, String version) {
        return switch (id) {
            case "forcecraft:force_engine" -> List.of(
                    new MachineAction(9, "minecraft:lava_bucket", 0, 2, "minecraft:bucket"),
                    new MachineAction(10, "minecraft:water_bucket", 1, 3, "minecraft:bucket"));
            case FURNACE -> {
                // The vanilla furnace superclass now owns the player inventory slots.
                int slot = version.startsWith("26.") ? 39 : 3;
                yield List.of(new MachineAction(9, "forcecraft:speed_core", slot, slot, "forcecraft:speed_core"));
            }
            default -> List.of();
        };
    }

    public static boolean complete(String id, String version, AbstractContainerMenu menu, Player player, Function<String, Item> registry) {
        if (!menu.getCarried().isEmpty()) return false;
        for (var action : actions(id, version)) if (!action.delivered(menu, player, registry)) return false;
        if (!id.equals("forcecraft:force_engine")) return true;
        try {
            if (version.startsWith("26.")) {
                var engine = menu.getClass().getMethod("getBlockEntity").invoke(menu);
                var tank = engine.getClass().getMethod("getTank").invoke(engine);
                var amount = Class.forName("net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler")
                        .getMethod("getAmountAsInt", int.class);
                return amount.invoke(tank, 0).equals(1000) && amount.invoke(tank, 1).equals(1000);
            }
            var engine = menu.getClass().getMethod("getTile").invoke(menu);
            return engine.getClass().getMethod("getFuelAmount").invoke(engine).equals(1000)
                    && engine.getClass().getMethod("getThrottleAmount").invoke(engine).equals(1000);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Force Engine reservoirs", failure);
        }
    }

    public static void prepare(Player player, String id, String version, Function<String, Item> registry) {
        for (var action : actions(id, version))
            player.getInventory().setItem(action.playerSlot(), new ItemStack(registry.apply(action.input())));
        if (FURNACE.equals(id)) {
            player.getInventory().setItem(10, new ItemStack(Items.COBBLESTONE));
            player.getInventory().setItem(11, new ItemStack(Items.COAL));
        }
        String insert = storageItem(id);
        if (insert != null) player.getInventory().setItem(9, new ItemStack(registry.apply(insert)));
        if (CARD.equals(id)) player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 3));
        if ("forcecraft:force_infuser".equals(id)) player.getInventory().setItem(9, new ItemStack(registry.apply(TOME)));
    }

    public static boolean placed(AbstractContainerMenu menu, Player player) {
        var input = menu.getSlot(0).getItem();
        return input.is(Items.STONE) && input.getCount() == 1 && menu.getSlot(39).hasItem()
                && !menu.getSlot(2).hasItem() && player.getInventory().countItem(Items.STONE) == 0;
    }

    public static boolean smelted(AbstractContainerMenu menu, Player player, boolean smooth, boolean collected) {
        var output = menu.getSlot(2).getItem();
        var result = smooth ? Items.SMOOTH_STONE : Items.STONE;
        return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem() && menu.getCarried().isEmpty()
                && (collected ? output.isEmpty() : output.is(result) && output.getCount() == 1)
                && player.getInventory().countItem(result) == (collected ? 1 : 0)
                && (!smooth || (menu.getSlot(39).hasItem() && player.getInventory().countItem(Items.STONE) == 0))
                && player.getInventory().countItem(Items.COAL) == 0
                && player.getInventory().countItem(Items.COBBLESTONE) == 0;
    }

    /** Upgrade the same saved pack, including the single coal from the base-capacity round trip. */
    public static void upgradePack(Player player, String version) {
        try {
            String storage = version.equals("1.21.1") ? "components.storage" : "storage";
            var manager = Class.forName("com.mrbysco.forcecraft." + storage + ".StorageManager");
            var pack = manager.getMethod("getOrCreatePack", ItemStack.class).invoke(null, player.getMainHandItem());
            var handler = pack.getClass().getMethod("getInventory").invoke(pack);
            var capacity = handler.getClass().getMethod("getSlotsInUse");
            if (!capacity.invoke(handler).equals(8)) throw new IllegalStateException("Expected the initial pack row");
            handler.getClass().getMethod("applyUpgrade", int.class).invoke(handler, 4);
            if (!capacity.invoke(handler).equals(40)) throw new IllegalStateException("Expected five pack rows");
            player.getInventory().setItem(9, new ItemStack(Items.DIAMOND));
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot upgrade Force Pack storage", failure);
        }
    }

    public static boolean packRows(AbstractContainerMenu menu, Player player, boolean filled) {
        if (menu.slots.size() != 76 || !menu.getCarried().isEmpty()) return false;
        var first = menu.getSlot(0).getItem();
        var last = menu.getSlot(39).getItem();
        return first.is(Items.COAL) && first.getCount() == 1 && player.getInventory().countItem(Items.COAL) == 0
                && (filled ? last.is(Items.DIAMOND) && last.getCount() == 1 : last.isEmpty())
                && player.getInventory().countItem(Items.DIAMOND) == (filled ? 0 : 1);
    }

    public static boolean ironPattern(AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < 10; i++) {
            var stack = menu.getSlot(i).getItem();
            if (!stack.is(i == 0 ? Items.IRON_BLOCK : Items.IRON_INGOT) || stack.getCount() != 1) return false;
        }
        return true;
    }

    public static boolean ironCard(AbstractContainerMenu menu, Player player) {
        var inventory = player.getInventory();
        return ironPattern(menu) && inventory.countItem(Items.IRON_BLOCK) == 0
                && inventory.countItem(Items.IRON_INGOT) == 0 && inventory.countItem(Items.OAK_LOG) == 3;
    }

    public static boolean edited(AbstractContainerMenu menu, Player player) {
        var logs = player.getInventory().getItem(9);
        var preview = menu.getSlot(0).getItem();
        var sample = menu.getSlot(1).getItem();
        return logs.is(Items.OAK_LOG) && logs.getCount() == 3 && menu.getCarried().isEmpty()
                && preview.is(Items.OAK_PLANKS) && preview.getCount() == 4
                && sample.is(Items.OAK_LOG) && sample.getCount() == 1;
    }

    private ForceCraftFixture() {}

    public static Object guide(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing ForceCraft guide field " + name, failure);
        }
    }

    public static void openTool() {
        try {
            var handler = Class.forName("com.mrbysco.forcecraft.client.KeybindHandler");
            HostedInput.click((KeyMapping) handler.getField("KEY_FORCE").get(null), () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press ForceCraft's force storage binding", failure);
        }
    }
}
