package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Exercise real add-on keys through their cell inventories and a powered storage bus. */
public final class AeKeyFixture {
    public static final String SOURCE = "arseng:portable_source_cell_1k";
    public static final String CHEMICAL = "appmek:portable_chemical_cell_1k";
    public static final String GAS = "appmek:portable_chemical_storage_cell_1k";
    public static final String SOULS = "ae2:terminal";
    public static final String ESSENTIA = "appliedthaumaturge:portable_essentia_cell_1k";
    public static final String ARCANE_WT = "appliedthaumaturge:wireless_arcane_terminal";
    public static final String ESSENTIA_WT = "appliedthaumaturge:wireless_essentia_terminal";
    private static final int SOUL_COUNT = 57;
    private AeKeyFixture() {}

    public static boolean portable(String item) {
        return item.equals(GAS) || item.equals(CHEMICAL) || item.equals(SOURCE)
                || item.equals(ESSENTIA) || item.equals(AeFluxFixture.PORTABLE);
    }

    public static String arcaneMenu(String item) {
        return switch (item) {
            case ESSENTIA -> "appliedthaumaturge:portable_essentia_cell";
            case "appliedthaumaturge:essentia_storage_bus" -> "ae2:storagebus";
            case "appliedthaumaturge:essentia_terminal" -> "ae2:item_terminal";
            default -> item;
        };
    }

    public static String sourceName() {
        try {
            var renderer = Class.forName("gripe._90.arseng.client.SourceRenderer");
            var source = key(SOURCE);
            var name = renderer.getMethod("getDisplayName", source.getClass())
                    .invoke(renderer.getField("INSTANCE").get(null), source);
            return ((net.minecraft.network.chat.Component) name).getString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the Ars Source key", failure);
        }
    }

    public static String menu(String item) {
        return switch (item) {
            case GAS -> "ae2:portable_chemical_cell";
            case CHEMICAL -> "appmek:portable_chemical_cell";
            case SOURCE -> "ae2:portable_fluid_cell";
            case SOULS -> "ae2:item_terminal";
            default -> throw new IllegalArgumentException(item);
        };
    }

    static Object key(String item) throws ReflectiveOperationException {
        if (item.equals(ESSENTIA)) {
            var aer = Class.forName("com.leclowndu93150.thaumaturge.api.aspect.TTAspects").getField("AER").get(null);
            return Class.forName("com.traverse.appliedthaumaturge.me.key.EssentiaKey")
                    .getMethod("of", net.minecraft.resources.ResourceKey.class).invoke(null, aer);
        }
        if (item.equals(AeFluxFixture.PORTABLE)) return AeFluxFixture.energy();
        if (item.equals(SOURCE)) return Class.forName("gripe._90.arseng.me.key.SourceKey").getField("KEY").get(null);
        if (item.equals(SOULS)) return Class.forName("com.buuz135.soulplied_energistics.applied.SoulKey")
                .getField("INSTANCE").get(null);
        boolean legacy = item.equals(GAS);
        var hydrogen = Class.forName("mekanism.common.registries." + (legacy ? "MekanismGases" : "MekanismChemicals"))
                .getField("HYDROGEN").get(null);
        var chemistry = Class.forName("mekanism.api.chemical.ChemicalStack");
        Object stack = legacy ? Class.forName("mekanism.api.chemical.gas.GasStack")
                .getConstructor(Class.forName("mekanism.api.providers.IGasProvider"), long.class).newInstance(hydrogen, 1L)
                : hydrogen.getClass().getMethod("asStack", long.class).invoke(hydrogen, 1L);
        return Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey").getMethod("of", chemistry).invoke(null, stack);
    }

    public static void connectLaser(MinecraftServer server, ServerPlayer player, BlockPos pos, Function<String, Item> lookup) {
        var level = server.overworld();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        server.getCommands().performPrefixedCommand(source, "setblock " + x + " " + y + " " + (z + 1)
                + " ae2:creative_energy_cell");
        server.getCommands().performPrefixedCommand(source, "setblock " + x + " " + (y - 1) + " " + z
                + " industrialforegoingsouls:soul_laser_base");
        try {
            // This machine has no fill API. Seed only its starting inventory, before attaching the storage bus.
            player.getInventory().setItem(9, new ItemStack(lookup.apply(Carrier.LASER.item)));
            player.inventoryMenu.broadcastFullState();
            var laser = level.getBlockEntity(pos.below());
            var souls = laser.getClass().getDeclaredField("soulAmount");
            souls.setAccessible(true);
            souls.setInt(laser, SOUL_COUNT);
            laser.setChanged();
            AePartFixture.mount(server, player, pos, SOULS, lookup);
            var put = Class.forName("appeng.api.parts.PartHelper").getMethod("setPart",
                    ServerLevel.class, BlockPos.class, Direction.class, Player.class, Class.forName("appeng.api.parts.IPartItem"));
            if (put.invoke(null, level, pos, Direction.DOWN, player, lookup.apply("ae2:storage_bus")) == null)
                throw new IllegalStateException("Cannot attach storage bus above Soul Laser Base");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare Warden Soul storage", failure);
        }
    }

