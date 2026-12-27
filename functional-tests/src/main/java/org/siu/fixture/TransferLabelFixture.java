package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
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
        level.setBlock(position(origin, name), (fluid(name) ? Blocks.STONE : Blocks.BARREL).defaultBlockState(), 3);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, 2));
        player.getInventory().setItem(9, fluid(name) ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(Items.COAL, 3));
        player.getInventory().setItem(10, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static void attach(Minecraft mc, BlockPos origin, String name) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit(origin, name));
    }

    public static boolean fluid(String name) { return name.startsWith("tl-fluidstack-"); }

    public static int count(String name) { return fluid(name) ? 1 : 3; }

    // BasicAddonContainer adds the provider slots before initInventory adds the player grid.
    public static int upgrade(String name) { return fluid(name) ? 1 : 0; }

    private static Object inspect(Object owner, String method) throws ReflectiveOperationException {
        return owner.getClass().getMethod(method).invoke(owner);
    }

    private static Object filter(AbstractContainerMenu menu) throws ReflectiveOperationException {
        var owner = inspect(menu, "getProvider");
        var field = owner.getClass().getDeclaredField("filter");
        field.setAccessible(true);
        return field.get(owner);
    }

    public static boolean whitelist(AbstractContainerMenu menu) {
        try {
            return ((Enum<?>) inspect(filter(menu), "getType")).name().equals("WHITELIST");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the rule switch", failure);
        }
    }

    public static boolean regulating(AbstractContainerMenu menu) {
        try {
            return inspect(inspect(filter(menu), "getFilterType"), "getName").equals("regulating");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the transfer mode", failure);
        }
    }

    public static boolean sampled(AbstractContainerMenu menu, String name) {
        try {
            var sample = inspect(((Object[]) inspect(filter(menu), "getFilterSlots"))[0], "getFilter");
            return fluid(name) ? inspect(sample, "getFluid") == Fluids.WATER && inspect(sample, "getAmount").equals(1000)
                    : sample instanceof ItemStack item && item.is(Items.COAL) && item.getCount() == 3;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the filter sample", failure);
        }
    }

    public static boolean upgraded(AbstractContainerMenu menu, String name, Item label) {
        var stack = menu.getSlot(upgrade(name)).getItem();
        return stack.is(label) && stack.getCount() == 1;
    }

    public static boolean configured(Player owner, AbstractContainerMenu menu, String name, Item label) {
        var original = owner.getInventory().getItem(9);
        return opened(menu, label) && whitelist(menu) && regulating(menu) && sampled(menu, name)
                && upgraded(menu, name, label) && original.getCount() == count(name)
                && original.is(fluid(name) ? Items.WATER_BUCKET : Items.COAL)
                && owner.getInventory().getItem(10).isEmpty() && owner.getMainHandItem().is(label)
                && owner.getMainHandItem().getCount() == 1 && menu.getCarried().isEmpty();
    }

    // A real WEST-face transfer after the editor has been closed and reopened.
    // Start with one of the requested three coal already in the destination.
    public static void stock(ServerLevel level, BlockPos origin, String name) {
        var at = position(origin, name);
        level.setBlock(at.west(), Blocks.BARREL.defaultBlockState(), 3);
        boolean insert = name.endsWith("-insert");
        Container source = (Container) level.getBlockEntity(insert ? at.west() : at);
        Container destination = (Container) level.getBlockEntity(insert ? at : at.west());
        source.setItem(0, new ItemStack(Items.REDSTONE, 2));
        source.setItem(1, new ItemStack(Items.COAL, 6));
        destination.setItem(0, new ItemStack(Items.COAL));
    }

    public static void transferred(ServerLevel level, BlockPos origin, String name) {
        var at = position(origin, name);
        boolean insert = name.endsWith("-insert");
        Container source = (Container) level.getBlockEntity(insert ? at.west() : at);
        Container destination = (Container) level.getBlockEntity(insert ? at : at.west());
        if (source.countItem(Items.COAL) != 4 || destination.countItem(Items.COAL) != 3
                || source.countItem(Items.REDSTONE) != 2 || destination.countItem(Items.REDSTONE) != 0)
            throw new IllegalStateException(name + " expected 4/3 coal and 2/0 redstone, found "
                    + source.countItem(Items.COAL) + "/" + destination.countItem(Items.COAL) + " and "
                    + source.countItem(Items.REDSTONE) + "/" + destination.countItem(Items.REDSTONE));
        source.clearContent();
        destination.clearContent();
        level.removeBlock(at.west(), false);
    }

    /** Replace the decal while its editor is still open. The locator and base
     * item remain identical, but the old upgrade inventory must become invalid. */
    public static void replace(ServerPlayer owner, ServerLevel level, BlockPos origin, String name, Item label) {
        try {
            var storage = Class.forName("com.buuz135.transfer_labels.storage.LabelStorage");
            var at = position(origin, name);
            storage.getMethod("removeLabel", Player.class, ServerLevel.class, BlockPos.class, Direction.class)
                    .invoke(null, owner, level, at, Direction.WEST);
            if (owner.getInventory().countItem(label) != 3 || !owner.getMainHandItem().is(label))
                throw new IllegalStateException("Expected the label and upgrade returned exactly once");
            var replacement = owner.getMainHandItem().split(1);
            storage.getMethod("addLabel", ServerLevel.class, BlockPos.class, Direction.class, ItemStack.class)
                    .invoke(null, level, at, Direction.WEST, replacement);
            owner.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot replace the open Transfer Label", e);
        }
    }

    public static boolean opened(AbstractContainerMenu menu, Item label) {
        try {
            var stack = (ItemStack) inspect(inspect(menu, "getProvider"), "getLabel");
            return stack.is(label) && stack.getCount() == 1 && menu.slots.size() == 38;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the opened Transfer Label", failure);
        }
    }
}
