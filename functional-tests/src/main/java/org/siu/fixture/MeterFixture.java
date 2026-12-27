package org.siu.fixture;

import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The first right click forms the display. Only a second use can open its menu. */
public final class MeterFixture {
    private MeterFixture() {}

    public static void form(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
    }

    public static boolean formed(Minecraft client, BlockPos pos) {
        var state = client.level.getBlockState(pos);
        var controller = state.getBlock().getStateDefinition().getProperty("controller");
        return controller != null && Boolean.TRUE.equals(state.getValue(controller));
    }

    public static final String GUIDE = "energymeter:interface.md";
    private static final int PULSE = 125;

    public static boolean tab(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField("currentTab");
            field.setAccessible(true);
            return ((Enum<?>) field.get(screen)).name().equals(name);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Energy Meter tab", error);
        }
    }

    /** Forge allows one input, then selects outputs. Modern Consume mode accepts five independent inputs. */
    public record Control(String name, int x, int y, boolean shift, String mode, int enabled, String number, String accuracy) {
        private Control(String name, int x, int y, boolean shift, String mode, int enabled) {
            this(name, x, y, shift, mode, enabled, "SHORT", "EXACT");
        }

        public boolean matches(AbstractContainerMenu menu, boolean server, boolean legacy) {
            try {
                // Newer menus hold display copies. Only the server block owns the actual configuration.
                Object view = legacy ? get(menu, "getEntity") : server ? get(menu, "getBlockEntity") : menu;
                if (!mode.equals(((Enum<?>) get(view, legacy ? "getMode" : "getTransferMode")).name())) return false;
                if (legacy && (!number.equals(((Enum<?>) get(view, "getNumberMode")).name())
                        || !accuracy.equals(((Enum<?>) get(view, "getAccuracy")).name()))) return false;
                int inputs = 0, outputs = 0;
                for (var side : Direction.values()) {
                    switch (setting(view, side, legacy, server)) {
                        case "IN" -> inputs++;
                        case "OUT" -> outputs++;
                        case "OFF" -> {}
                        default -> throw new IllegalStateException("Unknown meter setting");
                    }
                }
                return inputs == (legacy ? Math.min(1, enabled) : enabled) && inputs + outputs == enabled;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect meter settings", error);
            }
        }
    }

    public static List<Control> configure(boolean legacy) {
        if (legacy) return List.of(
                new Control("mode", 167, 96, false, "CONSUMER", 0),
                new Control("long", 167, 74, false, "CONSUMER", 0, "LONG", "EXACT"),
                new Control("short", 167, 74, false, "CONSUMER", 0),
                new Control("interval", 167, 118, false, "CONSUMER", 0, "SHORT", "INTERVAL"),
                new Control("exact", 167, 118, false, "CONSUMER", 0),
                new Control("top", 167, 13, false, "CONSUMER", 1),
                new Control("left", 149, 31, false, "CONSUMER", 2),
                new Control("right", 185, 31, false, "CONSUMER", 3),
                new Control("bottom", 167, 49, false, "CONSUMER", 4),
                new Control("ports", 185, 49, false, "CONSUMER", 5));
        return List.of(
                new Control("mode", 129, 61, false, "TRANSFER", 0),
                new Control("consume", 129, 75, false, "CONSUME", 0),
                new Control("top", 45, 118, false, "CONSUME", 1),
                new Control("left", 27, 136, false, "CONSUME", 2),
                new Control("right", 63, 136, false, "CONSUME", 3),
                new Control("bottom", 45, 154, false, "CONSUME", 4),
                new Control("ports", 63, 154, false, "CONSUME", 5));
    }

    public static List<Control> reset(boolean legacy) {
        if (legacy) return List.of(
                new Control("back-off", 185, 49, true, "CONSUMER", 4),
                new Control("bottom-off", 167, 49, true, "CONSUMER", 3),
                new Control("right-off", 185, 31, true, "CONSUMER", 2),
                new Control("disarm", 149, 31, true, "CONSUMER", 1),
                new Control("disconnect", 167, 13, true, "CONSUMER", 0),
                new Control("restore", 167, 96, false, "TRANSFER", 0));
        return List.of(
                new Control("disconnect", 45, 136, true, "CONSUME", 0),
                new Control("restore", 129, 47, false, "SPLIT", 0));
    }

    private static Object get(Object host, String method) throws ReflectiveOperationException {
        return host.getClass().getMethod(method).invoke(host);
    }

    private static String setting(Object view, Direction side, boolean legacy, boolean server)
            throws ReflectiveOperationException {
        Object config = legacy ? get(view, "getSideConfig") : server ? get(view, "getIoConfig") : view;
        String getter = legacy ? "get" : server ? "getSetting" : "getIoSetting";
        var setting = config.getClass().getMethod(getter, Direction.class).invoke(config, side);
        return ((Enum<?>) (legacy ? setting : get(setting, "setting"))).name();
    }

    /** One simulated and one committed pulse per input. No power can enter the front, disabled sides or outputs. */
    public static boolean power(AbstractContainerMenu menu, String version) {
        boolean legacy = version.equals("1.20.1");
        try {
            var entity = (BlockEntity) get(menu, legacy ? "getEntity" : "getBlockEntity");
            int total = 0;
            for (var side : Direction.values()) {
                boolean input = setting(entity, side, legacy, true).equals("IN");
                if (input && legacy) {
                    // Forge only samples the rate with a recognized neighboring connection.
                    var blocks = BuiltInRegistries.BLOCK;
                    var pipe = blocks.stream().filter(b -> blocks.getKey(b).toString().equals("pipez:energy_pipe"))
                            .findFirst().orElseThrow();
                    entity.getLevel().setBlockAndUpdate(entity.getBlockPos().relative(side), pipe.defaultBlockState());
                }
                Object port;
                if (legacy) {
                    var energy = Class.forName("net.minecraftforge.common.capabilities.ForgeCapabilities").getField("ENERGY");
                    var optional = entity.getClass().getMethod("getCapability", energy.getType(), Direction.class)
                            .invoke(entity, energy.get(null), side);
                    port = ((Optional<?>) get(optional, "resolve")).orElse(null);
                } else port = entity.getClass().getMethod("getEnergyCapability", Direction.class).invoke(entity, side);
                int expected = input ? PULSE : 0;
                int simulated = insert(port, version, true);
                int accepted = insert(port, version, false);
                if (simulated != expected || accepted != expected)
                    throw new IllegalStateException(side + " expected " + expected + " FE, got " + simulated + "/" + accepted);
                total += accepted;
            }
            return total == PULSE * (legacy ? 1 : 5);
        } catch (Exception error) {
            throw new IllegalStateException("Cannot deliver meter pulse", error);
        }
    }

    private static int insert(Object port, String version, boolean simulate) throws Exception {
        if (port == null) return 0;
        if (!version.equals("26.1.2")) {
            String root = version.equals("1.20.1") ? "net.minecraftforge." : "net.neoforged.neoforge.";
            return (int) Class.forName(root + "energy.IEnergyStorage").getMethod("receiveEnergy", int.class, boolean.class)
                    .invoke(port, PULSE, simulate);
        }
        String root = "net.neoforged.neoforge.transfer.";
        var transaction = Class.forName(root + "transaction.Transaction");
        try (var tx = (AutoCloseable) transaction.getMethod("openRoot").invoke(null)) {
            int received = (int) Class.forName(root + "energy.EnergyHandler")
                    .getMethod("insert", int.class, Class.forName(root + "transaction.TransactionContext"))
                    .invoke(port, PULSE, tx);
            if (!simulate) transaction.getMethod("commit").invoke(tx);
            return received;
        }
    }

    public static boolean reading(AbstractContainerMenu menu, boolean legacy, boolean server, boolean cleared) {
        try {
            if (legacy) return (double) get(get(menu, "getEntity"), "getTransferRate") > 0;
            return (long) get(server ? get(menu, "getBlockEntity") : menu, "getTotalEnergy") == (cleared ? 0 : 5 * PULSE);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read meter", error);
        }
    }
}
