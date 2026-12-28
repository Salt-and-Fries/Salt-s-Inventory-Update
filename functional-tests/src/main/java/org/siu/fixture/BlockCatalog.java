package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.server.level.ServerPlayer;

/** Shared handoff from Creative selection to a survival inventory and an in-world block interaction. */
public interface BlockCatalog {
    static BlockCatalog forScenario(String scenario, String version) {
        return switch (scenario) {
            case "harvestgear" -> new HarvestGear(version);
            case "spiritjar" -> new SpiritJar();
            default -> throw new IllegalArgumentException(scenario);
        };
    }

    List<CatalogProbe> items();

    void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                  Runnable open, BooleanSupplier ready, IntConsumer hover, Runnable close, BooleanSupplier idle,
                  Consumer<String> capture);
}
