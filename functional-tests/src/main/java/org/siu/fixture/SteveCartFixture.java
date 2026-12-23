package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;

/** Use the publisher's module loading and entity spawn logic. The player
 * interacts at the cart as in ordinary gameplay, with no menu injection. */
public final class SteveCartFixture {
    private SteveCartFixture() {}

    public static final String CART = "sc-minecart";
    public static final String MENU = "stevescarts:minecart";

    public static boolean grouped(Object cargoMenu) {
        try {
            return (int) cargoMenu.getClass().getMethod("getLayoutType").invoke(cargoMenu) == 1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect cargo manager layout", error);
        }
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, Block block) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    public static int vehicle(ServerPlayer player, Level level, BlockPos pos) {
        place(player, level, pos, Blocks.RAIL);
        var modules = new ListTag();
        for (var id : new String[] { "reinforced_hull", "coal_engine", "side_chests", "internal_sctank" }) {
            var part = new CompoundTag();
            part.putString(Integer.toString(modules.size()), "stevescarts:" + id);
            modules.add(part);
        }
        var data = new CompoundTag();
        data.put("modules", modules);
        try {
            var type = Class.forName("vswe.stevescarts.entities.EntityMinecartModular");
            var entity = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class,
                    CompoundTag.class, Component.class).newInstance(level, pos.getX() + 0.5, pos.getY() + 0.0625,
                    pos.getZ() + 0.5, data, Component.literal("Ore Shuttle"));
            var loaded = (java.util.List<?>) type.getMethod("getModules").invoke(entity);
            if (loaded.size() != modules.size() || !level.addFreshEntity(entity))
                throw new IllegalStateException("Cannot spawn populated cart " + loaded);
            return entity.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot load modular cart", error);
        }
    }

    public static void use(Minecraft mc, Entity entity) {
        try {
            mc.gameMode.getClass().getMethod("interactAt", Player.class, Entity.class, EntityHitResult.class,
                    InteractionHand.class).invoke(mc.gameMode, mc.player, entity, new EntityHitResult(entity), InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot interact with modular cart", error);
        }
    }
}
