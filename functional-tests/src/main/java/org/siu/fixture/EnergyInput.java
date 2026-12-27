package org.siu.fixture;

import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Exercise the published Forge Energy and NeoForge transfer contracts on the server. */
final class EnergyInput {
    private EnergyInput() {}

    static Object forgePort(BlockEntity entity, Direction side) throws ReflectiveOperationException {
        var energy = Class.forName("net.minecraftforge.common.capabilities.ForgeCapabilities").getField("ENERGY");
        var optional = entity.getClass().getMethod("getCapability", energy.getType(), Direction.class)
                .invoke(entity, energy.get(null), side);
        return ((Optional<?>) optional.getClass().getMethod("resolve").invoke(optional)).orElse(null);
    }

    static int insert(Object port, String version, int amount, boolean simulate) throws Exception {
        if (port == null) return 0;
        if (!version.equals("26.1.2")) {
            String root = version.equals("1.20.1") ? "net.minecraftforge." : "net.neoforged.neoforge.";
            return (int) Class.forName(root + "energy.IEnergyStorage").getMethod("receiveEnergy", int.class, boolean.class)
                    .invoke(port, amount, simulate);
        }
        String root = "net.neoforged.neoforge.transfer.";
        var transaction = Class.forName(root + "transaction.Transaction");
        try (var tx = (AutoCloseable) transaction.getMethod("openRoot").invoke(null)) {
            int received = (int) Class.forName(root + "energy.EnergyHandler")
                    .getMethod("insert", int.class, Class.forName(root + "transaction.TransactionContext"))
                    .invoke(port, amount, tx);
            if (!simulate) transaction.getMethod("commit").invoke(tx);
            return received;
        }
    }
}
