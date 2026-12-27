package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Observe real Titanium controls through the tile, independently of the host screen. */
public final class IndustrialFixture {
    public static final String CHAMBER = "industrial-dissolution_chamber";
    public static final String UNIT = "industrial-simple_black_hole_unit";
    public static final String DRILL = "infinity-drill";
    public static final String BAG = "infinity-backpack";
    public static final String PLACED = "infinity-placed";
    public static final String PLACED_BLOCK = "industrialforegoing:infinity_backpack_block";

    private IndustrialFixture() {}

    public record Control(String setting, int x, int y) {
        public boolean applied(Level level, BlockPos pos, AbstractContainerMenu menu, String label, String version) {
            if (TransportFixture.matches(label))
                return TransportFixture.adjusted(level, pos, menu, label, setting, version);
            return (boolean) read(level.getBlockEntity(pos), "shouldDisplay") == setting.equals("show");
        }
    }

    public static List<Control> controls(String label) {
        return switch (label) {
            case "conveyor-splitting" -> List.of(new Control("increase", 67, 33), new Control("decrease", 83, 33));
            case "transporter-item" -> List.of(new Control("whitelist", 142, 29), new Control("regulate", 142, 49));
            case UNIT, "industrial-simple_black_hole_tank" ->
                    List.of(new Control("hide", 151, 89), new Control("show", 151, 89));
            default -> List.of();
        };
    }

    public static boolean help(String name, String version) {
        if (version.equals("1.20.1")) return name.startsWith("transporter-");
        return name.equals("industrial-enchantment_applicator")
                || name.equals("industrial-enchantment_factory");
    }

    public static boolean sneak(String item) {
        return item.startsWith("industrialforegoing:infinity_") && !item.equals("industrialforegoing:infinity_backpack");
    }

    /** Forge uses the same addNbt(0, 0, false) when crafting a new drill.
     * A bare ItemStack omits the CanCharge tag its toggle writes into. */
    public static ItemStack forgeDrill(Item item) {
        try {
            return (ItemStack) item.getClass().getMethod("createStack", long.class, int.class, boolean.class)
                    .invoke(item, 0L, 0, false);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create a crafted Forge Infinity drill", error);
        }
    }