    /** An actual cursor item, inspected via the same key provider as AE2. */
    public enum Carrier {
        // A single click in AE2 19 fills at most one key unit. AE2 15 offers the whole stack.
        JAR("ars_nouveau:source_jar", "gripe._90.arseng.me.strategy.SourceContainerItemStrategy", 1),
        LEGACY_JAR(JAR.item, JAR.provider, WirelessTerminalFixture.STOCK),
        TANK("mekanism:basic_chemical_tank", "me.ramidzkh.mekae2.ae2.ChemicalContainerItemStrategy", WirelessTerminalFixture.STOCK),
        LASER("industrialforegoingsouls:soul_laser_base",
                "com.buuz135.soulplied_energistics.applied.strategies.SoulContainerStrategy", 0);

        public final String item;
        private final String provider;

        private final int withdrawn;

        Carrier(String item, String provider, int withdrawn) {
            this.withdrawn = withdrawn;
            this.item = item;
            this.provider = provider;
        }

        public static Carrier forKey(String id, String version) {
            return switch (id) {
                case SOURCE -> version.equals("1.20.1") ? LEGACY_JAR : JAR;
                case GAS, CHEMICAL -> TANK;
                case SOULS -> LASER;
                default -> throw new IllegalArgumentException(id);
            };
        }

        public String action(boolean right) {
            if (this == LASER) return right ? "-reject-drain" : "-reject-fill";
            return right ? "-drain" : "-fill";
        }

        // Soulplied advertises a nominal five souls on every mod item. Its container
        // strategy refuses both insertion and extraction. Only the world laser stores souls.
        public boolean matches(ItemStack stack, Item expected, String id, boolean filled) {
            if (!stack.is(expected) || stack.getCount() != 1) return false;
            try {
                var type = Class.forName(provider);
                var strategy = id.equals(SOURCE) ? type.getField("INSTANCE").get(null) : type.getConstructor().newInstance();
                var value = type.getMethod("getContainedStack", ItemStack.class).invoke(strategy, stack);
                int amount = this == LASER ? 5 : filled ? withdrawn : 0;
                if (value == null) return amount == 0;
                return (long) value.getClass().getMethod("amount").invoke(value) == amount
                        && key(id).equals(value.getClass().getMethod("what").invoke(value));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect " + item, failure);
            }
        }

        public boolean changed(Slot cell, String id, boolean right) {
            if (right || this == LASER) return listed(cell, id);
            try {
                return (long) cell.getClass().getMethod("getStoredAmount").invoke(cell) == WirelessTerminalFixture.STOCK - withdrawn;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read remaining amount in " + id, failure);
            }
        }

        public boolean balanced(MinecraftServer server, ServerPlayer player, BlockPos pos, ItemStack carried,
                                Item expected, String id, boolean right) {
            if (!matches(carried, expected, id, !right) || !player.getInventory().getItem(9).isEmpty()) return false;
            if (right || this == LASER) return stored(server, player, pos, id);
            try {
                return WirelessTerminalFixture.hasStock(WirelessTerminalFixture.storage(player.getMainHandItem()),
                        key(id), WirelessTerminalFixture.STOCK - withdrawn);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read cell " + id, failure);
            }
        }
    }

    public static boolean listed(Slot cell, String item) {
        try {
            var entry = cell.getClass().getMethod("getEntry").invoke(cell);
            int expected = item.equals(SOULS) ? SOUL_COUNT : WirelessTerminalFixture.STOCK;
            return entry != null && key(item).equals(entry.getClass().getMethod("getWhat").invoke(entry))
                    && (long) cell.getClass().getMethod("getStoredAmount").invoke(cell) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect catalog row for " + item, failure);
        }
    }

    public static boolean stored(MinecraftServer server, ServerPlayer player, BlockPos pos, String item) {
        try {
            if (item.equals(SOULS)) {
                var laser = server.overworld().getBlockEntity(pos.below());
                return (int) laser.getClass().getMethod("getSoulAmount").invoke(laser) == SOUL_COUNT;
            }
            ItemStack cell = player.getMainHandItem();
            return !cell.isEmpty() && WirelessTerminalFixture.hasStock(WirelessTerminalFixture.storage(cell),
                    key(item), WirelessTerminalFixture.STOCK);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read stored resources for " + item, failure);
        }
    }
}
