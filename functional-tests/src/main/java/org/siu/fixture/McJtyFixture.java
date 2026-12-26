package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;

/** Shared station setup and independent state checks for publisher and SIU runs. */
public final class McJtyFixture {
    private McJtyFixture() {}

    /** McJtyLib intercepts focused input before vanilla Screen dispatch. The
     * reference harness calls that handler. The desktop must route it itself. */
    public static void typeReference(Screen screen, String text) {
        var window = read(screen, "getWindow");
        var manager = read(window, "getWindowManager");
        var focus = read(manager == null ? window : manager, "getTextFocus");
        if (focus == null || !focus.getClass().getSimpleName().equals("TextField"))
            throw new IllegalStateException("Missing McJtyLib text focus");
        try {
            var typed = screen.getClass().getMethod("charTypedFromEvent", char.class);
            for (char ch : text.toCharArray()) typed.invoke(screen, ch);
            screen.getClass().getMethod("keyTypedFromEvent", int.class, int.class)
                    .invoke(screen, InputConstants.KEY_RETURN, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing McJtyLib input receiver", failure);
        }
    }

    static Object read(Object owner, String method) {
        try {
            return owner.getClass().getMethod(method).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing McJtyLib reader " + method, failure);
        }
    }

    public static final String[] PROJECTORS = {
            "rf-shield_block1", "rf-shield_block2", "rf-shield_block3", "rf-shield_block4"
    };

    public static final String SHARD = "rftoolsbase:dimensionalshard";

    public static void seedInfuser(Player player, Item shard) {
        player.getInventory().setItem(9, new ItemStack(shard, 9));
        player.inventoryMenu.broadcastFullState();
    }

    public static String infuserState(Player player, AbstractContainerMenu menu, Item shard) {
        return "Infuser " + menu.containerId + " expected " + shard + " slots " + menu.slots.size()
                + " input " + menu.getSlot(0).getItem()
                + " machine " + menu.getSlot(1).getItem() + " inventory " + player.getInventory().countItem(shard)
                + " menu cursor " + menu.getCarried() + " player cursor " + player.inventoryMenu.getCarried();
    }

    public static boolean shards(Player player, AbstractContainerMenu menu, Item shard, boolean loaded) {
        if (menu == player.inventoryMenu || menu.slots.size() != 38 || !menu.getCarried().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty() || menu.getSlot(1).hasItem()) return false;
        var input = menu.getSlot(0).getItem();
        return loaded ? input.is(shard) && input.getCount() == 9 && player.getInventory().countItem(shard) == 0
                : input.isEmpty() && player.getInventory().countItem(shard) == 9;
    }

    public static boolean screen(String label) {
        return label.equals("rf-screen") || label.equals("rf-creative_screen");
    }

    // Keep each tier present at a distinct position until all menus have closed.
    // The standard station is two blocks east of the player in both drivers.
    public static BlockPos position(BlockPos station, String name) {
        return switch (name) {
            case "rf-control-furnace" -> station.north();
            case "rf-shield_block1" -> station.north(2);
            case "rf-shield_block2" -> station.south(2);
            case "rf-shield_block3" -> station.west(2).north(2);
            case "rf-shield_block4" -> station.west(2).south(2);
            default -> station;
        };
    }

    /** Projectors must go through the publisher's placement and component
     * handling. Both clients wait for normal chunk tracking, with no synthetic
     * block update packets to conceal a lost update. */
    public static void place(ServerPlayer player, Level level, BlockPos pos, Block block, String name) {
        if (name.startsWith("rf-shield_block")) {
            var stack = new ItemStack(block.asItem());
            var hand = InteractionHand.MAIN_HAND;
            var before = player.getItemInHand(hand);
            player.setItemInHand(hand, stack);
            try {
                stack.useOn(new UseOnContext(player, hand, new BlockHitResult(
                        Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), Direction.UP, pos.below(), false)));
            } finally {
                player.setItemInHand(hand, before);
            }
        } else {
            level.setBlock(pos, block.defaultBlockState(), 3);
            block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        }
        if (!ready(level, pos, block)) throw new IllegalStateException(
                "Missing server machine " + name + " at " + pos + " state " + level.getBlockState(pos));
    }

    public static boolean ready(Level level, BlockPos pos, Block block) {
        if (level.getBlockState(pos).getBlock() != block) return false;
        var entity = level.getBlockEntity(pos);
        return entity != null && !entity.isRemoved() && entity.getBlockState().getBlock() == block;
    }

