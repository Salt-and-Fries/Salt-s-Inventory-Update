package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Observations shared by the original and SIU clients. Input always goes through the active screen. */
public final class AeFluxFixture {
    private AeFluxFixture() {}

    public static final String PROVIDER = "ae2:pattern_provider";
    public static final String CARD = "appflux:induction_card";
    public static final String PORTABLE = "appflux:fe_1k_portable_cell";
    public static final String ACCESSOR = "appflux:flux_accessor";
    public static final String ACCESSOR_SCREEN = "com.glodblock.github.appflux.client.gui.GuiFluxAccessor";
    public static final String DISK_SCREEN = "com.sts15.enderdrives.screen.EnderDiskFrequencyScreen";
    public static List<Disk> disks() {
        return List.of(new Disk("ender-item", "enderdrives:ender_disk_1k"),
                new Disk("ender-fluid", "enderdrives:ender_fluid_disk_1k"));
    }

    public static void prepare(ServerPlayer player, Function<String, Item> lookup) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(9, new ItemStack(lookup.apply(CARD)));
        player.getInventory().setItem(12, new ItemStack(lookup.apply("ae2:network_tool")));
        player.inventoryMenu.broadcastFullState();
    }

    public static Slot upgrade(AbstractContainerMenu menu) {
        try {
            var semantics = Class.forName("appeng.menu.SlotSemantics");
            var upgrade = semantics.getField("UPGRADE").get(null);
            var getter = menu.getClass().getMethod("getSlotSemantic", Slot.class);
            for (var slot : menu.slots) if (upgrade.equals(getter.invoke(menu, slot))) return slot;
            throw new IllegalStateException("Pattern Provider has no upgrade rail");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Pattern Provider slots", failure);
        }
    }

    public static Object energy() throws ReflectiveOperationException {
        var type = Class.forName("com.glodblock.github.appflux.common.me.key.type.EnergyType");
        return Class.forName("com.glodblock.github.appflux.common.me.key.FluxKey")
                .getMethod("of", type).invoke(null, type.getField("FE").get(null));
    }

    public static boolean configured(AbstractContainerMenu menu, boolean output) {
        try {
            return menu.getClass().getField("fastMode").getBoolean(menu)
                    && (!output || menu.getClass().getField("ioMode").getInt(menu) == 1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Flux Accessor settings", failure);
        }
    }

    public static boolean stored(Object host, boolean output) {
        try {
            return (boolean) host.getClass().getMethod("isFastMode").invoke(host)
                    && (!output || ((Enum<?>) host.getClass().getMethod("getIOMode").invoke(host)).name().equals("OUTPUT"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Flux Accessor block state", failure);
        }
    }

    public static final class Disk {
        public final String name;
        public final String id;
        private int edited;

        public Disk(String name, String id) {
            this.name = name;
            this.id = id;
        }

        public boolean open(Object screen) {
            return screen != null && screen.getClass().getName().equals(DISK_SCREEN);
        }

        private static int number(Object screen, String field) {
            try {
                var member = screen.getClass().getDeclaredField(field);
                member.setAccessible(true);
                return member.getInt(screen);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read EnderDrives " + field, failure);
            }
        }

        public void edit(Object screen, java.util.function.BiConsumer<Integer, Integer> click) {
            int before = number(screen, "frequency");
            click.accept(number(screen, "leftPos") + 38, number(screen, "topPos") + 26);
            edited = number(screen, "frequency");
            if (before == edited) throw new IllegalStateException("EnderDrives did not change frequency");
        }

        public boolean stored(ItemStack stack) {
            try {
                return edited == (int) stack.getItem().getClass().getMethod("getFrequency", ItemStack.class).invoke(null, stack);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read EnderDrives frequency", failure);
            }
        }

        public boolean reopened(Object screen) {
            return open(screen) && number(screen, "frequency") == edited;
        }
    }
}
