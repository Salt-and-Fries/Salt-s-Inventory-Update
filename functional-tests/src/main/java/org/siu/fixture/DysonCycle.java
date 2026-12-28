package org.siu.fixture;

import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A partial Dyson sphere and one additional launch through the real Titanium inventory. */
public final class DysonCycle {
    private static final String WORLD = "com.buuz135.dysoncubeproject.world.";
    private static final int PANELS = 25_000_000;
    public static final String SAIL = "dysoncubeproject:solar_sail";

    private DysonCycle() {}

    public static void preview(ServerPlayer player, BlockPos pos, Item controller) {
        player.level().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(controller));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean aimed(BlockPos pos, Item controller) {
        var mc = Minecraft.getInstance();
        if (!mc.player.getMainHandItem().is(controller)) return false;
        HostedInput.aim(mc, Vec3.atBottomCenterOf(pos).add(0, -0.05, 0));
        return mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos.below())
                && hit.getBlockPos().relative(hit.getDirection()).equals(pos);
    }

    private static Object read(Object target, String name) throws ReflectiveOperationException {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Object sphere(Object data, String owner) throws ReflectiveOperationException {
        return ((Map<?, ?>) read(data, "getSpheres")).get(owner);
    }

    private static Object saved(ServerPlayer player) throws ReflectiveOperationException {
        return Class.forName(WORLD + "DysonSphereProgressSavedData").getMethod("get", Level.class)
                .invoke(null, player.level());
    }

    public static void seed(ServerPlayer player, BlockPos pos, Item sail) {
        try {
            var level = player.level();
            // Use the afternoon sky. The receiver stands east of the player
            // and would obscure the morning sun from the opening position.
            level.getClass().getMethod("setDayTime", long.class).invoke(level, 9000L);
            var tile = level.getBlockEntity(pos);
            Object sphere = sphere(saved(player), player.getUUID().toString());
            // Set an already built frame and half its panels. Launching the next
            // sail, synchronizing the count and generating FE are the mod's job.
            sphere.getClass().getMethod("setBeams", int.class).invoke(sphere, 5_000_000);
            sphere.getClass().getMethod("setSolarPanels", int.class).invoke(sphere, PANELS);
            var power = read(tile, "getPower");
            power.getClass().getMethod("setEnergyStored", int.class).invoke(power, read(power, "getMaxEnergyStored"));
            player.getInventory().setItem(9, new ItemStack(sail));
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot prepare ejector", e); }
    }

    private static boolean panels(int expected) {
        try {
            var client = Class.forName(WORLD + "ClientDysonSphere").getField("DYSON_SPHERE_PROGRESS").get(null);
            var state = sphere(client, Minecraft.getInstance().player.getUUID().toString());
            return state != null && (int) read(state, "getSolarPanels") == expected;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static boolean active(AbstractContainerMenu menu, boolean ejector) {
        try {
            var tile = read(menu, "getProvider");
            if (!ejector)
                return (int) read(read(tile, "getEnergyStorageComponent"), "getEnergyStored") > 0 && panels(PANELS + 1);
            return (int) read(read(tile, "getProgressBarComponent"), "getProgress") > 0 && panels(PANELS);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public static void verify(ServerPlayer player, AbstractContainerMenu menu, boolean ejector) {
        try {
            var tile = read(menu, "getProvider");
            var owner = player.getUUID().toString();
            var sphere = sphere(saved(player), owner);
            if (!owner.equals(read(tile, "getDysonSphereId")) || (int) read(sphere, "getSolarPanels") != PANELS + 1
                    || (int) read(sphere, "getBeams") != 5_000_000 || !menu.getCarried().isEmpty()
                    || !player.getInventory().getItem(9).isEmpty())
                throw new IllegalStateException("Incorrect sphere or inventory after launch");
            if (ejector) {
                var power = read(tile, "getPower");
                if (menu.getSlot(0).hasItem() || (long) read(tile, "getLastExecution") <= 0
                        || (int) read(power, "getEnergyStored") >= (int) read(power, "getMaxEnergyStored"))
                    throw new IllegalStateException("Ejector did not consume one sail and power");
            } else if ((int) read(read(tile, "getEnergyStorageComponent"), "getEnergyStored") <= 0) {
                throw new IllegalStateException("Receiver did not collect power");
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public static void operate(HostedSteps steps, boolean ejector, Supplier<AbstractContainerMenu> menu,
                               Runnable pickup, BooleanSupplier held, Runnable load, Consumer<String> capture) {
        if (!ejector) {
            steps.add("dyson-charging", () -> {}, () -> active(menu.get(), false),
                    () -> capture.accept("dyson-charged"), 8);
            return;
        }
        steps.add("dyson-pick", pickup, held, () -> {}, 6);
        steps.add("dyson-load", load, () -> !held.getAsBoolean() && menu.get().getSlot(0).hasItem()
                && active(menu.get(), true), () -> capture.accept("dyson-working"), 6);
        steps.add("dyson-launch", () -> {}, () -> !menu.get().getSlot(0).hasItem() && panels(PANELS + 1),
                () -> capture.accept("dyson-launched"), 8);
    }

    public static boolean sky() {
        var mc = Minecraft.getInstance();
        if (!panels(PANELS + 1) || mc.player.containerMenu != mc.player.inventoryMenu) return false;
        try {
            double angle = (float) Level.class.getMethod("getTimeOfDay", float.class).invoke(mc.level, 1f) * Math.PI * 2;
            HostedInput.aim(mc, mc.player.getEyePosition().add(-Math.sin(angle), Math.cos(angle), 0));
            return mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.MISS;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
}
