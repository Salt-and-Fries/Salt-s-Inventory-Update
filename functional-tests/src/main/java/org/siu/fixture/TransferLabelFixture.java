package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Place each decal on a different west face. The opener raycasts the server
 * player's view and checks for a second label or accessor in hand. */
public final class TransferLabelFixture {
    public static final List<String> ROUTES = List.of("tl-itemstack-insert", "tl-itemstack-extract",
            "tl-fluidstack-insert", "tl-fluidstack-extract");
    public static final String MENU = "transfer_labels:label_addon_container";

    private TransferLabelFixture() {}

    public static String item(String name) {
        return "transfer_labels:" + name.substring(3).replace('-', '_') + "_transfer_label";
    }

    public static BlockPos position(BlockPos origin, String name) {
        int index = ROUTES.indexOf(name);
        return origin.offset(0, index / 2, index % 2);
    }

    public static BlockHitResult hit(BlockPos origin, String name) {
        var pos = position(origin, name);
        return new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false);
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos origin, String name, Item item) {
        level.setBlock(position(origin, name), Blocks.STONE.defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, 2));
        player.inventoryMenu.broadcastFullState();
    }

    public static void attach(Minecraft mc, BlockPos origin, String name) {
        var face = hit(origin, name);
        HostedInput.aim(mc, face.getLocation());
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, face);
    }

    public static boolean opened(AbstractContainerMenu menu, Item label) {
        try {
            var provider = menu.getClass().getMethod("getProvider").invoke(menu);
            var stack = (ItemStack) provider.getClass().getMethod("getLabel").invoke(provider);
            return stack.is(label) && stack.getCount() == 1 && menu.slots.size() == 38;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the opened Transfer Label", failure);
        }
    }
}
