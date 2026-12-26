package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Common world routes for Create and Create Fly. Only Fly uses a separate menu registry. */
public final class FlyMenu {
    private FlyMenu() {}

    public static boolean mounted(String label) {
        return label.equals("fly-blueprint") || label.equals("fly-gauge");
    }

    private static Vec3 gaugeCenter(BlockPos pos) {
        return Vec3.atLowerCornerOf(pos).add(0.25, 0.125, 0.25);
    }

    /** Hang the blueprint with its item before clicking the entity's central section. */
    public static void prepare(ServerLevel level, BlockPos pos, ServerPlayer player, Item item, String label) {
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        ItemStack stack = new ItemStack(item);
        if (label.equals("fly-gauge")) {
            // Gauge placement requires the network component normally copied from a packager link.
            try {
                item.getClass().getMethod("assignFrequency", ItemStack.class, Player.class, java.util.UUID.class)
                        .invoke(null, stack, player, java.util.UUID.randomUUID());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot tune factory gauge", failure);
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        } else {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean aimed(Minecraft mc, BlockPos pos, String label) {
        if (label.equals("fly-gauge")) {
            HostedInput.aim(mc, gaugeCenter(pos));
            return mc.level.isEmptyBlock(pos) && mc.level.getBlockState(pos.below()).is(Blocks.STONE);
        }
        return mc.level.getBlockState(pos).is(Blocks.STONE);
    }

    public static void place(Minecraft mc, BlockPos pos, String label) {
        var hit = label.equals("fly-gauge")
                ? new BlockHitResult(gaugeCenter(pos).add(0, -0.125, 0), Direction.UP, pos.below(), false)
                : HostedInput.hit(mc, pos);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public static boolean placed(Minecraft mc, BlockPos pos, String label) {
        if (!label.equals("fly-gauge")) return hanging(mc.level, pos) != null;
        var target = activeGauge(mc.level, pos);
        if (target == null) return false;
        HostedInput.aim(mc, target);
        return true;
    }

    private static Vec3 activeGauge(Level level, BlockPos pos) {
        // Create chooses the occupied quarter from the server player's raycast,
        // which can differ from the hand's placement hit. Wait for its actual
        // panel and resolve the four floor positions using Create's rotation.
        var gauge = level.getBlockEntity(pos);
        if (gauge == null || !matches(gauge, "logistics.factoryBoard.FactoryPanelBlockEntity")) return null;
        try {
            var panels = (java.util.Map<?, ?>) gauge.getClass().getField("panels").get(gauge);
            var state = level.getBlockState(pos);
            var select = state.getBlock().getClass().getMethod("getTargetedSlot", BlockPos.class, BlockState.class, Vec3.class);
            var center = gaugeCenter(pos);
            for (int quarter = 0; quarter < 4; quarter++) {
                var point = center.add((quarter & 1) * .5, 0, (quarter >> 1) * .5);
                var panel = panels.get(select.invoke(null, pos, state, point));
                if (panel != null && (boolean) panel.getClass().getMethod("isActive").invoke(panel)) return point;
            }
            return null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the occupied factory gauge quarter", failure);
        }
    }

    private static boolean matches(Object target, String type) {
        String name = target.getClass().getName();
        return name.equals("com.zurrtum.create.content." + type) || name.equals("com.simibubi.create.content." + type);
    }

    private static Entity hanging(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(1.0),
                e -> matches(e, "equipment.blueprint.BlueprintEntity"))
                .stream().findFirst().orElse(null);
    }

    public static void edit(Minecraft mc, BlockPos pos, String label, String version) {
        if (label.equals("fly-gauge")) {
            var target = java.util.Objects.requireNonNull(activeGauge(mc.level, pos), "Factory gauge vanished before use");
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(target, Direction.UP, pos, false));
            return;
        }
        Entity entity = java.util.Objects.requireNonNull(hanging(mc.level, pos));
        var hit = new EntityHitResult(entity, entity.getBoundingBox().getCenter());
        try {
            mc.gameMode.getClass().getMethod(version.startsWith("26.") ? "interact" : "interactAt",
                    Player.class, Entity.class, EntityHitResult.class, InteractionHand.class)
                    .invoke(mc.gameMode, mc.player, entity, hit, InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click blueprint section", failure);
        }
    }

    /** The stock ticker edits categories. Clicking its adjacent keeper opens the order board. */
    public static void keeper(ServerLevel level, BlockPos target, ServerPlayer player, String id,
                              Function<String, Block> lookup) {
        boolean request = id.equals("create:blaze_burner");
        if (!request && !id.equals("create:stock_ticker")) return;
        var burner = lookup.apply("create:blaze_burner");
        var ticker = lookup.apply("create:stock_ticker");
        var board = request ? target.east() : target;
        var keeper = request ? target : target.east();
        if (request) {
            level.setBlockAndUpdate(board, ticker.defaultBlockState());
            ticker.setPlacedBy(level, board, level.getBlockState(board), player, new ItemStack(ticker.asItem()));
        }
        level.setBlockAndUpdate(keeper, smouldering(burner.defaultBlockState(),
                burner.getStateDefinition().getProperty("blaze")));
    }

    private static <T extends Comparable<T>> BlockState smouldering(BlockState state, Property<T> heat) {
        return state.setValue(heat, heat.getValue("smouldering").orElseThrow());
    }

    public static boolean ready(Level level, BlockPos burner) {
        var entity = level.getBlockEntity(burner);
        if (entity == null) return false;
        try {
            return entity.getClass().getField("stockKeeper").getBoolean(entity);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Create keeper", failure);
        }
    }

    @SuppressWarnings("unchecked")
    public static String key(AbstractContainerMenu menu) {
        try {
            Object type = Class.forName("com.zurrtum.create.foundation.gui.menu.MenuBase")
                    .getMethod("getMenuType").invoke(menu);
            var registry = (Registry<Object>) Class.forName("com.zurrtum.create.api.registry.CreateRegistries")
                    .getField("MENU_TYPE").get(null);
            return java.util.Objects.requireNonNull(registry.getKey(type), "Unregistered Create Fly menu").toString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read publisher menu registry", failure);
        }
    }
}
