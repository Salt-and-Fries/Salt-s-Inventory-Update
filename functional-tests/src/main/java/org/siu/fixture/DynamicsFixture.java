package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Original screen coordinates. Native controls, not packet injection, change the menu. */
public record DynamicsFixture(String label, int x, int y, boolean programmer) {
    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label,
                             Block block, Function<String, Item> items) {
        level.removeBlock(pos, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        String itemId = label.substring("idnet-".length()).replace('-', ':');
        if (itemId.endsWith(":scripting_drive")) return;
        // Mount exactly one peripheral through its real item placement handler.
        // The cable itself opens nothing. The client must raycast the west face.
        var part = new ItemStack(items.apply(itemId));
        player.setItemInHand(InteractionHand.MAIN_HAND, part);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(-0.2, 0, 0), Direction.WEST, pos, false);
        try {
            if (!part.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction())
                throw new IllegalStateException("Cannot mount " + itemId);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.inventoryMenu.broadcastFullState();
        }
    }

    public static List<DynamicsFixture> actions(String menu) {
        return switch (menu) {
            case "id-delay" -> List.of(new DynamicsFixture("id-interval", 105, 104, false),
                    new DynamicsFixture("id-capacity", 105, 128, false));
            case "id-logic_programmer", "id-portable_logic_programmer" ->
                    List.of(new DynamicsFixture(menu + "-item", 45, 26, true));
            default -> List.of();
        };
    }

    public boolean matches(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            if (programmer) {
                var selected = type.getMethod("getActiveElement").invoke(menu);
                if (selected == null) return false;
                var expected = Class.forName("org.cyclops.integrateddynamics.core.evaluate.variable.ValueTypes")
                        .getField("OBJECT_ITEMSTACK").get(null);
                return selected.getClass().getMethod("getValueType").invoke(selected) == expected;
            }
            return Integer.valueOf(2).equals(type.getMethod("getLastUpdateValue").invoke(menu))
                    && Integer.valueOf(label.equals("id-capacity") ? 6 : 5)
                    .equals(type.getMethod("getLastCapacityValue").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Integrated Dynamics control " + label, failure);
        }
    }
}
