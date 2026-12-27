package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Both devices share an untyped local editor. Crafter patterns are real items,
 * requester templates are ghosts and add a batch-size field. */
public final class StepCrafterFixture {
    private static final String BASE = "com.ultramega.stepcrafter.common.";
    private static final String EDITOR = BASE + "resourceconfiguration.ResourceConfigurationScreen";
    private static final String NAME = "Copper line";
    private static final String REFINED = "com.refinedmods.refinedstorage.common.";
    public static final int REQUEST = 37;
    public static final int BATCH = 4;
    private StepCrafterFixture() {}

    public enum Device {
        CRAFTER("rs-step-pattern", 1),
        REQUESTER("rs-step", 32);

        public final String prefix;
        public final int count;

        Device(String prefix, int count) {
            this.prefix = prefix;
            this.count = count;
        }

        public void open(Runnable press) {
            if (this == CRAFTER) HostedInput.modified("SHIFT", press::run);
            else press.run();
        }

        public int remaining() { return this == CRAFTER ? 0 : count; }
    }

    public static int index(AbstractContainerMenu menu) {
        for (var slot : menu.slots) {
            if (!slot.isActive()) continue;
            String type = slot.getClass().getName();
            if (type.equals(BASE + "support.patternresource.PatternResourceSlot")
                    || type.equals(BASE + "stepmanager.StepManagerSlot")) return slot.index;
        }
        throw new IllegalStateException("Step machine has no active template");
    }

    private static Object field(Object owner, String declaringType, String name) {
        return read(owner, BASE + declaringType, name);
    }

    private static Object read(Object owner, String declaringType, String name) {
        try {
            var base = Class.forName(declaringType);
            var field = base.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No Step Crafter " + name, failure);
        }
    }

    private static Object namedField(Object owner, String name) {
        return field(owner, "support.AbstractEditableNameScreen", name);
    }

    public static EditBox searchField(Object owner) {
        return (EditBox) field(owner, "stepmanager.AbstractStepManagerScreen", "searchField");
    }

    public static boolean group(AbstractContainerMenu menu, boolean visible) {
        return menu.slots.stream().anyMatch(slot -> slot.isActive()
                && slot.getClass().getName().equals(BASE + "stepmanager.StepManagerSlot")) == visible;
    }

