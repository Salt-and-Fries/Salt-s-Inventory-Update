package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/** Enchantment Industry replaces an ordinary drain when a grindstone is applied. */
public record FlyGoggles(Block drain, Block combined, Item wheel, Item goggles) {
    public static FlyGoggles resolve(Function<String, Block> block, Function<String, Item> item) {
        return new FlyGoggles(block.apply("create:item_drain"), block.apply("create_enchantment_industry:grindstone_drain"),
                item.apply("create_enchantment_industry:mechanical_grindstone"), item.apply("create:goggles"));
    }

    public void prepare(ServerLevel level, ServerPlayer player, BlockPos pos) {
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        level.setBlockAndUpdate(pos, drain.defaultBlockState());
        give(player, wheel);
    }

    public static void give(ServerPlayer player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Minecraft mc, BlockPos pos) {
        HostedInput.aim(mc, Vec3.atCenterOf(pos));
        return mc.level.getBlockState(pos).is(drain) && mc.player.getMainHandItem().is(wheel);
    }

    public static void install(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public boolean installed(Level level, Player player, BlockPos pos, boolean wearing) {
        var head = player.getItemBySlot(EquipmentSlot.HEAD);
        return level.getBlockState(pos).is(combined) && player.getMainHandItem().isEmpty()
                && (wearing ? head.is(goggles) && head.getCount() == 1 : head.isEmpty());
    }

    public static boolean visible(BlockPos pos) {
        try {
            var overlay = Class.forName("com.zurrtum.create.client.content.equipment.goggles.GoggleOverlayRenderer");
            var target = overlay.getField("lastHovered").get(null);
            int ticks = overlay.getField("hoverTicks").getInt(null);
            return pos.equals(target) && ticks > 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Create goggles overlay", failure);
        }
    }

    public static void lookAway(Minecraft mc) {
        HostedInput.aim(mc, mc.player.getEyePosition().add(0, 2, 1));
    }
}
