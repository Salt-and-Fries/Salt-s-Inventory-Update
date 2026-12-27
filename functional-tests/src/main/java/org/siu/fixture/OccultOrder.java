package org.siu.fixture;

import java.util.List;
import java.util.Queue;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Check the Machines tab against an actual job, stopping before AI delivery. */
public final class OccultOrder {
    private static final String ROOT = "com.klikli_dev.occultism.";
    public static final int AMOUNT = 5;
    private final boolean modern;
    private final Item ore;
    private Object job;

    public OccultOrder(String version, Item ore) {
        modern = version.startsWith("26.");
        this.ore = ore;
    }

    public static boolean supported(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Block> blocks) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(ore, AMOUNT));
        player.inventoryMenu.broadcastFullState();
        OccultNetwork.place(level, pos, blocks);
        var target = pos.south(2);
        level.setBlock(target, Blocks.FURNACE.defaultBlockState(), 3);
        var furnace = level.getBlockEntity(target);
        var controller = level.getBlockEntity(pos);
        try {
            var type = SpiritFixture.registered("OccultismEntities", "DJINNI");
            var cls = Class.forName(ROOT + "common.entity.spirit.DjinniEntity");
            var worker = (TamableAnimal) cls.getConstructor(EntityType.class, Level.class).newInstance(type, level);
            worker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 1.5);
            worker.setNoAi(true);
            worker.tame(player);
            cls.getMethod("setSpiritMaxAge", int.class).invoke(worker, -1);
            var factory = SpiritFixture.registered("OccultismSpiritJobs", "MANAGE_MACHINE");
            job = factory.getClass().getMethod("create", cls.getSuperclass()).invoke(factory, worker);
            cls.getMethod("setJob", Class.forName(ROOT + "common.entity.job.SpiritJob")).invoke(worker, job);
            if (!level.addFreshEntity(worker)) throw new IllegalStateException("Cannot place the machine manager");
            var location = controller.getClass().getMethod("getLinkedStorageControllerPosition").invoke(controller);
            var ref = Class.forName(ROOT + "api.common.data.MachineReference");
            var machine = ref.getMethod("from", BlockEntity.class, BlockEntity.class).invoke(null, furnace, furnace);
            job.getClass().getMethod("setStorageControllerPosition", location.getClass()).invoke(job, location);
            job.getClass().getMethod("setManagedMachine", ref).invoke(job, machine);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot link the Djinni to its furnace", error);
        }
    }

    public boolean sample(ItemStack stack) { return stack.is(ore) && stack.getCount() == AMOUNT; }

    public boolean stored(AbstractContainerMenu menu) {
        try {
            var cache = menu.getClass().getMethod("getClientStorageCache").invoke(menu);
            if (cache == null || menu.getSlot(10).hasItem()) return false;
            var stacks = (List<?>) cache.getClass().getMethod("stacks").invoke(cache);
            return stacks.size() == 1 && sample((ItemStack) stacks.get(0));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing storage order update", error);
        }
    }

    public OccultShelf.Point machine(Object screen) {
        var slots = (List<?>) (modern ? OccultShelf.field(OccultShelf.field(screen, "machineGrid"), "slots")
            : OccultShelf.field(screen, "machineSlots"));
        if (slots == null || slots.isEmpty() || OccultShelf.field(slots.get(0), "machine") == null) return null;
        return OccultShelf.center(slots.get(0));
    }

    /** The order can advance from the queue to the active job, even with AI disabled. */
    public boolean balanced(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
                            boolean ordered) {
        var orderSlot = menu.getSlot(10).getItem();
        if (ordered ? !orderSlot.isEmpty() : !sample(orderSlot)) return false;
        if (!player.inventoryMenu.getCarried().isEmpty() || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i)
            if (player.getInventory().getItem(i).is(ore)) return false;
        try {
            var host = menu.getClass().getMethod("getStorageController").invoke(menu);
            if (host != level.getBlockEntity(pos)) return false;
            var stacks = (List<?>) host.getClass().getMethod("getStacks").invoke(host);
            int amount = 0;
            for (var stack : stacks) if (((ItemStack) stack).is(ore)) amount += ((ItemStack) stack).getCount();
            var queue = (Queue<?>) OccultShelf.field(job, "depositOrderQueue");
            var active = job.getClass().getMethod("getCurrentDepositOrder").invoke(job);
            int pending = queue.size() + (active == null ? 0 : 1);
            System.out.println("OCCULT_ORDER stock=" + amount + " input=" + orderSlot.getCount() + " pending=" + pending);
            if (!ordered) return pending == 0 && amount == 0;
            if (pending != 1 || amount != AMOUNT) return false;
            var order = active == null ? queue.element() : active;
            var comparator = OccultShelf.field(order, "comparator");
            return (int) OccultShelf.field(order, "amount") == AMOUNT
                && ((ItemStack) comparator.getClass().getMethod("getFilterStack").invoke(comparator)).is(ore);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Occultism order state", error);
        }
    }
}
