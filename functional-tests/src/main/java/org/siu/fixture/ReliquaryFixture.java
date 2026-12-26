package org.siu.fixture;

import java.util.Comparator;
import java.util.Set;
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

    /** Fill the publisher's real capacity using distinct registered mobs. The expected stacks stay server-side. */
    public static final class FullBelt {
        private ItemStack[] expected;
        private volatile int count;

        public void prepare(ServerPlayer player, Item belt, Item charm, Item tome) {
            try {
                var registry = Class.forName("reliquary.item.MobCharmRegistry");
                var names = (Set<?>) registry.getMethod("getRegisteredNames").invoke(null);
                var ordered = names.stream().sorted(Comparator.comparing(Object::toString)).toList();
                if (ordered.size() < 20) throw new IllegalStateException("Unexpected charm registry size " + ordered.size());
                var create = charm.getClass().getMethod("getStackFor", ordered.get(0).getClass());
                var insert = belt.getClass().getMethod("putMobCharmInSlot", ItemStack.class, int.class, ItemStack.class);
                var source = new ItemStack(belt);
                expected = new ItemStack[ordered.size()];
                for (int i = 0; i < ordered.size(); i++) {
                    var stack = (ItemStack) create.invoke(charm, ordered.get(i));
                    if (!stack.is(charm)) throw new IllegalStateException("Invalid charm " + ordered.get(i));
                    expected[i] = stack.copy();
                    insert.invoke(belt, source, i, stack);
                }
                player.getInventory().clearContent();
                player.getInventory().setItem(12, new ItemStack(belt));
                player.setItemInHand(InteractionHand.MAIN_HAND, source);
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(tome));
                player.inventoryMenu.broadcastFullState();
                count = ordered.size();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot prepare a full Reliquary charm belt", failure);
            }
        }

        public int size() { return count; }

        public boolean ready(Player player, Item belt, Item tome) {
            return count > 0 && player.getMainHandItem().is(belt) && player.getOffhandItem().is(tome)
                    && sizeOf(player.getMainHandItem()) == count;
        }

        private static int sizeOf(ItemStack belt) {
            try {
                var item = belt.getItem();
                return (int) item.getClass().getMethod("getCharmCount", ItemStack.class).invoke(item, belt);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect Reliquary belt", failure);
            }
        }

        public boolean visible(AbstractContainerMenu menu, int removed) {
            int filled = count - (removed < 0 ? 0 : 1);
            return menu.slots.size() == count + 37 && menu.getSlot(filled - 1).hasItem()
                    && !menu.getSlot(filled).hasItem() && menu.getCarried().isEmpty();
        }

        public boolean matches(Player player, AbstractContainerMenu menu, int removed) {
            int filled = count - (removed < 0 ? 0 : 1);
            if (!visible(menu, removed) || sizeOf(player.getMainHandItem()) != filled
                    || sizeOf(player.getInventory().getItem(12)) != 0 || !player.inventoryMenu.getCarried().isEmpty()) return false;
            for (int i = 0; i < count; i++) {
                var stack = i == removed ? player.getInventory().getItem(9)
                        : menu.getSlot(removed >= 0 && i > removed ? i - 1 : i).getItem();
                if (!ItemStack.matches(expected[i], stack)) return false;
            }
            return true;
        }
    }
}