    public static void search(Object owner, Screen input, String version, boolean clear) {
        try {
            CreativeInput.replace(input, searchField(owner), clear ? "" : "noresult", version.equals("1.21.1"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot filter Step manager", failure);
        }
    }

    public static AbstractWidget editButton(Object owner) {
        return (AbstractWidget) namedField(owner, "editButton");
    }

    public static boolean editing(Object owner) {
        var field = (EditBox) namedField(owner, "nameField");
        return field.visible && field.isFocused() && !editButton(owner).visible;
    }

    public static void rename(Object owner, Screen input, String version) {
        try {
            boolean classic = version.equals("1.21.1");
            CreativeInput.replace(input, (EditBox) namedField(owner, "nameField"), NAME, classic);
            CreativeInput.key(input, 257, classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot rename the Step Crafter", failure);
        }
    }

    public static boolean renamed(Object owner) {
        return editButton(owner).visible && NAME.equals(((EditBox) namedField(owner, "nameField")).getValue());
    }

    public static boolean savedName(Object block) {
        try {
            return NAME.equals(((Component) block.getClass().getMethod("getDisplayName").invoke(block)).getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect saved Step Crafter name", failure);
        }
    }

    // The player supplies one log through the grid after requesting a batch.
    // The next order then has no ingredients and can be cancelled from the monitor.
    public static void attach(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
        player.inventoryMenu.broadcastFullState();
        var target = pos.south().west();
        RefinedFixture.place(player, level, target, block);
        var machine = level.getBlockEntity(target);
        try {
            var method = machine.getClass().getDeclaredMethod("getPatternResourceContainer");
            method.setAccessible(true);
            var patterns = method.invoke(machine);
            // PatternResourceSlot.set notifies the machine after storing the
            // resource. Container.setItem alone leaves its network node empty.
            var type = Class.forName(BASE + "support.patternresource.PatternResourceSlot");
            var slot = (net.minecraft.world.inventory.Slot) type.getConstructor(patterns.getClass(), int.class,
                            Component.class, int.class, int.class, net.minecraft.world.level.Level.class, boolean.class)
                    .newInstance(patterns, 0, Component.empty(), 0, 0, level, false);
            var pattern = RefinedFixture.oakPattern();
            if (!slot.mayPlace(pattern)) throw new IllegalStateException("Step machine rejected the encoded pattern");
            slot.set(pattern);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot seed Step pattern", failure);
        }
    }

    /** Server evidence on both sides of the real save. Never regenerate a missing order. */
    public static boolean restartState(ServerPlayer player, ServerLevel level, BlockPos pos, String phase) {
        var machine = level.getBlockEntity(pos.south().west());
        var inventory = player.getInventory();
        int encoded;
        try {
            var save = machine.getClass().getMethod("saveWithoutMetadata", net.minecraft.core.HolderLookup.Provider.class);
            var data = (CompoundTag) save.invoke(machine, level.registryAccess());
            encoded = taskCount(data);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect saved Step tasks", failure);
        }
        boolean pending = queued(level, pos, REQUEST);
        boolean empty = RefinedFixture.stored(level, pos, Items.OAK_PLANKS, 0);
        int planks = inventory.countItem(Items.OAK_PLANKS);
        int logs = inventory.countItem(Items.OAK_LOG);
        System.out.println("RS_STEP_RESTART phase=" + phase + " encoded=" + encoded + " pending37=" + pending
                + " storageEmpty=" + empty + " planks=" + planks + " logs=" + logs
                + " unsaved=" + level.getChunkAt(machine.getBlockPos()).isUnsaved());
        return encoded == 1 && pending && empty && planks == BATCH && logs == 0 && planks(inventory.getItem(9))
                && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }

    private static int taskCount(CompoundTag machine) {
        return machine.get("tasks") instanceof ListTag tasks ? tasks.size() : -1;
    }

    /** Flush the finished batch before Start, while the grid only shows a preview.
     * No block placement, inventory seeding or pattern writes occur before disconnect. */
    public static boolean checkpoint(ServerPlayer player, ServerLevel level, BlockPos pos) {
        level.getServer().saveEverything(true, true, true);
        return !level.getChunkAt(pos.south().west()).isUnsaved() && delivered(player, level, pos, true);
    }

    /** Read the completed save after server shutdown, before any block ticks or reconstruction. */
    public static boolean inspectSaved(WorldRestart save, BlockPos origin) {
        var pos = origin.south().west();
        var region = net.minecraft.world.level.dimension.DimensionType.getStorageFolder(Level.OVERWORLD, save.root())
                .resolve("region");
        var file = region.resolve("r." + (pos.getX() >> 9) + "." + (pos.getZ() >> 9) + ".mca");
        if (!java.nio.file.Files.isRegularFile(file)) throw new IllegalStateException("Step world region missing");
        // RegionStorageInfo was added after 1.20.1. Keep this shared fixture compilable on Forge.
        try {
            var info = Class.forName("net.minecraft.world.level.chunk.storage.RegionStorageInfo");
            var storage = Class.forName("net.minecraft.world.level.chunk.storage.RegionFileStorage");
            var constructor = storage.getDeclaredConstructor(info, java.nio.file.Path.class, boolean.class);
            constructor.setAccessible(true);
            var metadata = info.getConstructor(String.class, net.minecraft.resources.ResourceKey.class, String.class)
                    .newInstance("steps", Level.OVERWORLD, "chunk");
            try (var regions = (AutoCloseable) constructor.newInstance(metadata, region, false)) {
                var chunk = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
                var data = (CompoundTag) storage.getMethod("read", ChunkPos.class).invoke(regions, chunk);
                if (data != null && data.get("block_entities") instanceof ListTag entities) {
                    for (var entry : entities) {
                        if (entry instanceof CompoundTag machine && IntTag.valueOf(pos.getX()).equals(machine.get("x"))
                                && IntTag.valueOf(pos.getY()).equals(machine.get("y"))
                                && IntTag.valueOf(pos.getZ()).equals(machine.get("z"))) {
                            var amount = machine.get("tasks") instanceof ListTag tasks && tasks.size() == 1
                                    && tasks.get(0) instanceof CompoundTag task ? task.get("amount") : null;
                            System.out.println("RS_STEP_RESTART phase=disk encoded=" + taskCount(machine) + " amount=" + amount);
                            return net.minecraft.nbt.LongTag.valueOf(REQUEST).equals(amount);
                        }
                    }
                }
                throw new IllegalStateException("Step machine missing from saved chunk");
            }
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot inspect saved Step machine", failure);
        }
    }

    public static boolean queued(ServerLevel level, BlockPos pos, int pending) {
        var machine = level.getBlockEntity(pos.south().west());
        var node = read(machine, REFINED + "api.support.network.AbstractNetworkNodeContainerBlockEntity", "mainNetworkNode");
        try {
            var tasks = (List<?>) node.getClass().getMethod("getTasks").invoke(node);
            if (pending == 0) return tasks.isEmpty();
            if (tasks.size() != 1) return false;
            var task = tasks.get(0);
            var key = task.getClass().getMethod("getResource").invoke(task);
            return key.getClass().getMethod("item").invoke(key) == Items.OAK_PLANKS
                    && (long) task.getClass().getMethod("getAmount").invoke(task) == pending;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Step tasks", failure);
        }
    }

    /** Inspect the amount visible to the player before clicking the offered planks. */
    public static boolean completed(AbstractContainerMenu menu) {
        try {
            var repository = menu.getClass().getMethod("getRepository").invoke(menu);
            var view = (List<?>) repository.getClass().getMethod("getViewList").invoke(repository);
            if (view.size() != 1) return false;
            var type = Class.forName(REFINED + "api.grid.view.GridResource");
            var storage = Class.forName("com.refinedmods.refinedstorage.api.resource.repository.ResourceRepository");
            return (long) type.getMethod("getAmount", storage).invoke(view.get(0), repository) == BATCH;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Step output", failure);
        }
    }

    public static boolean planks(ItemStack stack) {
        return stack.is(Items.OAK_PLANKS) && stack.getCount() == BATCH;
    }

    public static boolean delivered(ServerPlayer player, ServerLevel level, BlockPos pos, boolean withdrawn) {
        var stack = player.getInventory().getItem(9);
        return queued(level, pos, 0) && (withdrawn ? planks(stack) : stack.isEmpty())
                && player.inventoryMenu.getCarried().isEmpty() && player.containerMenu.getCarried().isEmpty()
                && RefinedFixture.stored(level, pos, Items.OAK_PLANKS, withdrawn ? 0 : BATCH);
    }

    public static void request(Runnable press) {
        HostedInput.modified("ALT", press::run);
    }

    public static boolean preview(Object screen) {
        return screen != null && screen.getClass().getName().equals(BASE + "stepcrafter.preview.StepCraftingPreviewScreen");
    }

    private static void click(AbstractWidget widget, BiConsumer<Integer, Integer> press) {
        if (!widget.visible || !widget.active) throw new IllegalStateException("Inactive " + widget.getClass().getName());
        press.accept(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
    }

    public static void amount(Screen screen, String version, int amount, BiConsumer<Integer, Integer> press) {
        var box = (EditBox) read(screen, REFINED + "support.amount.AbstractAmountScreen", "amountField");
        click(box, press);
        try {
            CreativeInput.replace(screen, box, Integer.toString(amount), version.equals("1.21.1"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Step request", failure);
        }
    }

    public static void start(Screen screen, BiConsumer<Integer, Integer> press) {
        click((AbstractWidget) read(screen, REFINED + "support.amount.AbstractAmountScreen", "confirmButton"), press);
    }

    public static void dismiss(Screen screen, BiConsumer<Integer, Integer> press) {
        click((AbstractWidget) read(screen, REFINED + "support.amount.AbstractAmountScreen", "cancelButton"), press);
    }

    public static boolean monitor(AbstractContainerMenu menu, boolean pending) {
        var tasks = (List<?>) field(menu, "stepcrafter.stepcraftingmonitor.AbstractStepCraftingMonitorContainerMenu", "tasks");
        return tasks.size() == (pending ? 1 : 0);
    }

    public static AbstractWidget cancel(Object screen) {
        var button = (AbstractWidget) field(screen, "stepcrafter.stepcraftingmonitor.StepCraftingMonitorScreen", "cancelButton");
        if (!button.visible || !button.active) throw new IllegalStateException("Cannot cancel the current task");
        return button;
    }

    public static boolean editor(Object screen) {
        return screen != null && screen.getClass().getName().equals(EDITOR);
    }

    public static boolean template(AbstractContainerMenu menu, Device device) {
        if (device == Device.REQUESTER) return RefinedFixture.filter(menu, index(menu), true);
        var stack = menu.getSlot(index(menu)).getItem();
        return stack.getCount() == 1 && net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(stack.getItem()).toString().equals("refinedstorage:pattern");
    }

    public static boolean configured(AbstractContainerMenu menu, Device device) {
        if (!template(menu, device)) return false;
        var slot = menu.getSlot(index(menu));
        try {
            return (long) slot.getClass().getMethod("getMinAmount").invoke(slot) == 11
                    && (long) slot.getClass().getMethod("getMaxAmount").invoke(slot) == 48
                    && (device == Device.CRAFTER || (long) slot.getClass().getMethod("getBatchSize").invoke(slot) == 7);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Step settings", failure);
        }
    }

    public static boolean stored(ServerPlayer player, AbstractContainerMenu menu, Device device) {
        var stack = player.getInventory().getItem(9);
        return configured(menu, device) && (device == Device.CRAFTER ? stack.isEmpty() :
                stack.is(Items.STONE) && stack.getCount() == device.count)
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    private static AbstractWidget press(Object screen, String name, BiConsumer<Integer, Integer> click)
            throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField(name);
        field.setAccessible(true);
        var widget = (AbstractWidget) field.get(screen);
        click(widget, click);
        return widget;
    }

    public static void edit(Object dialog, String version, Device device, BiConsumer<Integer, Integer> click) {
        var screen = (Screen) dialog;
        boolean classic = version.equals("1.21.1");
        try {
            CreativeInput.replace(screen, (EditBox) press(screen, "minAmountField", click), "11", classic);
            CreativeInput.replace(screen, (EditBox) press(screen, "maxAmountField", click), "48", classic);
            if (device == Device.REQUESTER)
                CreativeInput.replace(screen, (EditBox) press(screen, "batchSizeField", click), "7", classic);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit Step thresholds", failure);
        }
    }

    public static void confirm(Object screen, BiConsumer<Integer, Integer> click) {
        try {
            press(screen, "confirmButton", click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot confirm Step thresholds", failure);
        }
    }
}
