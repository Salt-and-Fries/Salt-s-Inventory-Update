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
        var tool = new ItemStack(items.apply(name.equals(TABLE) ? LASER : COPY));
        var supply = new ItemStack(items.apply(name.equals(TABLE) ? CARD : "buildinggadgets2:template"));
        if (name.equals(TEMPLATE)) {
            var secondTemplate = new ItemStack(supply.getItem());
            var secondGadget = new ItemStack(tool.getItem());
            sample((net.minecraft.server.level.ServerLevel) level, tool, Blocks.STONE, Blocks.OAK_PLANKS,
                    supply, secondTemplate, secondGadget);
            player.getInventory().setItem(11, secondTemplate);
            player.getInventory().setItem(12, secondGadget);
        }
        player.getInventory().setItem(9, tool);
        player.getInventory().setItem(10, supply);
        player.inventoryMenu.broadcastFullState();
    }

    private static final String BUILDING = "com.direwolf20.buildinggadgets2.";

    public static void neighbor(net.minecraft.server.level.ServerLevel level, ServerPlayer player) {
        var template = new ItemStack(player.getInventory().getItem(10).getItem());
        sample(level, template, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK);
        player.getInventory().setItem(13, template);
        player.inventoryMenu.broadcastFullState();
    }

    private static void sample(net.minecraft.server.level.ServerLevel level, ItemStack gadget,
                               Block bottom, Block top, ItemStack... blanks) {
        try {
            var nbt = Class.forName(BUILDING + "util.GadgetNBT");
            var uuid = nbt.getMethod("setUUID", ItemStack.class);
            var source = uuid.invoke(null, gadget);
            for (var blank : blanks) uuid.invoke(null, blank);
            nbt.getMethod("setCopyUUID", ItemStack.class).invoke(null, gadget);
            var state = Class.forName(BUILDING + "util.datatypes.StatePos").getConstructor(
                    net.minecraft.world.level.block.state.BlockState.class, BlockPos.class);
            var shape = new java.util.ArrayList<>();
            shape.add(state.newInstance(bottom.defaultBlockState(), BlockPos.ZERO));
            shape.add(state.newInstance(top.defaultBlockState(), BlockPos.ZERO.above()));
            var data = Class.forName(BUILDING + "common.worlddata.BG2Data");
            var world = data.getMethod("get", net.minecraft.server.level.ServerLevel.class)
                    .invoke(null, level.getServer().overworld());
            data.getMethod("addToCopyPaste", java.util.UUID.class, java.util.ArrayList.class).invoke(world, source, shape);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Preparing two-block template", failure);
        }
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
            var gadget = Class.forName(BUILDING + "util.GadgetNBT");
            var tool = menu.getSlot(0).getItem();
            var template = menu.getSlot(1).getItem();
            var copied = gadget.getMethod("hasCopyUUID", ItemStack.class);
            if (tool.getCount() != 1 || !Boolean.TRUE.equals(copied.invoke(null, tool))) return false;
            if (!template.isEmpty() && (template.getCount() != 1 || !Boolean.TRUE.equals(copied.invoke(null, template)))) return false;
            return EDIT.equals(gadget.getMethod("getTemplateName", ItemStack.class)
                    .invoke(null, template.isEmpty() ? tool : template));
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

    static Object field(Object object, String name) {
        try {
            var field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(object);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(name, error);
        }
    }
}
