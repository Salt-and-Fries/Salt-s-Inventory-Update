package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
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
        return AePartFixture.firstSlot(menu, "UPGRADE");
    }

    public static boolean returned(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu, Item card) {
        var source = player.getInventory().getItem(9);
        return source.is(card) && source.getCount() == 1 && !upgrade(menu).hasItem()
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static final List<String> BUSES = List.of("ae2:import_bus", "ae2:export_bus", "ae2:storage_bus");

    /** ConfigInventory stores a key filter. No energy is taken from the network. */
    static void bind(Object part) throws ReflectiveOperationException {
        bind(part, energy());
    }

    static void bind(Object part, Object key) throws ReflectiveOperationException {
        var config = part.getClass().getMethod("getConfig").invoke(part);
        var type = Class.forName("appeng.api.stacks.GenericStack");
        var stack = type.getConstructor(Class.forName("appeng.api.stacks.AEKey"), long.class).newInstance(key, 1L);
        config.getClass().getMethod("setStack", int.class, type).invoke(config, 0, stack);
        if (!key.equals(config.getClass().getMethod("getKey", int.class).invoke(config, 0)))
            throw new IllegalStateException("Bus rejected " + key + " filter: " + part.getClass().getName());
    }

    public static Slot filter(AbstractContainerMenu menu) {
        return AePartFixture.firstSlot(menu, "CONFIG");
    }

    public static boolean bound(AbstractContainerMenu menu) {
        try {
            return energy().equals(displayedKey(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read displayed FE filter", failure);
        }
    }

    static Object displayedKey(AbstractContainerMenu menu) throws ReflectiveOperationException {
        var stack = filter(menu).getItem();
        if (stack.isEmpty()) return null;
        var type = Class.forName("appeng.api.stacks.GenericStack");
        var filter = type.getMethod("unwrapItemStack", ItemStack.class).invoke(null, stack);
        return filter == null ? null : type.getMethod("what").invoke(filter);
    }

    public static boolean cleared(AbstractContainerMenu menu) {
        try {
            var part = menu.getClass().getMethod("getHost").invoke(menu);
            var config = part.getClass().getMethod("getConfig").invoke(part);
            return config.getClass().getMethod("getKey", int.class).invoke(config, 0) == null
                    && filter(menu).getItem().isEmpty() && menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read bus configuration", failure);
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

        public Disk(String name, String id) {
            this.name = name;
            this.id = id;
        }

        public boolean open(Object screen) {
            return screen != null && screen.getClass().getName().equals(DISK_SCREEN);
        }
    }

    /** Continue from the previous save with the same held disk, including its scope and transfer mode. */
    public enum DiskSetting {
        GLOBAL("", 256, 0), PERSONAL("-personal", 2567, 1), TEAM("-team", 2567, 2);

        public final String suffix;
        private final int frequency, transfer;

        DiskSetting(String suffix, int frequency, int transfer) {
            this.suffix = suffix;
            this.frequency = frequency;
            this.transfer = transfer;
        }

        public static List<DiskSetting> sequence(boolean teams) {
            return teams ? List.of(GLOBAL, PERSONAL, TEAM) : List.of(GLOBAL, PERSONAL);
        }

        private static Object value(Object screen, String field) {
            try {
                var member = screen.getClass().getDeclaredField(field);
                member.setAccessible(true);
                return member.get(screen);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read EnderDrives " + field, failure);
            }
        }

        public void edit(Object screen, BiConsumer<Integer, Integer> click, String version) {
            int x = (int) value(screen, "leftPos"), y = (int) value(screen, "topPos");
            if (this == GLOBAL) {
                if ((int) value(screen, "frequency") != 0) throw new IllegalStateException("Expected a fresh disk");
                click.accept(x + 38, y + 26);
            } else {
                if (this == TEAM && (!(boolean) value(screen, "ftbTeamsLoaded") || !PERSONAL.reopened(screen)))
                    throw new IllegalStateException("Cannot enter Team scope from this disk");
                click.accept(x + 145, y + 94);
                click.accept(x + 109, y + 94);
                if (this == PERSONAL) {
                    click.accept(x + 58, y + 93);
                    CreativeInput.type((Screen) screen, "7", version.startsWith("1."));
                }
            }
        }

        public boolean stored(ItemStack stack) {
            try {
                var item = stack.getItem().getClass();
                return frequency == (int) item.getMethod("getFrequency", ItemStack.class).invoke(null, stack)
                        && transfer == (int) item.getMethod("getTransferMode", ItemStack.class).invoke(null, stack)
                        && name().equals(((Enum<?>) item.getMethod("getScope", ItemStack.class).invoke(null, stack)).name());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read EnderDrives frequency", failure);
            }
        }

        public boolean reopened(Object screen) {
            return screen != null && screen.getClass().getName().equals(DISK_SCREEN)
                    && (int) value(screen, "frequency") == frequency && (int) value(screen, "transferMode") == transfer
                    && name().equals(((Enum<?>) value(screen, "currentScope")).name());
        }
    }
}
