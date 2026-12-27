package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The three published recipe sets value a cube at 6,144 and a slab at 3,072.
 * Use two real saw menus in opposite directions without changing a recipe or its result. */
public final class FramingCut {
    private final Item slab;
    private final Item cube;
    private final boolean powered;
    private int charged;
    private boolean selfPowered;

    public FramingCut(String name, Function<String, Item> items) {
        powered = name.equals("fb-powered");
        slab = items.apply("framedblocks:framed_slab");
        cube = items.apply("framedblocks:framed_cube");
    }

    public void stock(ServerPlayer player) {
        var inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(9, powered ? new ItemStack(cube) : new ItemStack(slab, 2));
        if (powered) inventory.setItem(10, new ItemStack(slab));
        player.inventoryMenu.broadcastFullState();
        player.containerMenu.broadcastFullState();
    }

    public boolean ready(Player player) {
        return stack(player.getInventory().getItem(9), powered ? cube : slab, powered ? 1 : 2)
                && (!powered || stack(player.getInventory().getItem(10), slab, 1));
    }

    public enum Stage {
        SLABS, DENIED, SHORT, ASSEMBLED, CRAFTED,
        SAMPLE, SELECTED, SAMPLE_BACK, CLEARED, AGAIN, RESELECTED, RESTORED, CUBE, SAWN, TAKEN;

        public String label() { return "fb-" + name().toLowerCase(java.util.Locale.ROOT).replace('_', '-'); }
        public boolean frame() { return this == SHORT || this == ASSEMBLED || this == SELECTED || this == CLEARED || this == SAWN; }
    }

    public static List<Stage> stages(String name) {
        return switch (name) {
            case "fb-saw" -> List.of(Stage.SLABS, Stage.DENIED, Stage.SHORT, Stage.ASSEMBLED, Stage.CRAFTED);
            case "fb-powered" -> List.of(Stage.SAMPLE, Stage.SELECTED, Stage.SAMPLE_BACK, Stage.CLEARED, Stage.AGAIN,
                    Stage.RESELECTED, Stage.RESTORED, Stage.CUBE, Stage.SAWN, Stage.TAKEN);
            default -> List.of();
        };
    }

    private static boolean stack(ItemStack actual, Item expected, int count) {
        return count == 0 ? actual.isEmpty() : actual.is(expected) && actual.getCount() == count;
    }

    private static Object read(Object owner, String method) {
        try {
            return owner.getClass().getMethod(method).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing " + method + " in " + owner.getClass(), failure);
        }
    }

    public boolean matches(Stage stage, AbstractContainerMenu menu, Player player, ItemStack carried) {
        var inventory = player.getInventory();
        var input = menu.getSlot(0).getItem();
        var result = menu.getSlot(4).getItem();
        for (int i = 1; i < 4; i++) if (menu.getSlot(i).hasItem()) return false;
        if (!powered) {
            int held = switch (stage) {
                case SLABS, DENIED -> 2;
                case SHORT -> 1;
                default -> 0;
            };
            int loaded = stage == Stage.SHORT ? 1 : stage == Stage.ASSEMBLED ? 2 : 0;
            return stack(carried, slab, held) && stack(input, slab, loaded)
                    && stack(result, cube, stage == Stage.ASSEMBLED ? 1 : 0)
                    && inventory.countItem(cube) == (stage == Stage.CRAFTED ? 1 : 0)
                    && inventory.countItem(slab) == 0 && !menu.getSlot(4).mayPlace(new ItemStack(slab));
        }
        boolean selected = stage != Stage.SAMPLE && stage != Stage.CLEARED && stage != Stage.AGAIN;
        boolean sample = stage == Stage.SAMPLE || stage == Stage.SELECTED || stage == Stage.AGAIN || stage == Stage.RESELECTED;
        boolean picked = stage == Stage.CUBE;
        boolean done = stage == Stage.SAWN || stage == Stage.TAKEN;
        return (read(menu, "getSelectedRecipe") != null) == selected
                && stack(carried, picked ? cube : slab, sample || picked ? 1 : 0)
                && input.isEmpty() && stack(result, slab, stage == Stage.SAWN ? 2 : 0)
                && inventory.countItem(slab) == (sample ? 0 : stage == Stage.TAKEN ? 3 : 1)
                && inventory.countItem(cube) == (picked || done ? 0 : 1);
    }

    public void verify(Stage stage, AbstractContainerMenu menu, ServerPlayer player, ItemStack cursor,
                       BlockEntity tile, String version) {
        if (!matches(stage, menu, player, cursor))
            throw new IllegalStateException("Framing saw inventory or recipe mismatch at " + stage);
        if (!powered) return;
        if (stage == Stage.RESTORED) charge(tile, version);
        if (stage == Stage.SAWN) {
            int left = (int) read(tile, "getEnergy");
            if (left < 0 || left > charged || (!selfPowered && left == charged))
                throw new IllegalStateException("Saw did not spend energy " + charged + " -> " + left);
        }
    }

    private void charge(BlockEntity tile, String version) {
        try {
            boolean forge = version.equals("1.20.1");
            Object port = forge ? EnergyInput.forgePort(tile, Direction.NORTH) : read(tile, "getEnergyStorage");
            int capacity = forge ? tile.getClass().getField("ENERGY_CAPACITY").getInt(null)
                    : (int) read(tile, "getEnergyCapacity");
            int before = (int) read(tile, "getEnergy");
            // Modern FramedBlocks refills every tick in the publisher's development environment.
            // Only a production saw can show a net loss after finishing the cut.
            selfPowered = !forge && !(version.equals("1.21.1")
                    ? Class.forName("net.neoforged.fml.loading.FMLEnvironment").getField("production").getBoolean(null)
                    : Class.forName("io.github.xfacthd.framedblocks.api.util.Utils").getField("PRODUCTION").getBoolean(null));
            if (selfPowered ? before <= 0 : before != 0)
                throw new IllegalStateException("Unexpected initial saw charge " + before);
            charged = before;
            while (charged < capacity) {
                int request = capacity - charged;
                int offered = EnergyInput.insert(port, version, request, true);
                int delivered = EnergyInput.insert(port, version, request, false);
                if (delivered <= 0 || delivered > request || delivered != offered)
                    throw new IllegalStateException("Unexpected saw charge " + offered + "/" + delivered);
                charged += delivered;
            }
            if (charged == 0 || (int) read(tile, "getEnergy") != capacity) throw new IllegalStateException("Saw charge lost");
            System.out.println("FRAMING_SAW energyBefore=" + before + " charged=" + charged + " selfPowered=" + selfPowered);
        } catch (Exception error) {
            throw new IllegalStateException("Cannot supply FramedBlocks saw", error);
        }
    }
}
