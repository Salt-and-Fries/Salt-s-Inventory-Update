package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

/** Mount addon parts on the powered fixture in place of its wireless access point. */
public final class AePartFixture {
    public static final String FLOW_TERMINAL = "appliedflowanalytics:flow_terminal";

    private AePartFixture() {}

    public static boolean receivedFlowSnapshot(Object screen) {
        try {
            var received = screen.getClass().getDeclaredField("initialSnapshotReceived");
            received.setAccessible(true);
            return received.getBoolean(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Applied Flow Analytics snapshot", failure);
        }
    }

    public static List<String> items(String version, boolean fabric) {
        var items = new ArrayList<String>();
        boolean legacy = version.equals("1.20.1");
        boolean forge = legacy && !fabric;
        for (String part : List.of("mod_export_bus", "mod_storage_bus", "precise_export_bus", "precise_storage_bus",
                "tag_export_bus", "tag_storage_bus", "threshold_export_bus", "threshold_level_emitter",
                "ex_export_bus_part", "ex_import_bus_part", "active_formation_plane",
                "smart_annihilation_plane", "ex_pattern_access_part")) {
            if (legacy && part.equals("smart_annihilation_plane")) continue;
            items.add((forge ? "expatternprovider:" : "extendedae:") + part);
        }
        if (fabric) {
            items.add("megacells:cell_dock");
            return items;
        }
        if (forge) items.add("expatternprovider:ex_crafting_terminal");
        for (String part : List.of("stock_export_bus_part", "advanced_io_bus_part", "import_export_bus_part")) {
            items.add("advanced_ae:" + part);
        }
        if (forge || version.equals("1.21.1")) {
            items.add("advanced_ae:quantum_crafter_terminal");
            items.add("megacells:cell_dock");
            if (!forge) items.add("expandedae:exp_encoding_terminal");
        } else {
            items.add("advanced_ae:quantum_crafter_terminal_part");
        }
        if (!legacy) {
            items.add("appliedflowanalytics:flow_level_emitter");
            items.add("appliedflowanalytics:flow_monitor");
            items.add(FLOW_TERMINAL);
        }
        return items;
    }

    public static String menu(String item, String version) {
        String owner = item.substring(0, item.indexOf(':') + 1);
        String name = item.substring(owner.length());
        if (version.equals("1.20.1") && !owner.equals("advanced_ae:")) owner = "ae2:";
        if (name.equals("ex_pattern_access_part")) name = "ex_pattern_access_terminal";
        return owner + (name.endsWith("_part") ? name.substring(0, name.length() - "_part".length()) : name);
    }

    public static void mount(MinecraftServer server, ServerPlayer player, BlockPos pos, String id,
                             Function<String, Item> lookup) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        try {
            var level = server.overworld();
            var put = Class.forName("appeng.api.parts.PartHelper").getMethod("setPart",
                    ServerLevel.class, BlockPos.class, Direction.class, Player.class, Class.forName("appeng.api.parts.IPartItem"));
            var cable = lookup.apply("ae2:fluix_glass_cable");
            if (!contains(level, pos, null, cable)) {
                level.removeBlock(pos, false);
                if (put.invoke(null, level, pos, null, player, cable) == null)
                    throw new IllegalStateException("Cannot place ME cable");
            }
            if (put.invoke(null, level, pos, Direction.WEST, player, lookup.apply(id)) == null)
                throw new IllegalStateException("Cannot mount " + id);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare ME part " + id, failure);
        }
    }

    private static boolean contains(BlockGetter level, BlockPos pos, Direction side, Item expected)
            throws ReflectiveOperationException {
        var part = Class.forName("appeng.api.parts.PartHelper").getMethod("getPart", BlockGetter.class,
                BlockPos.class, Direction.class).invoke(null, level, pos, side);
        return part != null && Class.forName("appeng.api.parts.IPart").getMethod("getPartItem").invoke(part) == expected;
    }

    public static boolean ready(Minecraft mc, BlockPos pos, Item expected) {
        try {
            return mc.player.getMainHandItem().isEmpty() && contains(mc.level, pos, Direction.WEST, expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify mounted ME part", failure);
        }
    }

    public static void use(Minecraft mc, BlockPos pos) {
        var center = Vec3.atCenterOf(pos);
        var shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        var hit = shape.clip(center.add(-1, 0, 0), center, pos);
        if (hit == null || hit.getDirection() != Direction.WEST)
            throw new IllegalStateException("No mounted part on the near side of the cable");
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }
}
