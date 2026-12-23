package org.siu.fixture;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The conveyor opens at a selected upgrade. A transporter opens on the
 * rim of a connector, while its center changes the transfer direction. */
public final class TransportFixture {
    private TransportFixture() {}

    public static boolean matches(String name) {
        return name.startsWith("conveyor-") || name.startsWith("transporter-");
    }

    private static boolean conveyor(String name) { return name.startsWith("conveyor-"); }

    public static boolean filter(String name) {
        return name.equals("conveyor-extraction") || name.equals("transporter-item");
    }

    // A same-tick swap can coalesce the air and replacement block updates.
    // ConveyorTile.loadAdditional retains its existing upgrade per side.
    // Finish the removal on both sides before preparing the next attachment.
    public static void clear(Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    public static String connector(String name) {
        return "industrialforegoing:" + name.substring("transporter-".length()) + "_transporter_type";
    }

    // IF 3.7.5 omits the unannotated Transporters map in live server updates.
    // The original client must first place the part through ItemTransporterType.
    public static void prepareConnector(ServerPlayer player, Level level, BlockPos pos, String name,
                                        Block chamber, net.minecraft.world.item.Item item) {
        player.getInventory().clearContent();
        if (filter(name)) IndustrialFixture.seedSample(player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
        var support = name.equals("transporter-fluid") ? chamber : Blocks.CHEST;
        level.setBlockAndUpdate(pos.east(), support.defaultBlockState());
    }

    public static void attach(Minecraft mc, BlockPos pos) {
        var hit = HostedInput.hit(mc, pos.east());
        if (hit.getDirection() != Direction.WEST)
            throw new IllegalStateException("Missed west face of connector support");
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) throw new IllegalStateException("Connector placement rejected " + result);
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, String name, Block base, Block attached) {
        player.getInventory().clearContent();
        if (filter(name)) IndustrialFixture.seedSample(player);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos.east(), attached.defaultBlockState());
        level.setBlockAndUpdate(pos, base.defaultBlockState());
        base.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(base.asItem()));
        String kind = name.substring(name.indexOf('-') + 1);
        String key = conveyor(name) ? "upgrade_" + kind : kind.toUpperCase(Locale.ROOT) + "_TRANSPORTER";
        try {
            var module = Class.forName("com.buuz135.industrial.module.ModuleTransportStorage");
            var factory = module.getField(key).get(null);
            var facings = (Set<?>) read(factory, "getValidFacings");
            var face = facings.contains(Direction.EAST) ? Direction.EAST : Direction.DOWN;
            if (!facings.contains(face)) throw new IllegalStateException("Unsupported attachment " + name);
            var tile = level.getBlockEntity(pos);
            tile.getClass().getMethod("addUpgrade", Direction.class, Object.class).invoke(tile, face, factory);
            var installed = attachments(level, pos, name).get(face);
            if (!(boolean) read(installed, "hasGui")) throw new IllegalStateException("No controls for " + name);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to prepare " + name, failure);
        }
    }

    private static Map<?, ?> attachments(Level level, BlockPos pos, String name) {
        return (Map<?, ?>) read(level.getBlockEntity(pos), conveyor(name) ? "getUpgradeMap" : "getTransporterTypeMap");
    }

    private static Object read(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect transport " + method, failure);
        }
    }

    private static boolean correctPart(Object part, String name) {
        String kind = name.substring(name.indexOf('-') + 1);
        String expected = Character.toUpperCase(kind.charAt(0)) + kind.substring(1);
        return part != null && part.getClass().getSimpleName().equals(conveyor(name)
                ? "Conveyor" + expected + "Upgrade" : "Transporter" + expected + "Type");
    }

    public static boolean selected(Level level, BlockPos pos, AbstractContainerMenu menu, String name) {
        return correctPart(attachments(level, pos, name).get(read(menu, "getFacing")), name);
    }

    public static boolean filtered(Level level, BlockPos pos, AbstractContainerMenu menu, String name, String version, boolean set) {
        var part = attachments(level, pos, name).get(read(menu, "getFacing"));
        if (!correctPart(part, name)) return false;
        Object filter;
        if (conveyor(name)) {
            // The extraction upgrade has no public filter accessor.
            try {
                var field = part.getClass().getDeclaredField("filter");
                field.setAccessible(true);
                filter = field.get(part);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect extraction filter", failure);
            }
        } else filter = read(part, "getFilter");
        var slots = (Object[]) read(filter, conveyor(name) || version.equals("1.20.1") ? "getFilter" : "getFilterSlots");
        if (slots.length != 15) return false;
        for (int index = 0; index < slots.length; index++) {
            var stack = (ItemStack) read(slots[index], "getStack");
            if (set && index == 0 ? !stack.is(Items.STONE) : !stack.isEmpty()) return false;
        }
        return true;
    }

    public static boolean balanced(ServerPlayer player, Level level, BlockPos pos, AbstractContainerMenu menu,
                                   String name, String version, boolean set) {
        return IndustrialFixture.sample(player.getInventory().getItem(9)) && menu.getCarried().isEmpty()
                && player.inventoryMenu.getCarried().isEmpty() && filtered(level, pos, menu, name, version, set);
    }

    static boolean adjusted(Level level, BlockPos pos, AbstractContainerMenu menu, String name, String setting, String version) {
        var part = attachments(level, pos, name).get(read(menu, "getFacing"));
        if (!correctPart(part, name)) return false;
        if (conveyor(name)) {
            try {
                var ratio = part.getClass().getDeclaredField("ratio");
                ratio.setAccessible(true);
                return ratio.getInt(part) == (setting.equals("increase") ? 2 : 1);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect splitting ratio", failure);
            }
        }
        boolean classic = version.equals("1.20.1");
        var owner = classic ? part : read(part, "getFilter");
        return (boolean) read(owner, classic ? "isWhitelist" : "isWhitelisted")
                && (boolean) read(owner, "isRegulated") == setting.equals("regulate")
                && ((Enum<?>) read(part, "getAction")).name().equals("EXTRACT");
    }

    public static boolean ready(Level level, BlockPos pos, String name) {
        var parts = attachments(level, pos, name);
        return parts.size() == 1 && correctPart(parts.values().iterator().next(), name);
    }

    public static void changeParts(Level level, BlockPos pos, boolean replace) {
        try {
            var module = Class.forName("com.buuz135.industrial.module.ModuleTransportStorage");
            var tile = level.getBlockEntity(pos);
            var add = tile.getClass().getMethod("addUpgrade", Direction.class, Object.class);
            var remove = tile.getClass().getMethod("removeUpgrade", Direction.class, boolean.class);
            if (replace) {
                // Keep a second connector in place. Removing the last part
                // would destroy the block and bypass its live update path.
                level.setBlockAndUpdate(pos.south(), Blocks.CHEST.defaultBlockState());
                add.invoke(tile, Direction.SOUTH, module.getField("ITEM_TRANSPORTER").get(null));
                remove.invoke(tile, Direction.EAST, false);
                add.invoke(tile, Direction.EAST, module.getField("FLUID_TRANSPORTER").get(null));
            } else {
                remove.invoke(tile, Direction.SOUTH, false);
                level.setBlockAndUpdate(pos.south(), Blocks.AIR.defaultBlockState());
            }
            if (!partsChanged(level, pos, replace)) throw new IllegalStateException("Server connector change failed");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot update live connector", failure);
        }
    }

    public static boolean partsChanged(Level level, BlockPos pos, boolean extra) {
        var parts = attachments(level, pos, "transporter-item");
        return parts.size() == (extra ? 2 : 1) && correctPart(parts.get(Direction.EAST), "transporter-fluid")
                && (!extra || correctPart(parts.get(Direction.SOUTH), "transporter-item"));
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos, String name) {
        var part = attachments(mc.level, pos, name).values().iterator().next();
        var shape = (VoxelShape) read(part, conveyor(name) ? "getBoundingBox" : "getBorderBoundingBox");
        var center = conveyor(name) ? null : (VoxelShape) read(part, "getCenterBoundingBox");
        var from = mc.player.getEyePosition();
        for (var box : shape.toAabbs()) {
            var point = Vec3.atLowerCornerOf(pos).add(box.getCenter());
            var hit = mc.level.clip(new ClipContext(from, point, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() != HitResult.Type.BLOCK || !pos.equals(hit.getBlockPos())) continue;
            if (center == null || center.clip(from, point, pos) == null) return hit;
        }
        throw new IllegalStateException("No unobstructed view of " + name);
    }
}
