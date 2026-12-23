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
    public static final String ROD = "forcecraft:force_rod";
    public static final String CARD = "forcecraft:item_card";

    public static final String TOME = "forcecraft:upgrade_tome";
    public static final String GUIDE = "fc-infuser-guide";

    public static String storageItem(String id) {
        return switch (id) {
            case "forcecraft:force_pack" -> "minecraft:coal";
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
            case "forcecraft:force_furnace" -> {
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
        String insert = storageItem(id);
        if (insert != null) player.getInventory().setItem(9, new ItemStack(registry.apply(insert)));
        if (CARD.equals(id)) player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 3));
        if ("forcecraft:force_infuser".equals(id)) player.getInventory().setItem(9, new ItemStack(registry.apply(TOME)));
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
