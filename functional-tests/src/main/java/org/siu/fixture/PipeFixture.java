package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A connected, upgraded extractor. The opening click targets the arm, not the junction. */
public final class PipeFixture {
    private static final Direction SIDE = Direction.SOUTH;

    private PipeFixture() {}

    public static void place(Level level, BlockPos pos, Block pipe, Item upgrade) {
        try {
            // The previous case owns an upgrade. Breaking the pipe first would
            // drop that upgrade into the next case's otherwise empty hotbar.
            var old = level.getBlockEntity(pos);
            if (old != null && old.getClass().getName().startsWith("de.maxhenkel.pipez.")) {
                old.getClass().getMethod("setUpgradeItem", Direction.class, ItemStack.class)
                        .invoke(old, SIDE, ItemStack.EMPTY);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos.south(), Blocks.BARREL.defaultBlockState(), 3);
            connect(level, pos, pipe, SIDE);
            var tile = level.getBlockEntity(pos);
            tile.getClass().getMethod("setUpgradeItem", Direction.class, ItemStack.class)
                    .invoke(tile, SIDE, new ItemStack(upgrade));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare the extracting arm", e);
        }
    }

    static void connect(Level level, BlockPos pos, Block pipe, Direction input, Direction... outputs)
            throws ReflectiveOperationException {
        var property = pipe.getClass().getMethod("getProperty", Direction.class);
        var state = pipe.defaultBlockState().setValue((BooleanProperty) property.invoke(pipe, input), true);
        for (var output : outputs) state = state.setValue((BooleanProperty) property.invoke(pipe, output), true);
        level.setBlock(pos, state, 3);
        pipe.getClass().getMethod("setExtracting", Level.class, BlockPos.class, Direction.class, boolean.class)
                .invoke(pipe, level, pos, input, true);
    }

    public static String attachment(String label) {
        return "moderndynamics:" + label.substring(label.lastIndexOf('-') + 1);
    }

    public static void prepareIo(net.minecraft.server.level.ServerPlayer player, Level level,
                                 BlockPos pos, Block pipe, Item attachment, String name) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.south(), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(pos, pipe.defaultBlockState(), 3);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(attachment));
        if (name.equals(EXTRACTOR)) {
            player.getInventory().setItem(9, new ItemStack(Items.HOPPER));
            player.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 13));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static final String EXTRACTOR = "pipe-md-item-extractor";

    public static boolean upgraded(AbstractContainerMenu menu) {
        return menu.getSlot(36).getItem().is(Items.HOPPER)
                && menu.getSlot(44).isActive() && !menu.getSlot(45).isActive();
    }

    public static boolean sampled(AbstractContainerMenu menu) {
        return menu.getSlot(40).getItem().is(Items.DIAMOND);
    }

    /** Report native hit ownership as well as animation progress on the affected client. */
    public static void traceTab(Object owner, String version, String stage) {
        if (!version.equals("26.3")) return;
        var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) owner;
        var rect = (net.minecraft.client.renderer.Rect2i) read(screen, "redstoneTabRect");
        int x = rect.getX();
        int y = rect.getY();
        System.out.printf("MD tab %s open=%s phase=%s rect=%s,%s %sx%s toggle=%s signal=%s%n",
                stage, read(screen, "redstoneTabOpen"), read(screen, "redstoneTabCurrentOpen"),
                x, y, rect.getWidth(), rect.getHeight(),
                screen.getChildAt(x + 11, y + 11).map(w -> w.getClass().getName()).orElse("none"),
                screen.getChildAt(x + 76, y + 30).map(w -> w.getClass().getName()).orElse("none"));
    }

    private static Object read(Object screen, String name) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(screen);
            } catch (NoSuchFieldException inherited) {
                // The three attachment types share their base class.
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(name, error);
            }
        }
        throw new IllegalStateException("Absent tab field " + name);
    }

    public static boolean high(AbstractContainerMenu menu) {
        try {
            var mode = (Enum<?>) menu.getClass().getMethod("getRedstoneMode").invoke(menu);
            return mode.name().equals("REQUIRES_HIGH");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing extractor redstone mode", e);
        }
    }

    public static boolean extracted(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(10);
        return sampled(menu) && high(menu) && upgraded(menu)
                && menu.getCarried().isEmpty() && player.getInventory().getItem(9).isEmpty()
                && stack.is(Items.DIAMOND) && stack.getCount() == 13;
    }

    public static void mount(net.minecraft.client.Minecraft mc, BlockPos pos) {
        // Ordinary right-click on the pipe core, then aim for the installed arm.
        mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, 0.18), SIDE, pos, false));
    }

    public static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, 0.40), Direction.UP, pos, false);
    }

    public static final String ITEM = "minecraft:stone";

    public static boolean classic(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1");
    }

    public static net.minecraft.client.gui.components.EditBox itemField(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("item");
            field.setAccessible(true);
            return (net.minecraft.client.gui.components.EditBox) field.get(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing item field", e);
        }
    }

    public static void quickStock(net.minecraft.server.level.ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        player.containerMenu.broadcastFullState();
    }

    public static boolean quickSaved(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(9);
        return stack.is(Items.DIAMOND) && stack.getCount() == 3 && player.getInventory().countItem(Items.DIAMOND) == 3
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && saved(menu, ITEM, "minecraft:diamond");
    }

    public static boolean saved(AbstractContainerMenu menu, String... expected) {
        try {
            var pipe = menu.getClass().getMethod("getPipe").invoke(menu);
            var types = (Object[]) pipe.getClass().getMethod("getPipeTypes").invoke(pipe);
            var method = pipe.getClass().getMethod("getFilters", Direction.class, types.getClass().getComponentType());
            var filters = (List<?>) method.invoke(pipe, SIDE, types[0]);
            if (filters.size() != expected.length) return false;
            var name = Class.forName("de.maxhenkel.pipez.corelib.tag.Tag").getMethod("getName");
            for (int i = 0; i < filters.size(); i++) {
                var row = filters.get(i);
                var tag = row.getClass().getMethod("getTag").invoke(row);
                if (!expected[i].equals(name.invoke(tag).toString())) return false;
            }
            return menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the server-side item pipe filter", failure);
        }
    }

    public static Button button(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            var button = (Button) field.get(screen);
            if (button == null || !button.active || !button.visible) throw new IllegalStateException("Unavailable " + name);
            return button;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing " + name, e);
        }
    }
}
