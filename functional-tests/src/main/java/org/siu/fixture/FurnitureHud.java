package org.siu.fixture;

import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Observe the native board and wrench HUDs with the player's ordinary world crosshair. */
public final class FurnitureHud {
    private static final String BOARD = WorkshopFixture.MOD + "oak_cutting_board";
    private static final String GENERATOR = WorkshopFixture.MOD + "light_electricity_generator";
    private static final String OVEN = WorkshopFixture.MOD + "light_microwave";
    private static final String CLIENT = "com.mrcrayfish.furniture.refurbished.client.";
    public static final String TOOL = WorkshopFixture.MOD + "wrench";
    public static final String KELP = "minecraft:dried_kelp";

    private final boolean classic;
    private final BlockPos board, source, sink;
    private final Object controller;
    private boolean previousHelper;

    public FurnitureHud(BlockPos origin, String version) {
        board = origin;
        source = origin.north();
        sink = origin.south();
        classic = version.equals("1.20.1") || version.equals("1.21.1");
        try {
            controller = Class.forName(CLIENT + (classic ? "LinkHandler" : "electricity.WrenchHandler"))
                .getMethod("get").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing native wrench controller", failure);
        }
    }

    public void prepare(ServerPlayer player, Level level, Function<String, Block> blocks, Item kelp) {
        WorkshopFixture.place(player, level, board, BOARD, blocks);
        WorkshopFixture.place(player, level, source, GENERATOR, blocks);
        WorkshopFixture.place(player, level, sink, OVEN, blocks);
        equip(player, kelp);
    }

    public void equip(ServerPlayer player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public enum View {
        BOARD("household-board-empty", FurnitureHud.BOARD), LOADED("household-board-loaded", FurnitureHud.BOARD),
        SOURCE("household-wrench-source", GENERATOR), TARGET("household-wrench-target", OVEN), WIRE("household-wrench-wire", TOOL);

        public final String label, subject;

        View(String label, String subject) {
            this.label = label;
            this.subject = subject;
        }
    }

    public void start(Minecraft mc, View view) {
        switch (view) {
            case BOARD -> {
                if (classic) previousHelper = setHelper(true);
                HostedInput.aim(mc, Vec3.atCenterOf(board).add(0, -0.47, 0));
            }
            case LOADED -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
            case SOURCE -> {
                if (classic) setHelper(previousHelper);
                aim(mc, source);
            }
            case TARGET, WIRE -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        }
    }

    // Both classic releases default to hiding the recipe helper. Later releases
    // retain a draw method with an empty body, so use their normal settings.
    private static boolean setHelper(boolean value) {
        try {
            var config = Class.forName("com.mrcrayfish.furniture.refurbished.Config").getField("CLIENT").get(null);
            var property = config.getClass().getField("showCuttingBoardHelper").get(config);
            boolean previous = (boolean) WorkshopFixture.read(property, "get");
            if (previous != value) property.getClass().getMethod("set", Object.class).invoke(property, value);
            if ((boolean) WorkshopFixture.read(property, "get") != value)
                throw new IllegalStateException("Cannot switch the board helper");
            return previous;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing board helper property", failure);
        }
    }

    private void aim(Minecraft mc, BlockPos pos) {
        var bounds = (AABB) WorkshopFixture.read(mc.level.getBlockEntity(pos), "getPositionedNodeInteractBox");
        HostedInput.aim(mc, bounds.getCenter());
    }

    public boolean ready(Minecraft mc, View view) {
        if (mc.player.containerMenu != mc.player.inventoryMenu) return false;
        if (view == View.BOARD || view == View.LOADED) {
            return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(board) && placed(mc.level) == (view == View.LOADED ? 1 : 0);
        }
        var linking = (boolean) WorkshopFixture.read(controller, classic ? "isLinking" : "isCreatingLink");
        if (view == View.WIRE) {
            if (linking || !connected(mc.level, true)) return false;
            HostedInput.aim(mc, Vec3.atCenterOf(board));
            return WorkshopFixture.read(controller, "getTargetConnection") != null;
        }
        if (view == View.TARGET && linking) aim(mc, sink);
        return linking == (view == View.TARGET)
            && WorkshopFixture.read(controller, "getTargetNode") == mc.level.getBlockEntity(view == View.TARGET ? sink : source);
    }

    private int placed(Level level) {
        return (int) WorkshopFixture.read(level.getBlockEntity(board), "getPlaceIndex");
    }

    public boolean connected(Level level, boolean linked) {
        for (var pos : new BlockPos[]{source, sink}) {
            var connections = (Set<?>) WorkshopFixture.read(level.getBlockEntity(pos), "getNodeConnections");
            if (connections.size() != (linked ? 1 : 0)) return false;
        }
        return true;
    }

    public void attack(Minecraft mc) {
        try {
            var method = Minecraft.class.getDeclaredMethod("startAttack");
            method.setAccessible(true);
            method.invoke(mc);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot issue the wrench attack", failure);
        }
    }

    public boolean finish(ServerPlayer player, Level level) {
        if (placed(level) != 1 || !connected(level, false)) return false;
        ((net.minecraft.world.Container) level.getBlockEntity(board)).clearContent();
        for (var pos : new BlockPos[]{source, sink, board}) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        return true;
    }
}
