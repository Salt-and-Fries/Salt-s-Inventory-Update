package org.siu.fixture;

import static org.siu.fixture.IndustrialRoute.field;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** MI's two local display controls only become usable when the server publishes a grid. */
final class ReactorControls {
    private ReactorControls() {}

    static void fill(ServerPlayer player, BlockPos coolant, boolean legacy) {
        var hatch = player.level().getBlockEntity(coolant);
        var inventory = IndustrialStructure.read(hatch, "getInventory");
        long bucket = legacy ? 81_000 : 1000;
        IndustrialWater.insert(field(inventory, "fluidStorage"), bucket, legacy);
        if ((long) IndustrialStructure.read(hatch, "getVariantAmount") != bucket)
            throw new IllegalStateException("MI reactor coolant didn't reach the hatch");
    }

    static void visit(IndustrialRoute route, Supplier<BlockPos> coolant, boolean legacy, boolean live) {
        route.step(live ? "mi-reactor-fill" : "mi-reactor-prefilled", () -> {
            if (live) route.server(player -> fill(player, coolant.get(), legacy));
        }, () -> (!live || route.done()) && tile(route, legacy, legacy ? 81_000 : 1000) >= 0,
                () -> route.capture("mi-reactor-filled"));
        Object[] published = new Object[1];
        if (live && !legacy) route.step("mi-reactor-tracked", () -> route.server(player ->
                published[0] = trackedGrid(route.authoritative(player))), route::done, () -> {});
        switchMode(route, "temperature", false, "TEMPERATURE");
        switchMode(route, "absorption", false, "NEUTRON_ABSORPTION");
        route.step("mi-reactor-spectrum", () -> route.click(162, 160, false),
                () -> !mode(route, "neutronMode").equals("BOTH"), () -> route.capture("mi-reactor-spectrum"));
        route.step("mi-reactor-reset", () -> route.click(162, 160, true),
                () -> mode(route, "neutronMode").equals("BOTH"), () -> {});
        switchMode(route, "reverse", true, "TEMPERATURE");
        route.step("mi-reactor-tile", () -> hoverTile(route, legacy),
                () -> mode(route, "currentMode").equals("TEMPERATURE"), () -> route.capture("mi-reactor-tile"));
        if (live && !legacy) route.step("mi-reactor-stable", () -> route.server(player -> {
            if (trackedGrid(route.authoritative(player)) != published[0])
                throw new IllegalStateException("MI rebroadcast an unchanged idle reactor");
        }), route::done, () -> {});
    }

    private static Object trackedGrid(Object menu) {
        for (Object value : (List<?>) field(menu, "trackedData"))
            if (value != null && value.getClass().getName().endsWith(".NuclearReactorGui$Data")) return value;
        throw new IllegalStateException("Missing tracked MI grid");
    }

    private static void switchMode(IndustrialRoute route, String name, boolean reverse, String expected) {
        String label = "mi-reactor-" + name;
        route.step(label, () -> route.header(14, reverse), () -> mode(route, "currentMode").equals(expected),
                () -> route.capture(label));
    }

    private static String mode(IndustrialRoute route, String key) {
        for (var renderer : (List<?>) field(route.machineScreen(), "renderers")) {
            if (renderer.getClass().getName().endsWith(".NuclearReactorGuiClient$Renderer"))
                return ((Enum<?>) field(renderer, key)).name();
        }
        throw new IllegalStateException("Missing MI reactor renderer");
    }

    private static int tile(IndustrialRoute route, boolean legacy, long amount) {
        var data = field(IndustrialRoute.component(route.active(), "NuclearReactorGuiClient"), "data");
        int width = (int) field(data, "gridSizeX"), height = (int) field(data, "gridSizeY");
        var cells = field(data, "tilesData");
        int index = -1;
        for (int i = 0; i < width * height; ++i) {
            // 1.8.6 sends an array of optional tiles, 2.5.14 wraps each in a TileData record.
            var entry = cells instanceof Optional<?>[] array ? array[i]
                    : (Optional<?>) field(((List<?>) cells).get(i), "data");
            if (entry.isEmpty()) continue;
            try {
                var api = Class.forName("aztech.modern_industrialization.nuclear." +
                        (legacy ? "INuclearTileData" : "NuclearTileData"));
                if ((long) api.getMethod("getVariantAmount").invoke(entry.get()) == amount) {
                    if (index != -1) throw new IllegalStateException("Unexpected extra MI hatch");
                    index = i;
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Missing nuclear tile data", e);
            }
        }
        return index;
    }

    private static void hoverTile(IndustrialRoute route, boolean legacy) {
        var data = field(IndustrialRoute.component(route.active(), "NuclearReactorGuiClient"), "data");
        int width = (int) field(data, "gridSizeX"), height = (int) field(data, "gridSizeY");
        int index = tile(route, legacy, 0);
        if (index < 0) throw new IllegalStateException("MI item hatch missing from the live grid");
        // Both publishers use x * height + y and center the grid at (88,88).
        route.hover(88 - 9 * width + 18 * (index / height) + 9, 88 - 9 * height + 18 * (index % height) + 9);
    }
}
