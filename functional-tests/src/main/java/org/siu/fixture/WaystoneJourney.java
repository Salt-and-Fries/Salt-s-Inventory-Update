package org.siu.fixture;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Give the original and desktop launches the same real, server-owned destination. */
public final class WaystoneJourney {
    public static final String DESTINATION = "Courtyard";
    public static final String PLATE = "waystones:warp_plate";
    public static final String SHARD = "waystones:attuned_shard";
    private static final String BASE = "net.blay09.mods.waystones.";

    private WaystoneJourney() {}

    public static BlockPos destination(BlockPos origin) { return origin.offset(11, 0, 0); }

    public static boolean activate(String version, ServerPlayer player, ServerLevel level, BlockPos origin) {
        player.giveExperienceLevels(5 - player.experienceLevel);
        var pos = destination(origin);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        boolean legacy = version.equals("1.20.1");
        boolean typed = version.startsWith("26.");
        try {
            var style = Class.forName(BASE + (typed ? "api.WaystoneTypes" : "api.WaystoneStyles"))
                    .getField(typed ? "ANDESITE" : "DEFAULT").get(null);
            var place = api().getMethod("placeWaystone", legacy || version.equals("1.21.1") ? Level.class : ServerLevel.class,
                    BlockPos.class, Class.forName(BASE + (typed ? "api.WaystoneType" : "api.WaystoneStyle")));
            var stone = ((Optional<?>) place.invoke(null, level, pos, style)).orElseThrow();
            Class.forName(BASE + (legacy ? "api.IMutableWaystone" : "api.MutableWaystone"))
                    .getMethod("setName", legacy ? String.class : Component.class)
                    .invoke(stone, legacy ? DESTINATION : Component.literal(DESTINATION));
            Class.forName(BASE + "core.PlayerWaystoneManager").getMethod("activateWaystone", Player.class,
                    Class.forName(BASE + (legacy ? "api.IWaystone" : "api.Waystone"))).invoke(null, player, stone);
            // Direct activation updates the save. The block-use path also syncs the player's list.
            Class.forName(BASE + "core.WaystoneSyncManager").getMethod("sendActivatedWaystones", Player.class)
                    .invoke(null, player);
            return activated(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not activate the Waystones destination", failure);
        }
    }

    public static void prepareEditor(ServerPlayer player, BlockPos origin) {
        // Both captures must look at the same block from within reach.
        var stand = destination(origin).offset(-2, 0, 0);
        player.teleportTo(stand.getX() + .5, stand.getY(), stand.getZ() + .5);
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND));
        player.inventoryMenu.broadcastFullState();
    }

    public static void edit(Minecraft mc, BlockPos origin) {
        var pos = destination(origin);
        try {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.WEST, pos, false));
        } finally {
            mc.options.keyShift.setDown(false);
        }
    }

    public static void supplyPlate(ServerPlayer player, Item plate) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(plate));
        player.inventoryMenu.broadcastFullState();
    }

    /** 1.20.1 creates the shard recipe during placement. A raw block state skips it. */
    public static void usePlate(Minecraft mc, BlockPos origin, boolean place) {
        var pos = destination(origin).north();
        if (place) pos = pos.below();
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, .5, 0), Direction.UP, pos, false));
    }

    public static AbstractWidget modifierButton(Screen editor) {
        try {
            var field = editor.getClass().getDeclaredField("modifierButton");
            field.setAccessible(true);
            var button = (AbstractWidget) field.get(editor);
            if (button == null || !button.visible || !button.active || !editor.children().contains(button))
                throw new IllegalStateException("Manage Modifiers is unavailable");
            return button;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Waystones modifier button", failure);
        }
    }

    public static boolean activated(Player player) { return activated(player, DESTINATION); }

    public static boolean activated(Player player, String name) {
        try {
            return includesDestination(api().getMethod("getActivatedWaystones", Player.class).invoke(null, player), name);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not read activated waystones", failure);
        }
    }

    public static boolean listed(AbstractContainerMenu menu) {
        try {
            return includesDestination(menu.getClass().getMethod("getWaystones").invoke(menu), DESTINATION);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not read the Waystones selection", failure);
        }
    }

    private static Class<?> api() throws ClassNotFoundException { return Class.forName(BASE + "api.WaystonesAPI"); }

    public static String text(Object name) {
        return name instanceof Component component ? component.getString() : name.toString();
    }

    private static boolean includesDestination(Object list, String name) throws ReflectiveOperationException {
        for (var stone : (Collection<?>) list) {
            if (name.equals(text(stone.getClass().getMethod("getName").invoke(stone)))) return true;
        }
        return false;
    }
}
