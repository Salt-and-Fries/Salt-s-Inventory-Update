package org.siu.fixture;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Supply power and a player-authored sample. All actual processing runs on the publisher's server ticks. */
public final class ShellFixture {
    private static final String ROOT = "com.ultramega.playershells.";

    private ShellFixture() {}

    public static String sample(boolean forge) {
        return forge ? "playershells:dna" : "playershells:blood_syringe";
    }

    private static Object ownerKey() throws ReflectiveOperationException {
        return ((Supplier<?>) Class.forName(ROOT + "registry.ModDataComponentTypes")
                .getField("OWNER_PLAYER").get(null)).get();
    }

    private static int config(String field) throws ReflectiveOperationException {
        return (int) ((Supplier<?>) Class.forName(ROOT + "Config").getField(field).get(null)).get();
    }

    public static void supply(Player player, BlockEntity block, ItemStack sample, boolean forge, String version) {
        try {
            var storage = block.getClass().getField("energyStorage").get(block);
            int capacity = config(forge ? "SHELL_FORGE_ENERGY_CAPACITY" : "CENTRIFUGE_ENERGY_CAPACITY");
            if (version.equals("1.21.1")) {
                var charge = storage.getClass().getMethod("receiveEnergy", int.class, boolean.class);
                while (capacity > 0) {
                    int received = (int) charge.invoke(storage, capacity, false);
                    if (received <= 0) throw new IllegalStateException("No power accepted by " + block);
                    capacity -= received;
                }
            } else {
                storage.getClass().getMethod("set", int.class).invoke(storage, capacity);
            }
            var owner = Class.forName(ROOT + "utils.OwnerData").getConstructor(UUID.class, String.class)
                    .newInstance(player.getUUID(), player.getName().getString());
            ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                    .invoke(sample, ownerKey(), owner);
            if (forge) sample.setCount(config("SHELL_FORGE_DNA_AMOUNT"));
            player.getInventory().setItem(9, sample);
            player.inventoryMenu.broadcastFullState();
            block.setChanged();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare powered shell machine", failure);
        }
    }

    private static boolean created(AbstractContainerMenu menu, Player player) {
        try {
            Object block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
            return player.getUUID().equals(block.getClass().getMethod("getPlayerUuid").invoke(block))
                    && !((Enum<?>) block.getClass().getMethod("getShellState").invoke(block)).name().equals("CREATE")
                    && !menu.getSlot(0).hasItem();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect forge ownership", failure);
        }
    }

    public static boolean conserved(AbstractContainerMenu menu, Player player, boolean forge, int shown) {
        if (!menu.getCarried().isEmpty() || menu.getSlot(0).hasItem() || !player.getInventory().getItem(9).isEmpty())
            return false;
        if (forge) return created(menu, player);
        try {
            var result = menu.getSlot(1).getItem();
            var owner = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                    .invoke(result, ownerKey());
            // Both releases roll nextInt(1, 6) per blood sample. Compare against the actual client stack.
            return shown >= 1 && shown <= 5 && result.getCount() == shown && owner != null
                    && player.getUUID().equals(owner.getClass().getMethod("playerUUID").invoke(owner));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect processed DNA", failure);
        }
    }
}
