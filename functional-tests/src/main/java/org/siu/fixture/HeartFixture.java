package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** BHC amulets use right click, the blade uses sneak-use and the bow uses a sneaking swing. */
public final class HeartFixture {
    public static final String INSERT = "bhc:red_heart_canister";
    private static final String BOW = "bhc:vigor_bow";

    private HeartFixture() {}

    public static boolean sneak(String item) {
        return item.equals(BOW) || item.equals("bhc:blade_of_vitality");
    }

    public static void open(Minecraft mc, String item) {
        if (item.equals(BOW)) swing(mc);
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    private static void swing(Minecraft mc) {
        try {
            var player = net.minecraft.world.entity.LivingEntity.class;
            try {
                player.getMethod("swing", InteractionHand.class).invoke(mc.player, InteractionHand.MAIN_HAND);
            } catch (NoSuchMethodException newAnimation) {
                // Since 26.3 LivingEntity.swing only animates. Let Minecraft handle the attack key
                // so a punch actually reaches the server and BHC's server-side swing callback.
                HostedInput.click(mc.options.keyAttack, () -> {});
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Vigor Bow swing unavailable", failure);
        }
    }

    public static String menu(String item, String version) {
        return item + (version.equals("1.20.1") ? "_container" : "");
    }

    public static int slots(String item) {
        return item.equals("bhc:soul_heart_amulet") ? 5 : 4;
    }

    public static boolean amulet(String id) {
        return id.equals("bhc:heart_amulet") || id.equals("bhc:soul_heart_amulet");
    }

    /** Follow one newly socketed amulet through real Curios equip and removal callbacks. */
    public static final class Wear {
        private float baseline;
        private ItemStack amulet;

        public void prepare(ServerPlayer player, Item item) {
            var held = player.getMainHandItem();
            if (!held.is(item) || !player.getInventory().getItem(9).isEmpty() || player.containerMenu != player.inventoryMenu)
                throw new IllegalStateException("Expected the original amulet with its heart inserted");
            baseline = player.getMaxHealth();
            amulet = held.copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(9, held);
            player.inventoryMenu.broadcastFullState();
        }

        public boolean ready(Player player) {
            return player.getMainHandItem().isEmpty() && ItemStack.matches(amulet, player.getInventory().getItem(9))
                    && player.getMaxHealth() == baseline;
        }

        public Slot socket(AbstractContainerMenu menu, String version) {
            String group = version.equals("1.20.1") ? "heartamulet" : "heart_amulet";
            try {
                var curio = Class.forName("top.theillusivec4.curios.common.inventory.CurioSlot");
                var identifier = curio.getMethod("getIdentifier");
                var cosmetic = curio.getMethod("isCosmetic");
                for (var slot : menu.slots) {
                    if (curio.isInstance(slot) && group.equals(identifier.invoke(slot))
                            && !(boolean) cosmetic.invoke(slot)) return slot;
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read BHC's Curios group", failure);
            }
            throw new IllegalStateException("Missing Curios socket " + group);
        }

        public boolean verified(Player player, AbstractContainerMenu menu, String version, boolean equipped) {
            var worn = socket(menu, version).getItem();
            if (!menu.getCarried().isEmpty() || !player.getMainHandItem().isEmpty()) return false;
            return equipped ? ItemStack.matches(worn, amulet) && player.getInventory().getItem(9).isEmpty()
                    && player.getMaxHealth() == baseline + 2 : worn.isEmpty() && ready(player);
        }
    }
}
