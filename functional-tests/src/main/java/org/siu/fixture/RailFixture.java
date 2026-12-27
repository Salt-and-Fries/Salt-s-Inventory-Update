package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The outfitted rails use the real crowbar action. Machines and detectors
 * are ordinary empty-hand interactions. */
public final class RailFixture {
    private RailFixture() {}

    public static final String CROWBAR = "railcraft:iron_crowbar";

    public static final String VOID = "railcraft:void_chest";

    /** Keep a normal barrel as a positive control for each inventory transfer. */
    public static boolean sortBalance(Player owner, AbstractContainerMenu menu, boolean disposal, Item item) {
        int stored = menu.slots.subList(0, 27).stream().map(slot -> slot.getItem()).filter(stack -> stack.is(item))
                .mapToInt(ItemStack::getCount).sum();
        return stored == (disposal ? 0 : 5) && owner.getInventory().countItem(item) == (disposal ? 5 : 0)
                && owner.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean manualBalance(Player owner, AbstractContainerMenu menu, boolean disposal) {
        var stack = menu.getSlot(26).getItem();
        return (disposal ? stack.isEmpty() : stack.is(Items.COBBLESTONE) && stack.getCount() == 3)
                && owner.getInventory().countItem(Items.COBBLESTONE) == 0
                && owner.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean directedBalance(Player owner, AbstractContainerMenu menu, boolean disposal) {
        int moved = menu.slots.subList(0, 27).stream().map(slot -> slot.getItem())
                .filter(stack -> stack.is(Items.APPLE)).mapToInt(ItemStack::getCount).sum();
        return moved == (disposal ? 0 : 4) && owner.getInventory().countItem(Items.APPLE) == 0
                && sortBalance(owner, menu, disposal, Items.EMERALD) && sortBalance(owner, menu, disposal, Items.DIAMOND);
    }

    /** Verify the control survived closing, then prevent its drops entering the disposal case. */
    public static void releaseControl(Level level, BlockPos pos, boolean sorted) {
        int automatic = sorted ? 5 : 0;
        if (!level.getBlockState(pos).is(Blocks.BARREL) || StorageOpeners.count(level, pos) != 0
                || !(level.getBlockEntity(pos) instanceof Container barrel)
                || barrel.countItem(Items.COBBLESTONE) != 3 || barrel.countItem(Items.EMERALD) != automatic
                || barrel.countItem(Items.DIAMOND) != automatic || barrel.countItem(Items.APPLE) != (sorted ? 4 : 0))
            throw new IllegalStateException("Unexpected control barrel after close");
        barrel.clearContent();
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, Block block, String id, Item bar) {
        player.setItemInHand(InteractionHand.MAIN_HAND, track(id) ? new ItemStack(bar) : ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    public static boolean ready(Minecraft mc, BlockPos pos, String id, Block block, Item bar) {
        var hand = mc.player.getMainHandItem();
        return mc.level.getBlockState(pos).is(block) && mc.level.getBlockEntity(pos) != null
                && (track(id) ? hand.is(bar) : hand.isEmpty());
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos, String id) {
        if (!track(id)) return HostedInput.hit(mc, pos);
        var end = Vec3.atCenterOf(pos).add(0, -0.48, 0);
        return mc.level.clip(new ClipContext(mc.player.getEyePosition(), end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
    }

    private static boolean track(String id) {
        return id.endsWith("_track");
    }

    /** Place the footprint of each real machine. Railcraft runs its own
     * multiblock evaluation, selects the master and creates the menu. */
    public static void form(ServerPlayer player, Level level, BlockPos pos, String id,
                            java.util.function.Function<String, Block> registry) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        var wall = registry.apply(id);
        boolean boiler = id.endsWith("_firebox");
        boolean oven = id.equals("railcraft:steam_oven");
        boolean solid = oven || id.equals("railcraft:crusher") || id.equals("railcraft:steam_turbine");
        int width = boiler ? 1 : oven ? 2 : 3;
        int depth = boiler ? 1 : solid ? 2 : 3;
        int height = boiler || solid ? 2 : id.endsWith("furnace_bricks") || id.endsWith("_tank_wall") ? 4 : 3;
        // Clear the entire previous machine first. Otherwise neighboring
        // members of the old structure can still point to a removed master.
        for (var p : BlockPos.betweenClosed(pos, pos.offset(2, 3, 2)))
            level.setBlockAndUpdate(p.immutable(), Blocks.AIR.defaultBlockState());
        var top = boiler ? registry.apply("railcraft:low_pressure_steam_boiler_tank") : wall;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) for (int z = 0; z < depth; z++) {
            if (x == 1 && z == 1 && !solid && y > 0 && y < height - 1) continue;
            level.setBlockAndUpdate(pos.offset(x, y, z), (y == 0 ? wall : top).defaultBlockState());
        }
    }

    public static boolean formed(Level level, BlockPos pos) {
        Object member = level.getBlockEntity(pos);
        if (member == null) return false;
        try {
            // Only the server resolves a live membership with a master.
            // Railcraft syncs the pattern coordinates to the client.
            if (level instanceof net.minecraft.client.multiplayer.ClientLevel)
                return ((java.util.Optional<?>) member.getClass().getMethod("getUnresolvedMembership").invoke(member)).isPresent();
            return Boolean.TRUE.equals(member.getClass().getMethod("isFormed").invoke(member));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Railcraft structure", error);
        }
    }

    private static Object tank(AbstractContainerMenu menu) throws ReflectiveOperationException {
        var gauge = menu.getClass().getMethod("getFluidGauge").invoke(menu);
        return gauge.getClass().getField("tank").get(gauge);
    }

    /** Fill only the server tank after the empty window was already shown.
     * The client must receive a subsequent widget update for that window. */
    public static boolean fill(AbstractContainerMenu menu) {
        try {
            Object tank = tank(menu);
            var setter = java.util.Arrays.stream(tank.getClass().getMethods())
                    .filter(m -> m.getName().equals("setFluid") && m.getParameterCount() == 1
                            && m.getParameterTypes()[0].getSimpleName().equals("FluidStack"))
                    .findFirst().orElseThrow();
            var stack = setter.getParameterTypes()[0].getConstructor(Fluid.class, int.class);
            setter.invoke(tank, stack.newInstance(Fluids.WATER, 2000));
            return filled(menu);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot seed Railcraft tank", error);
        }
    }

    public static boolean filled(AbstractContainerMenu menu) {
        try {
            Object tank = tank(menu);
            return Integer.valueOf(2000).equals(tank.getClass().getMethod("getFluidAmount").invoke(tank));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Railcraft gauge", error);
        }
    }

    public static boolean filtered(AbstractContainerMenu menu) {
        try {
            Object detector = menu.getClass().getMethod("getItemDetector").invoke(menu);
            var mode = (Enum<?>) detector.getClass().getMethod("getPrimaryMode").invoke(detector);
            return mode.name().equals("FILTERED");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Railcraft detector mode", error);
        }
    }

    public enum Cart {
        ENERGY_MINECART("EnergyMinecart"), TANK_MINECART("TankMinecart"),
        TRACK_LAYER("TrackLayer"), TRACK_RELAYER("TrackRelayer"), TRACK_UNDERCUTTER("TrackUndercutter"),
        TUNNEL_BORE("TunnelBore"), STEAM_LOCOMOTIVE("locomotive.SteamLocomotive"),
        ELECTRIC_LOCOMOTIVE("locomotive.ElectricLocomotive"), CREATIVE_LOCOMOTIVE("locomotive.CreativeLocomotive"),
        CARGO_MINECART("CargoMinecart"), DIESEL_LOCOMOTIVE("locomotive.DieselLocomotive");

        public final String label, menu;
        private final String type;

        Cart(String type) {
            this.type = type;
            String name = name().toLowerCase(java.util.Locale.ROOT);
            label = "railcart-" + name;
            menu = "railcraft:" + name;
        }

        public boolean supported(String version) {
            return !version.equals("1.20.1") || this != CARGO_MINECART && this != DIESEL_LOCOMOTIVE;
        }

        public int place(Level level, ServerPlayer player, BlockPos pos) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.inventoryMenu.broadcastFullState();
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos, Blocks.RAIL.defaultBlockState());
            var types = BuiltInRegistries.ENTITY_TYPE;
            var registered = types.stream().filter(entry -> menu.equals(String.valueOf(types.getKey(entry))))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No registered cart " + menu));
            try {
                var cart = (Entity) Class.forName("mods.railcraft.world.entity.vehicle." + type)
                        .getConstructor(EntityType.class, Level.class).newInstance(registered, level);
                cart.setPos(pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
                if (!level.addFreshEntity(cart)) throw new IllegalStateException("Cannot place " + menu);
                return cart.getId();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot create " + menu, error);
            }
        }
    }
}
