package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class GadgetFixture {
    private GadgetFixture() {}

    public static final String TEMPLATE = "gadget-template";
    public static final String TABLE = "gadget-table";
    public static final String COPY = "buildinggadgets2:gadget_copy_paste";
    public static final String LASER = "mininggadgets:mininggadget";
    public static final String CARD = "mininggadgets:upgrade_magnet";
    public static final String FILTER = "mining-filter";
    public static final String FILTER_MENU = "mininggadgets:filter_container";
    public static final String EDIT = "siuDemo";
    private static final String PACKAGE = "com.direwolf20.mininggadgets.";

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name,
                             Function<String, Item> items) {
        player.getInventory().clearContent();
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        player.getInventory().setItem(9, new ItemStack(items.apply(name.equals(TABLE) ? LASER : COPY)));
        if (name.equals(TABLE)) player.getInventory().setItem(10, new ItemStack(items.apply(CARD)));
        player.inventoryMenu.broadcastFullState();
    }

    public static ItemStack filter(ServerPlayer player, ItemStack laser, Function<String, Item> items) {
        try {
            var card = Class.forName(PACKAGE + "common.items.UpgradeCard");
            var method = Class.forName(PACKAGE + "common.items.MiningGadget").getMethod("applyUpgrade", ItemStack.class, card);
            var applied = method.invoke(null, laser, items.apply("mininggadgets:upgrade_void_junk"));
            player.getInventory().setItem(9, new ItemStack(net.minecraft.world.item.Items.COAL, 3));
            return applied instanceof ItemStack updated ? updated : laser;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Preparing installed Void Junk upgrade", failure);
        }
    }

    public static boolean settings(Object screen) {
        return screen != null && screen.getClass().getName().equals(PACKAGE + "client.screens.MiningSettingScreen");
    }

    public static void edit(Object owner, String version) {
        var screen = (net.minecraft.client.gui.screens.Screen) owner;
        String label = net.minecraft.network.chat.Component.translatable("mininggadgets.tooltip.screen.edit_filters").getString();
        var edit = screen.children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                .map(net.minecraft.client.gui.components.Button.class::cast)
                .filter(button -> button.getMessage().getString().equals(label)).findFirst().orElseThrow();
        HostedInput.shiftClick(screen, version, edit.getX() + 9, edit.getY() + 9);
    }

    public static boolean filterState(AbstractContainerMenu menu, boolean set) {
        if (menu.slots.size() != 63) return false;
        var stack = menu.getSlot(36).getItem();
        return set ? stack.is(net.minecraft.world.item.Items.COAL) && stack.getCount() == 1 : stack.isEmpty();
    }

    public static boolean typed(Object screen) {
        return ((net.minecraft.client.gui.components.EditBox) field(screen, "nameField")).getValue().equals(EDIT);
    }

    public static boolean saved(AbstractContainerMenu menu) {
        try {
            var gadget = Class.forName("com.direwolf20.buildinggadgets2.util.GadgetNBT");
            return EDIT.equals(gadget.getMethod("getTemplateName", ItemStack.class).invoke(null, menu.getSlot(0).getItem()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Reading gadget template", failure);
        }
    }

    public static boolean materials(Object screen) {
        return (boolean) field(screen, "showMaterialList");
    }

    public static boolean hover(Object screen) {
        return field(field(screen, "scrollingUpgrades"), "upgrade") != null;
    }

    public static boolean upgraded(AbstractContainerMenu menu, boolean installed) {
        return menu.getSlot(0).hasItem() && ((List<?>) field(menu, "upgradesCache")).size() == (installed ? 1 : 0);
    }

    public static boolean retrieved(AbstractContainerMenu menu, ServerPlayer player, Item card) {
        return upgraded(menu, false) && player.getInventory().countItem(card) == 1;
    }

    private static Object field(Object object, String name) {
        try {
            var field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(object);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(name, error);
        }
    }
}
