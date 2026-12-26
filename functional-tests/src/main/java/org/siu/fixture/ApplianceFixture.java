package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Unconnected appliances let us test real power switches without consuming the reserved samples. */
public enum ApplianceFixture {
    GENERATOR("electricity_generator", 1),
    FREEZER("freezer", 2),
    MICROWAVE("microwave", 2),
    STOVE("stove", 6),
    RECYCLER("recycle_bin", 3);

    public final String label;
    public final String menu;
    public final String block;
    public final int slots;

    ApplianceFixture(String kind, int slots) {
        label = "appliance-" + kind;
        menu = "refurbished_furniture:" + kind;
        block = "refurbished_furniture:" + (kind.equals("recycle_bin") ? "" : "light_") + kind;
        this.slots = slots;
    }

    public static ApplianceFixture find(String id) {
        for (var fixture : values()) if (fixture.block.equals(id)) return fixture;
        throw new IllegalArgumentException("Unknown appliance " + id);
    }

    public boolean recipes() { return this == STOVE || this == FREEZER || this == MICROWAVE; }

    public boolean fabricScreen(net.minecraft.client.gui.screens.Screen screen) {
        var name = switch (this) {
            case FREEZER -> "FabricFreezerScreen";
            case MICROWAVE -> "FabricMicrowaveScreen";
            case STOVE -> "FabricStoveScreen";
            default -> throw new IllegalArgumentException("No Fabric recipe screen for " + this);
        };
        return screen.getClass().getName().equals("com.mrcrayfish.furniture.refurbished.client.screen." + name)
            && screen.children().stream().noneMatch(child ->
                child instanceof net.minecraft.client.gui.screens.recipebook.RecipeBookComponent);
    }

    public int buttonX() { return this == STOVE ? 17 : 24; }

    public void place(ServerPlayer player, Level level, BlockPos pos, Block appliance) {
        // Replacing an inventory block drops its contents into the next fixture's hotbar.
        if (level.getBlockEntity(pos) instanceof Container previous) previous.clearContent();
        var state = appliance.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        level.setBlock(pos, state, 3);
        appliance.setPlacedBy(level, pos, state, player, new ItemStack(appliance.asItem()));
        var entity = level.getBlockEntity(pos);
        if (!(entity instanceof Container contents)) throw new IllegalStateException("Missing " + block);
        if (this != GENERATOR) contents.setItem(0, new ItemStack(Items.BEEF, 7));
        if (this == RECYCLER) {
            try {
                var count = entity.getClass().getDeclaredField("recycled");
                count.setAccessible(true);
                count.setInt(entity, 512);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot seed recycling progress", error);
            }
        }
        entity.setChanged();
    }

    public static int openers(Level level, BlockPos pos) {
        var entity = level.getBlockEntity(pos);
        try {
            var owner = Class.forName("com.mrcrayfish.furniture.refurbished.blockentity.BasicLootBlockEntity");
            var tracker = owner.getDeclaredField("tracker");
            tracker.setAccessible(true);
            return (int) tracker.getType().getMethod("getOpenerCount").invoke(tracker.get(entity));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read appliance openers", error);
        }
    }

    private static Object read(AbstractContainerMenu menu, String name) {
        try {
            return menu.getClass().getMethod(name).invoke(menu);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing appliance state " + name, error);
        }
    }

    public static boolean enabled(AbstractContainerMenu menu) { return (boolean) read(menu, "isEnabled"); }
    public static int recycled(AbstractContainerMenu menu) { return (int) read(menu, "getRecycledCount"); }

    public boolean balanced(AbstractContainerMenu menu, ItemStack cursor, boolean held) {
        if (menu.slots.size() != slots + 36) return false;
        for (int i = 1; i < menu.slots.size(); i++) if (menu.getSlot(i).getItem().is(Items.BEEF)) return false;
        var input = menu.getSlot(0).getItem();
        if (this == GENERATOR) return cursor.isEmpty() && input.isEmpty();
        var sample = held ? cursor : input;
        return sample.is(Items.BEEF) && sample.getCount() == 7 && (held ? input : cursor).isEmpty();
    }
}