    public static void seedSample(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 13));
    }

    public static boolean sample(ItemStack stack) {
        return stack.is(Items.STONE) && stack.getCount() == 13;
    }

    public static void prepareFloor(Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
    }

    public static void useBag(Minecraft mc, BlockPos pos, boolean placing) {
        var target = placing ? pos.below() : pos;
        var point = Vec3.atCenterOf(target).add(0, placing ? 0.49 : -0.25, 0);
        var hit = mc.level.clip(new ClipContext(mc.player.getEyePosition(), point, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK || !target.equals(hit.getBlockPos()))
            throw new IllegalStateException("Missed Infinity Backpack " + (placing ? "placement" : "opening"));
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (placing && !result.consumesAction())
            throw new IllegalStateException("Infinity placement rejected with " + mc.player.getMainHandItem()
                    + " at " + hit.getBlockPos() + " face " + hit.getDirection() + " result " + result);
    }

    public static boolean placed(AbstractContainerMenu menu, Level level, BlockPos pos, boolean charging) {
        var tile = level.getBlockEntity(pos);
        if (tile == null || read(menu, "getProvider") != tile) return false;
        var stack = (ItemStack) read(tile, "getBackpack");
        return !stack.isEmpty() && charging(stack) == charging;
    }

    public static boolean charging(ItemStack stack) {
        try {
            return (boolean) stack.getItem().getClass().getMethod("canCharge", ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Infinity charging", error);
        }
    }

    public static boolean backpack(ServerPlayer player, Level level, AbstractContainerMenu menu, boolean filled) {
        try {
            var id = menu.getClass().getDeclaredField("id");
            id.setAccessible(true);
            var manager = Class.forName("com.buuz135.industrial.worlddata.BackpackDataManager");
            var data = manager.getMethod("getData", net.minecraft.world.level.LevelAccessor.class)
                    .invoke(null, level);
            var handler = manager.getMethod("getBackpack", String.class).invoke(data, id.get(menu));
            var read = handler.getClass().getMethod("getStackInSlot", int.class);
            for (int i = 0; i < 32; i++) {
                var actual = (ItemStack) read.invoke(handler, i);
                if (filled && i == 0 ? !sample(actual) : !actual.isEmpty()) return false;
            }
            var source = player.getInventory().getItem(9);
            return (filled ? source.isEmpty() : sample(source)) && player.containerMenu.getCarried().isEmpty();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Infinity Backpack contents", error);
        }
    }

    public static Slot augment(AbstractContainerMenu menu, int target) {
        return menu.slots.stream().filter(slot -> slot.x >= 176 && slot.y < 82)
                .sorted(java.util.Comparator.comparingInt(slot -> slot.y)).skip(target).findFirst().orElseThrow();
    }

    public record Upgrade(String id, int source, int target, String suffix) {
        public Slot slot(AbstractContainerMenu menu) {
            return augment(menu, target);
        }

        public boolean installed(ServerPlayer player, AbstractContainerMenu menu, Item item) {
            var stack = slot(menu).getItem();
            return stack.is(item) && stack.getCount() == 1 && player.getInventory().getItem(source).isEmpty()
                    && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
        }
    }

    public static List<Upgrade> upgrades(String version) {
        String speed = "industrialforegoing:speed_addon_" + (version.equals("1.20.1") ? "1" : "tier_1");
        var first = new Upgrade(speed, 9, 0, "");
        return version.equals("26.1.2") ? List.of(first)
                : List.of(first, new Upgrade("mifa:processing_addon_3", 10, 1, "-mifa"));
    }

    public static void seed(ServerPlayer player, java.util.function.Function<String, Item> items, String version) {
        for (var upgrade : upgrades(version)) {
            var stack = new ItemStack(items.apply(upgrade.id));
            // Match the dissolution chamber recipes. A bare Forge speed
            // add-on lacks its tag. MIFA sets Processing on both releases.
            if (upgrade.target == 1) processing(stack);
            else if (version.equals("1.20.1")) crafted(stack, "com.hrznstudio.titanium.api.augment.AugmentTypes", "SPEED", 2.0f);
            player.getInventory().setItem(upgrade.source, stack);
        }
        player.inventoryMenu.broadcastFullState();
    }

    static void processing(ItemStack stack) {
        crafted(stack, "com.buuz135.industrial.item.addon.ProcessingAddonItem", "PROCESSING", 4.0f);
    }

    private static void crafted(ItemStack stack, String owner, String field, float amount) {
        try {
            var wrapper = Class.forName("com.hrznstudio.titanium.item.AugmentWrapper");
            var type = Class.forName("com.hrznstudio.titanium.api.augment.IAugmentType");
            var augment = Class.forName(owner).getField(field).get(null);
            wrapper.getMethod("setType", ItemStack.class, type, float.class).invoke(null, stack, augment, amount);
            if ((float) wrapper.getMethod("getType", ItemStack.class, type).invoke(null, stack, augment) != amount)
                throw new IllegalStateException("Wrong " + field + " on crafted add-on");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot seed crafted " + field + " add-on", error);
        }
    }

    public static boolean sides(AbstractContainerMenu menu) {
        return (boolean) read(menu, "isDisabled");
    }

    public static boolean redstone(Level level, BlockPos pos, String action) {
        var manager = read(level.getBlockEntity(pos), "getRedstoneManager");
        return ((Enum<?>) read(manager, "getAction")).name().equals(action);
    }

    public static boolean topInput(Level level, BlockPos pos, String mode) {
        var tile = level.getBlockEntity(pos);
        try {
            var input = tile.getClass().getMethod("getHandlerFromName", String.class).invoke(tile, "input");
            var modes = (Map<?, ?>) read(input, "getFacingModes");
            if (modes.size() != 6) return false;
            for (var side : modes.entrySet()) {
                String expected = ((Enum<?>) side.getKey()).name().equals("TOP") ? mode : "ENABLED";
                if (!((Enum<?>) side.getValue()).name().equals(expected)) return false;
            }
            return true;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Dissolution Chamber input settings", error);
        }
    }

    static Object read(Object object, String method) {
        try {
            return object.getClass().getMethod(method).invoke(object);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect machine " + method, error);
        }
    }
}
