package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Keep both halves unpowered and unblocked. Opening still goes through block interaction. */
public final class FramingFixture {
    private FramingFixture() {}

    public record Action(String name, int x, int y, String field, int expected) {
        public boolean applied(net.minecraft.world.inventory.AbstractContainerMenu menu) {
            try {
                if (field.equals("encoder"))
                    return (boolean) menu.getClass().getMethod("isInEncoderMode").invoke(menu) == (expected != 0);
                if (field.equals("selected"))
                    return (int) menu.getClass().getMethod("getSelectedRecipeIndex").invoke(menu) == expected;
                return menu.getClass().getField(field).getInt(menu) == expected;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing control state for " + name, failure);
            }
        }
    }

    public static java.util.List<Action> actions(String label) {
        return switch (label) {
            case "fb-saw" -> java.util.List.of(
                    new Action("fb-pick", 75, 31, "selected", 1),
                    new Action("fb-back", 57, 31, "selected", 0));
            case "fb-encoder" -> java.util.List.of(
                    new Action("fb-pattern", -14, 46, "encoder", 1),
                    new Action("fb-craft", -14, 18, "encoder", 0));
            case "tf-uncraft" -> java.util.List.of(
                    new Action("tf-disassemble-next", 47, 26, "unrecipeInCycle", 1),
                    new Action("tf-disassemble-prev", 47, 59, "unrecipeInCycle", 0),
                    new Action("tf-part-next", 31, 59, "ingredientsInCycle", 1),
                    new Action("tf-part-prev", 31, 66, "ingredientsInCycle", 0),
                    new Action("tf-assemble-next", 128, 26, "recipeInCycle", 1),
                    new Action("tf-assemble-prev", 128, 59, "recipeInCycle", 0));
            default -> java.util.List.of();
        };
    }

    public static void doubleChest(Level level, BlockPos pos, Block chest) {
        var north = chest.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlock(pos, north.setValue(BlockStateProperties.CHEST_TYPE, ChestType.LEFT), 2);
        level.setBlock(pos.east(), north.setValue(BlockStateProperties.CHEST_TYPE, ChestType.RIGHT), 3);
    }
}
