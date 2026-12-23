package org.siu.fixture;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Two distinct native charms exercise three live positions of the free socket. */
public final class ReliquaryFixture {
    public static final String BELT = "reliquary:mob_charm_belt";
    public static final String CHARMS = "reliquary:mob_char_belt";
    public static final String CHARM = "reliquary:mob_charm";
    public static final String TOME = "reliquary:alkahestry_tome";

    private ReliquaryFixture() {}

    public static String bookMenu(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1") ? "reliquary:alkahest_tome" : TOME;
    }

    public static void prepare(ServerPlayer player, Item belt, Item charm, String version) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(belt));
        player.getInventory().setItem(12, new ItemStack(belt));
        for (int i = 0; i < 2; i++)
            player.getInventory().setItem(9 + i, charm(charm, i, version));
        player.inventoryMenu.broadcastFullState();
    }

    private static ItemStack charm(Item item, int index, String version) {
        String type = index == 0 ? "minecraft:zombie" : "minecraft:creeper";
        Object key = BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .filter(id -> id.toString().equals(type)).findFirst().orElseThrow();
        if (version.equals("1.20.1")) key = key.toString();
        try {
            return (ItemStack) item.getClass().getMethod("getStackFor", key.getClass()).invoke(item, key);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create a Reliquary charm for " + key, error);
        }
    }

    public static boolean ring(AbstractContainerMenu menu, int filled, Item charm) {
        if (!menu.getClass().getName().equals("reliquary.common.gui.MobCharmBeltMenu")
                || menu.slots.size() < 39 || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i <= 2; i++) {
            var actual = menu.getSlot(i).getItem();
            if (i < filled ? !actual.is(charm) || actual.getCount() != 1 : !actual.isEmpty()) return false;
        }
        return true;
    }

    /** Verify the exact entity variants and physical source as well as menu mirrors. */
    public static boolean stored(Player player, AbstractContainerMenu menu, int filled, Item charm, String version) {
        if (!ring(menu, filled, charm) || !player.inventoryMenu.getCarried().isEmpty()) return false;
        var owner = player.getMainHandItem();
        var duplicate = player.getInventory().getItem(12);
        try {
            var count = owner.getItem().getClass().getMethod("getCharmCount", ItemStack.class);
            if (!count.invoke(owner.getItem(), owner).equals(filled)
                    || !count.invoke(duplicate.getItem(), duplicate).equals(0)) return false;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read the equipped Mob Charm Belt", error);
        }
        for (int i = 0; i < 2; i++) {
            var source = player.getInventory().getItem(9 + i);
            if (i < filled && !source.isEmpty()) return false;
            var actual = i < filled ? menu.getSlot(i).getItem() : source;
            if (!ItemStack.matches(actual, charm(charm, i, version))) return false;
        }
        return true;
    }

    public static void giveTome(ServerPlayer player, Item tome) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tome));
        player.inventoryMenu.broadcastFullState();
    }
}
