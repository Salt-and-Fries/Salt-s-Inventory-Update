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
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Create Fly passes null to vanilla and stores its menu types in a separate registry. */
public final class FlyMenu {
    private FlyMenu() {}

    /** Hang the blueprint with its item before clicking the entity's central section. */
    public static void blueprint(ServerLevel level, BlockPos pos, ServerPlayer player, Item item) {
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
    }

    public static void hang(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static Entity hanging(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(1.0),
                e -> e.getClass().getName().equals("com.zurrtum.create.content.equipment.blueprint.BlueprintEntity"))
                .stream().findFirst().orElse(null);
    }

    public static void edit(Minecraft mc, BlockPos pos, String version) {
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
            throw new IllegalStateException("Cannot inspect Create Fly keeper", failure);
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
