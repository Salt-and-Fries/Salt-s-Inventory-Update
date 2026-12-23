package org.siu.fixture;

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

    public static void prepare(Player player, String id, Function<String, Item> registry) {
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
