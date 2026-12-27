package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Form a tank by using the valve. The second use sends the publisher's ordinary open request. */
public final class XyTank {
    public static final String LABEL = "xy-tank";
    public static final String VALVE = "xycraft_machines:valve";
    public static final String MENU = "xycraft_machines:tank_menu";

    private XyTank() {}

    public static void position(String scenario, String version, ServerLevel level, ServerPlayer player) {
        boolean negative = scenario.equals("xynegative");
        if (!version.equals("1.20.1") || !(negative || scenario.equals("xytank"))) return;
        player.teleportTo(4.5, player.blockPosition().getY(), negative ? -7.5 : 8.5);
        var min = player.blockPosition().east(2).offset(0, -1, -1);
        long clock = min.hashCode() + level.getGameTime();
        if (negative ? clock >= -2000 : clock <= 0)
            throw new IllegalStateException("Unexpected tank scheduling offset " + clock + " for " + min);
        System.out.println("XyCraft tank at " + min + " with unadjusted clock " + clock);
    }

    public static void shell(ServerLevel level, BlockPos valve, ServerPlayer player) {
        for (int x = 0; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    boolean inside = x == 1 && y == 0 && z == 0;
                    level.setBlockAndUpdate(valve.offset(x, y, z), (inside ? Blocks.AIR : Blocks.STONE).defaultBlockState());
                }
            }
        }
        player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
        player.inventoryMenu.broadcastFullState();
    }

    public static void form(Minecraft mc, BlockPos valve) {
        var hit = HostedInput.hit(mc, valve);
        if (hit.getDirection() != Direction.WEST || !mc.player.getMainHandItem().isEmpty())
            throw new IllegalStateException("Expected an empty hand facing the tank wall, got " + hit);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public static boolean formed(Minecraft mc, BlockPos valve, String version) {
        String path = version.equals("1.20.1") ? "client.content" : "client";
        try {
            var handler = Class.forName("tv.soaryn.xycraft.machines." + path + ".multiblock.ClientTankEventHandler");
            return handler.getMethod("getLookedAt", Level.class, BlockPos.class).invoke(null, mc.level, valve) != null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot observe XyCraft tank formation", error);
        }
    }

    public enum Action {
        TAKE("xy-water", 9), FILL("xy-filled", 36), MOVE("xy-bucket", 37),
        DRAIN("xy-drained", 38), RETURN("xy-water-return", 39), STORE("xy-restored", 9);

        public final String label;
        public final int slot;

        Action(String label, int slot) {
            this.label = label;
            this.slot = slot;
        }

        public boolean capture() { return this == FILL || this == DRAIN; }

        public boolean paid(AbstractContainerMenu menu, Player player, int carried) {
            if (menu.slots.size() != 41 || menu.getSlot(36).hasItem() || menu.getSlot(38).hasItem()) return false;
            var empty = menu.getSlot(37).getItem();
            var full = menu.getSlot(39).getItem();
            if (this == FILL ? !empty.is(Items.BUCKET) || empty.getCount() != 1 : !empty.isEmpty()) return false;
            if (this == DRAIN ? !full.is(Items.WATER_BUCKET) || full.getCount() != 1 : !full.isEmpty()) return false;
            var inventory = player.getInventory();
            return carried == (capture() || this == STORE ? 0 : 1)
                    && inventory.countItem(Items.BUCKET) == 0
                    && inventory.countItem(Items.WATER_BUCKET) == (this == STORE ? 1 : 0)
                    && (this != STORE || inventory.getItem(9).is(Items.WATER_BUCKET));
        }

        public boolean confirmed(AbstractContainerMenu menu, ServerPlayer player) {
            if (!paid(menu, player, menu.getCarried().getCount()) || !player.inventoryMenu.getCarried().isEmpty()) return false;
            try {
                var tank = menu.getClass().getDeclaredField("tank");
                tank.setAccessible(true);
                var handler = tank.get(menu);
                int amount;
                if (tank.getType().getSimpleName().equals("ResourceHandler")) {
                    amount = (int) tank.getType().getMethod("getAmountAsInt", int.class).invoke(handler, 0);
                } else {
                    var fluid = tank.getType().getMethod("getFluidInTank", int.class).invoke(handler, 0);
                    amount = (int) fluid.getClass().getMethod("getAmount").invoke(fluid);
                }
                return amount == (this == FILL ? 1000 : 0);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect XyCraft server fluid level", error);
            }
        }
    }
}
