package org.siu.fixture;

import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Supply power and a player-authored sample. All actual processing runs on the publisher's server ticks. */
public final class ShellFixture {
    private static final String ROOT = "com.ultramega.playershells.";
    private static final String NAME = "Haven";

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

    static void charge(BlockEntity block, boolean forge, boolean legacy, boolean refill) {
        try {
            var storage = block.getClass().getField("energyStorage").get(block);
            int capacity = config(forge ? "SHELL_FORGE_ENERGY_CAPACITY" : "CENTRIFUGE_ENERGY_CAPACITY");
            if (refill) {
                var energy = storage.getClass().getMethod(legacy ? "getEnergyStored" : "getAmountAsLong");
                long left = ((Number) energy.invoke(storage)).longValue();
                if (left != capacity - config("SHELL_FORGE_ENERGY_USAGE_CREATION"))
                    throw new IllegalStateException("Wrong energy remaining after creation " + left);
                if (legacy) capacity -= (int) left;
            }
            if (legacy) {
                var charge = storage.getClass().getMethod("receiveEnergy", int.class, boolean.class);
                while (capacity > 0) {
                    int received = (int) charge.invoke(storage, capacity, false);
                    if (received <= 0) throw new IllegalStateException("No power accepted by " + block);
                    capacity -= received;
                }
            } else {
                storage.getClass().getMethod("set", int.class).invoke(storage, capacity);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot charge shell machine", failure);
        }
    }

    public static void supply(Player player, BlockEntity block, ItemStack sample, boolean forge, String version) {
        charge(block, forge, version.equals("1.21.1"), false);
        try {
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

    static BlockEntity host(AbstractContainerMenu menu) {
        try {
            return (BlockEntity) menu.getClass().getMethod("getBlockEntity").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing forge", failure);
        }
    }

    private static boolean matches(AbstractContainerMenu menu, String state) {
        var block = host(menu);
        try {
            var actual = (Enum<?>) block.getClass().getMethod("getShellState").invoke(block);
            int progress = (int) block.getClass().getMethod("getShellPercentage").invoke(block);
            return actual.name().equals(state) && switch (state) {
                case "EXTERMINATE" -> progress == 100;
                case "CREATE" -> progress == 0;
                case "EXTERMINATING" -> progress < 100 && progress > 0;
                default -> false;
            };
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read forge progress", failure);
        }
    }

    private static boolean named(AbstractContainerMenu menu, boolean server) {
        var block = host(menu);
        try {
            var data = server
                    ? Class.forName(ROOT + "storage.ShellSavedData").getMethod("getShellData", ServerLevel.class)
                            .invoke(null, block.getLevel())
                    : Class.forName(ROOT + "storage.ClientShellData").getField("INSTANCE").get(null);
            var state = data.getClass().getMethod("get", UUID.class, UUID.class).invoke(data,
                    block.getClass().getMethod("getPlayerUuid").invoke(block),
                    block.getClass().getMethod("getShellUuid").invoke(block));
            return state != null && NAME.equals(state.getClass().getMethod("customName").invoke(state));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read shell name", failure);
        }
    }

    public static void lifecycle(String version, HostedSteps steps, Supplier<AbstractContainerMenu> menu,
            BiConsumer<Integer, Integer> click, Consumer<String> type, Consumer<String> capture,
            Consumer<Consumer<AbstractContainerMenu>> server, BooleanSupplier completed, Runnable transfer) {
        boolean legacy = version.equals("1.21.1");
        steps.add("shell-power", () -> server.accept(m -> charge(host(m), true, legacy, true)),
                completed, () -> {}, 4);
        steps.add("shell-ready", () -> {}, () -> matches(menu.get(), "EXTERMINATE"),
                () -> capture.accept("shell-ready"), 7);
        transfer.run();
        if (!legacy) {
            steps.add("shell-edit", () -> {
                click.accept(45, 24);
                type.accept(NAME);
            }, () -> true, () -> capture.accept("shell-edit"), 5);
            steps.add("shell-named", () -> click.accept(145, 24), () -> named(menu.get(), false),
                    () -> capture.accept("shell-named"), 6);
            steps.add("shell-name-server", () -> server.accept(m -> {
                if (!named(m, true) || !matches(m, "EXTERMINATE"))
                    throw new IllegalStateException("Shell name or state not persisted");
            }), completed, () -> {}, 3);
            steps.add("shell-confirm", () -> {
                click.accept(88, 63);
                // A rapid second press must be ignored during the publisher's 500 ms arm delay.
                click.accept(88, 63);
            }, () -> matches(menu.get(), "EXTERMINATE"), () -> capture.accept("shell-confirm"), 16);
        }
        steps.add("shell-retiring", () -> click.accept(88, 63), () -> matches(menu.get(), "EXTERMINATING"),
                () -> capture.accept("shell-retiring"), 6);
        steps.add("shell-empty", () -> {}, () -> matches(menu.get(), "CREATE"),
                () -> capture.accept("shell-empty"), 5);
        steps.add("shell-cleared", () -> server.accept(m -> {
            if (!matches(m, "CREATE") || !m.getCarried().isEmpty() || m.getSlot(0).hasItem())
                throw new IllegalStateException("Shell or DNA remained after extermination");
            // Slot 1 is the first player row, not a second forge slot.
            if (!ShellTrip.marker(m.getSlot(1).getItem()))
                throw new IllegalStateException("Retiring the other body changed the returned inventory");
        }), completed, () -> {}, 4);
    }

    private static boolean created(AbstractContainerMenu menu, Player player) {
        try {
            var block = host(menu);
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
