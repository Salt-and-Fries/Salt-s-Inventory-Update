package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The unfiltered collector has a client-only widget. The filtered one
 * has a server menu, nine copied items and two extra controls. */
public final class CollectorFixture {
    public static final String BASIC = "itemcollectors:basic_collector";
    public static final String ADVANCED = "itemcollectors:advanced_collector";
    public static final String MENU = "itemcollectors:filter_collector_container";
    public static final String WIDGET = "com.supermartijn642.core.gui.WidgetScreen";
    public static final int FILTER = 8;
    public final boolean advanced;
    public final String label;
    public final String block;
    private State initial;
    private State expected;
    private ItemEntity dirt;
    private ItemEntity stone;

    public CollectorFixture(boolean advanced) {
        this.advanced = advanced;
        this.label = advanced ? "collector-advanced" : "collector-basic";
        this.block = advanced ? ADVANCED : BASIC;
    }

    public void place(ServerPlayer player, Level level, BlockPos pos, Block type) {
        player.getInventory().clearContent();
        if (advanced) player.getInventory().setItem(9, new ItemStack(Items.DIRT, 13));
        player.inventoryMenu.broadcastFullState();
        if (advanced) level.setBlock(pos.below(), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(pos, type.defaultBlockState(), 3);
    }

    public boolean placed(Minecraft mc, BlockPos pos, Block type) {
        return mc.level.getBlockState(pos).is(type) && mc.level.getBlockEntity(pos) != null
                && (!advanced || sample(mc.player.getInventory().getItem(9)));
    }

    public void open(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    public static boolean sample(ItemStack stack) { return stack.is(Items.DIRT) && stack.getCount() == 13; }

    public static boolean filter(AbstractContainerMenu menu, boolean filled) {
        for (int i = 0; i < 9; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == FILTER && filled) {
                if (!stack.is(Items.DIRT) || stack.getCount() != 1) return false;
            } else if (!stack.isEmpty()) return false;
        }
        return true;
    }

    // The default facing is down. Exercise the publisher's own tick against
    // a barrel, with two real drops the nearby test player cannot pick up.
    public void drop(ServerLevel level, BlockPos pos) {
        if (!expected.whitelist || !matches(level, pos)) throw new IllegalStateException("Expected active whitelist");
        dirt = drop(level, pos, new ItemStack(Items.DIRT, 3));
        stone = drop(level, pos, new ItemStack(Items.STONE, 5));
    }

    private static ItemEntity drop(ServerLevel level, BlockPos pos, ItemStack stack) {
        var item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5, stack);
        item.setDeltaMovement(Vec3.ZERO);
        item.setNoGravity(true);
        item.setPickUpDelay(2000);
        if (!level.addFreshEntity(item)) throw new IllegalStateException("Could not place collector sample");
        return item;
    }

    public boolean collected(Level level, BlockPos pos, boolean restored) {
        if (!(level.getBlockEntity(pos.below()) instanceof Container barrel)) return false;
        return dirt.isRemoved() && barrel.countItem(Items.DIRT) == 3
                && barrel.countItem(Items.STONE) == (restored ? 5 : 0)
                && (restored ? stone.isRemoved() : stone.isAlive() && stone.getItem().getCount() == 5);
    }

    public enum Button {
        X(38, 68), Y(81, 68), Z(124, 68), AREA(170, 55), WHITELIST(185, 98), DURABILITY(207, 98);
        public final int x;
        private final int y;
        Button(int x, int y) { this.x = x; this.y = y; }
        public int y(boolean restore) { return restore && y == 68 ? 42 : y; }
        public int left(Minecraft mc) { return (mc.getWindow().getGuiScaledWidth() - 202) / 2 + x; }
        public int top(Minecraft mc, boolean restore) { return (mc.getWindow().getGuiScaledHeight() - 82) / 2 + y(restore); }
    }

    public List<Button> buttons() {
        return advanced ? List.of(Button.values()) : List.of(Button.X, Button.Y, Button.Z, Button.AREA);
    }

    private record State(int x, int y, int z, boolean area, boolean whitelist, boolean durability) {
        static State read(Level level, BlockPos pos) {
            var tile = level.getBlockEntity(pos);
            if (tile == null) throw new IllegalStateException("Missing collector at " + pos);
            try {
                var type = tile.getClass();
                return new State((int) type.getMethod("getRangeX").invoke(tile),
                        (int) type.getMethod("getRangeY").invoke(tile), (int) type.getMethod("getRangeZ").invoke(tile),
                        (boolean) type.getMethod("shouldShowArea").invoke(tile),
                        (boolean) type.getMethod("getFilterWhitelist").invoke(tile),
                        (boolean) type.getMethod("getFilterDurability").invoke(tile));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing collector settings", error);
            }
        }
    }

    public void start(Level level, BlockPos pos) {
        initial = expected = State.read(level, pos);
    }

    public void expect(Button button, boolean restore) {
        int delta = restore ? 1 : -1;
        expected = new State(expected.x + (button == Button.X ? delta : 0),
                expected.y + (button == Button.Y ? delta : 0), expected.z + (button == Button.Z ? delta : 0),
                expected.area ^ button == Button.AREA, expected.whitelist ^ button == Button.WHITELIST,
                expected.durability ^ button == Button.DURABILITY);
    }

    public boolean matches(Level level, BlockPos pos) { return expected.equals(State.read(level, pos)); }

    public boolean confirmed(Level level, BlockPos pos, boolean restore) {
        return matches(level, pos) && initial.equals(expected) == restore;
    }
}
