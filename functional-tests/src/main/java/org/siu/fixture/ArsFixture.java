package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Item use casts the selected spell. Open the binder through its actual Ars book-key callback. */
public final class ArsFixture {
    private static final String BINDER = "not_enough_glyphs:spell_binder";
    private static final String CURIO = "ars_elemental:curio_bag";
    private static final String CASTER = "ars_elemental:caster_bag";

    private ArsFixture() {}

    public static String menu(String item) {
        return switch (item) {
            case BINDER -> "not_enough_glyphs:spell_holder";
            case CASTER -> "ars_elemental:caster_holder";
            case CURIO -> "ars_elemental:curio_holder";
            default -> throw new IllegalArgumentException(item);
        };
    }

    public static String insert(String item) {
        return switch (item) {
            case BINDER -> "ars_nouveau:spell_parchment";
            case CASTER -> "ars_nouveau:enchanters_shield";
            case CURIO -> "ars_nouveau:dominion_wand";
            default -> throw new IllegalArgumentException(item);
        };
    }

    /** A real Bookwyrm, connected using the same endpoint as a Dominion Wand. */
    public static void connect(ServerPlayer player, Level level, BlockPos pos) {
        var barrel = pos.below();
        level.setBlock(barrel, Blocks.BARREL.defaultBlockState(), 3);
        var storage = (Container) level.getBlockEntity(barrel);
        storage.setItem(0, new ItemStack(Items.AMETHYST_SHARD, 7));
        storage.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        storage.setChanged();
        var tile = level.getBlockEntity(pos);
        try {
            tile.getClass().getMethod("addBookwyrm").invoke(tile);
            tile.getClass().getMethod("onFinishedConnectionLast", BlockPos.class, Direction.class,
                    LivingEntity.class, Player.class).invoke(tile, barrel, Direction.UP, null, player);
            tile.getClass().getMethod("updateItems").invoke(tile);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot connect storage to the lectern", error);
        }
    }

    public static boolean catalog(AbstractContainerMenu menu, int expected) {
        try {
            return ((List<?>) menu.getClass().getField("itemList").get(menu)).size() == expected;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing terminal listing", error);
        }
    }

    public static boolean stored(Level level, BlockPos pos, int count, boolean expanded) {
        var storage = (Container) level.getBlockEntity(pos.below());
        if (storage.countItem(Items.AMETHYST_SHARD) != count || storage.countItem(Items.IRON_INGOT) != 3) return false;
        var tile = level.getBlockEntity(pos);
        try {
            var settings = tile.getClass().getField("sortSettings").get(tile);
            if (settings.getClass().isRecord())
                return (boolean) settings.getClass().getMethod("expanded").invoke(settings) == expanded;
            return settings.getClass().getField("expanded").getBoolean(settings) == expanded;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing terminal sort settings", error);
        }
    }

    public static void open(Minecraft mc, String item) {
        if (!BINDER.equals(item)) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        try {
            stack.getItem().getClass().getMethod("onOpenBookMenuKeyPressed", ItemStack.class, Player.class)
                .invoke(stack.getItem(), stack, mc.player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open the spell binder", failure);
        }
    }
}