    public static boolean breakBlock(net.minecraft.client.Minecraft mc, BlockPos station, String name) {
        var pos = position(station, name);
        if (mc.level.isEmptyBlock(pos) || mc.level.getBlockEntity(pos) == null)
            throw new IllegalStateException("Missing block before break" + describe(mc.level, station, name));
        boolean accepted = mc.gameMode.startDestroyBlock(pos, Direction.UP);
        System.out.println("ATM_PROJECTOR predicted" + describe(mc.level, station, name));
        return accepted;
    }

    public static boolean cleared(Level level, BlockPos station, String name) {
        var pos = position(station, name);
        return level.isEmptyBlock(pos) && level.getBlockEntity(pos) == null;
    }

    public static String describe(Level level, BlockPos station, String step) {
        if (station == null || level == null) return "";
        String name = step.contains("rf-control-furnace") ? "rf-control-furnace" : null;
        for (String projector : PROJECTORS) if (step.contains(projector)) name = projector;
        if (name == null) return "";
        var pos = position(station, name);
        var tile = level.getBlockEntity(pos);
        return ", " + name + " at " + pos + " state " + level.getBlockState(pos)
                + " air " + level.isEmptyBlock(pos) + " entity " + tile
                + (tile == null ? "" : " removed " + tile.isRemoved() + " state " + tile.getBlockState());
    }

    public static void requireCleared(Level level, BlockPos station, String name) {
        System.out.println("ATM_PROJECTOR authoritative" + describe(level, station, name));
        if (!cleared(level, station, name)) {
            var pos = position(station, name);
            throw new IllegalStateException("Server kept " + name + " at " + pos + " state "
                    + level.getBlockState(pos) + " entity " + level.getBlockEntity(pos));
        }
    }

    /** Configure a real linked module through its use-on path, then install it
     * using the tablet's own setter. The resulting item ID depends on the card.
     * Keep the remote station outside ordinary container reach. */
    public static ItemStack linkedTablet(String label, ServerPlayer player, Level level, BlockPos origin,
                                         Function<String, Item> items) {
        boolean scanner = label.endsWith("_scanner");
        boolean redstone = label.endsWith("_redstone");
        var hand = InteractionHand.MAIN_HAND;
        var card = new ItemStack(items.apply(scanner ? "rftoolsstorage:storage_control_module"
                : redstone ? "rftoolsutility:redstone_information" : "rftoolsutility:screen_link"));
        if (!redstone) {
            var station = origin.east(12);
            var block = ((BlockItem) items.apply(scanner ? "rftoolsstorage:storage_scanner"
                    : label.endsWith("_creative") ? "rftoolsutility:creative_screen" : "rftoolsutility:screen")).getBlock();
            place(player, level, station, block, label);
            player.setItemInHand(hand, card);
            card.useOn(new UseOnContext(player, hand, new BlockHitResult(
                    Vec3.atCenterOf(station), Direction.NORTH, station, false)));
        }
        var tablet = items.apply("rftoolsbase:tablet");
        player.setItemInHand(hand, new ItemStack(tablet));
        try {
            tablet.getClass().getMethod("setContainingItem", Player.class, InteractionHand.class, int.class, ItemStack.class)
                    .invoke(null, player, hand, 0, card);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not install " + label, e);
        }
        return player.getItemInHand(hand);
    }

    public static void verifyAxes(java.nio.file.Path path, int guiWidth, double x, double y) {
        try {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = (double) image.getWidth() / guiWidth;
            int axes = 0;
            for (int row = (int) ((y - 40) * scale); row < (y + 40) * scale; row++) {
                for (int col = (int) ((x - 55) * scale); col < (x + 55) * scale; col++) {
                    int rgb = image.getRGB(col, row);
                    int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (r > 120 && g < 64 && b < 64) axes |= 1;
                    if (g > 120 && r < 64 && b < 64) axes |= 2;
                    if (b > 120 && r < 64 && g < 64) axes |= 4;
                    if (axes == 7) return;
                }
            }
            throw new IllegalStateException("Scanner projection missing RGB axes, visible mask " + axes);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read scanner preview", e);
        }
    }

    public static boolean pauses(Level level, BlockPos pos, String minecraft) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) throw new IllegalStateException("Missing timer at " + pos);
        try {
            if (minecraft.equals("1.20.1")) {
                var field = tile.getClass().getDeclaredField("redstonePauses");
                field.setAccessible(true);
                return field.getBoolean(tile);
            }
            return (boolean) tile.getClass().getMethod("isRedstonePauses").invoke(tile);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read timer state", failure);
        }
    }
}
