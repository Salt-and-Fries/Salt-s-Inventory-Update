package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Uses a real controller and adjacent 1k store on both clients. */
public final class RefinedFixture {
    private RefinedFixture() {}

    public static String menu(String label) {
        if (label.equals("rs-preview-grid")) return "refinedstorage:grid";
        if (label.equals("rs-classic-transmitter")) return "creativewirelesstransmitter:creative_wireless_transmitter";
        if (label.equals("rs-interdimensional")) return "interdimensionalwirelesstransmitter:interdimensional_wireless_transmitter";
        if (label.startsWith("rs-worn-")) return "refinedstorage:" + RefinedGear.kind(label);
        if (label.startsWith("rs-chemical-")) return "refinedstorage_mekanism_integration:chemical_storage_block";
        if (label.startsWith("rs-type-")) return "refinedtypes:" + label.substring("rs-type-".length()) + "_storage_block";
        if (label.startsWith("rs-step_")) return "stepcrafter:" + label.substring(3);
        if (label.startsWith("rs-classic-cable-")) return "cabletiers:" + label.substring("rs-classic-cable-".length());
        if (label.startsWith("rs-classic-extra-")) return "extrastorage:" + label.substring("rs-classic-extra-".length());
        if (label.startsWith("rs-classic-disks-")) return "extradisks:" + label.substring("rs-classic-disks-".length());
        if (label.equals("rs-classic-wireless_universal_grid")) return "refinedstorage:grid";
        if (label.startsWith("rs-classic-") && label.endsWith("_upgrade"))
            return "rsinsertexportupgrade:" + label.substring("rs-classic-".length());
        if (label.startsWith("rs-cable-")) return "cabletiers:" + label.substring("rs-cable-".length());
        if (label.startsWith("rs-extra-")) return "extrastorage:" + label.substring("rs-extra-".length());
        if (label.startsWith("rs-disks-")) return "refinedstorage:" + label.substring(label.indexOf('_') + 1);
        if (label.equals("rs-wireless_universal_grid")) return "refinedstorage:wireless_grid";
        if (label.startsWith("rs-classic-")) {
            String block = label.substring("rs-classic-".length());
            return "refinedstorage:" + switch (block) {
                case "1k_storage_block" -> "storage_block";
                case "64k_fluid_storage_block" -> "fluid_storage_block";
                case "crafting_grid", "pattern_grid", "fluid_grid", "portable_grid", "portable_grid_item",
                        "wireless_grid", "wireless_fluid_grid" -> "grid";
                default -> block;
            };
        }
        if (label.equals(CRAFTING) || label.equals(RefinedGear.QUARTZ)) return "refinedstorage_quartz_arsenal:wireless_crafting_grid";
        if (label.equals("rs-network_energizer")) return "refinedtypes:network_energizer";
        if (label.startsWith("rs-flow_")) return "refinedflowanalytics:" + label.substring(3);
        return "refinedstorage:" + switch (label) {
            case "rs-portable_grid" -> "portable_grid_block";
            case "rs-1k_storage_block" -> "item_storage_block";
            case "rs-64b_fluid_storage_block" -> "fluid_storage_block";
            default -> label.substring(3);
        };
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String block,
                               Function<String, Block> lookup) {
        player.getInventory().clearContent();
        if (block.equals("stepcrafter:step_crafter")) player.getInventory().setItem(9, oakPattern());
        if (block.equals("refinedstorage:grid") || block.equals("refinedstorage:detector") || block.equals("stepcrafter:step_requester")
                || block.equals("cabletiers:elite_importer") || block.equals("extrastorage:advanced_importer")
                || block.equals("extrastorage:advanced_exporter"))
            player.getInventory().setItem(9, new ItemStack(Items.STONE, 32));
        if (block.equals("cabletiers:elite_interface")
                && lookup.apply(block).getClass().getName().equals("com.ultramega.cabletiers.blocks.TieredInterfaceBlock"))
            player.getInventory().setItem(9, new ItemStack(Items.STONE, 32));
        player.inventoryMenu.broadcastChanges();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        if (!block.equals("refinedstorage:controller")) {
            place(player, level, pos.south(), lookup.apply("refinedstorage:creative_controller"));
            place(player, level, pos.south(2), lookup.apply("refinedstorage:1k_storage_block"));
        } else {
            level.setBlock(pos.south(), Blocks.AIR.defaultBlockState(), 3);
        }
        if (block.equals("refinedflowanalytics:flow_grid"))
            place(player, level, pos.south().west(), lookup.apply("refinedstorage:grid"));
        // Step managers discover adjacent machines on their powered network.
        if (block.equals("stepcrafter:step_crafter_manager") || block.equals("stepcrafter:step_requester_manager")) {
            place(player, level, pos.south().east(), lookup.apply(block.substring(0, block.length() - "_manager".length())));
        }
        var machine = lookup.apply(block);
        if (block.equals(menu("rs-interdimensional"))) {
            attachTransmitter(player, level, pos, machine);
        } else {
            place(player, level, pos, machine);
        }
    }

    private static void attachTransmitter(ServerPlayer player, ServerLevel level, BlockPos pos, Block machine) {
        attachTransmitter(player, level, pos, machine, Direction.NORTH);
    }

    static void attachTransmitter(ServerPlayer player, ServerLevel level, BlockPos pos, Block machine, Direction face) {
        // Only the support face connects. Aim at the controller, not the new antenna.
        var support = pos.relative(face.getOpposite());
        var hit = new BlockHitResult(Vec3.atCenterOf(support), face, support, false);
        var click = new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        var state = machine.getStateForPlacement(new net.minecraft.world.item.context.BlockPlaceContext(click));
        if (state == null) throw new IllegalStateException("Could not attach transmitter to controller");
        level.setBlock(pos, state, 3);
        machine.setPlacedBy(level, pos, state, player, new ItemStack(machine.asItem()));
    }

    /** RS1 tests the connector shape, not just the block. These ports were
     * placed on a support below. Aim at the exposed top of the bottom head. */
    public static BlockHitResult blockHit(String label, BlockPos pos) {
        if (label.startsWith("rs-classic-cable-") || label.startsWith("rs-classic-extra-"))
            label = "rs-classic-" + label.substring(label.lastIndexOf('_') + 1);
        return switch (label) {
            case "rs-classic-importer", "rs-classic-exporter", "rs-classic-external_storage",
                    "rs-classic-constructor", "rs-classic-destructor" -> new BlockHitResult(
                    new Vec3(pos.getX() + .25, pos.getY() + .125, pos.getZ() + .5), Direction.UP, pos, false);
            default -> new BlockHitResult(new Vec3(pos.getX() + .5, pos.getY() + .5, pos.getZ()),
                    Direction.NORTH, pos, false);
        };
    }

    public static final String PREVIEW = "rs-monitor-preview";
    public static final String PREVIEW_MENU = "refinedstorage:autocrafting_storage_monitor";

    static Object field(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (var candidate : type.getDeclaredFields()) {
                if (!candidate.getName().equals(name)) continue;
                try {
                    candidate.setAccessible(true);
                    return candidate.get(owner);
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException("Cannot read " + name, failure);
                }
            }
        }
        throw new IllegalStateException("Missing " + name + " in " + owner.getClass().getName());
    }

    /** Encode oak log to oak planks with a fresh pattern ID for each machine. */
    static ItemStack oakPattern() {
        try {
            String prefix = "com.refinedmods.refinedstorage.";
            String craft = prefix + "common.autocrafting.";
            var type = Class.forName(craft + "patterngrid.PatternType");
            var grid = Class.forName(craft + "patterngrid.PatternGridBlockEntity");
            var pattern = (ItemStack) grid.getMethod("createPatternStack", type)
                    .invoke(null, type.getField("CRAFTING").get(null));
            var input = Class.forName("net.minecraft.world.item.crafting.CraftingInput");
            var positioned = Class.forName(input.getName() + "$Positioned");
            var log = input.getMethod("of", int.class, int.class, List.class)
                    .invoke(null, 1, 1, List.of(new ItemStack(Items.OAK_LOG)));
            var state = Class.forName(craft + "CraftingPatternState").getConstructor(boolean.class, positioned)
                    .newInstance(false, positioned.getConstructor(input, int.class, int.class).newInstance(log, 0, 0));
            var types = Class.forName(prefix + "common.content.DataComponents");
            var component = types.getMethod("getCraftingPatternState").invoke(types.getField("INSTANCE").get(null));
            ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                    .invoke(pattern, component, state);
            return pattern;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to encode oak planks", failure);
        }
    }

    /** Deliberately leave the ingredients missing, so Start must remain disabled. */
    public static void attachCrafter(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Block> lookup) {
        place(player, level, pos.south().east(), lookup.apply("refinedstorage:autocrafter"));
        try {
            var pattern = oakPattern();
            var crafter = level.getBlockEntity(pos.south().east());
            var patterns = crafter.getClass().getDeclaredMethod("getPatternContainer");
            patterns.setAccessible(true);
            ((net.minecraft.world.Container) patterns.invoke(crafter)).setItem(0, pattern);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to install the oak recipe", failure);
        }
    }

    /** A Storage Monitor only opens this dialog for an out-of-stock craftable filter. */
    public static void preparePreview(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Block> lookup) {
        attachCrafter(player, level, pos, lookup);
        try {
            String prefix = "com.refinedmods.refinedstorage.";
            var monitor = level.getBlockEntity(pos);
            var filter = monitor.getClass().getDeclaredField("filter");
            filter.setAccessible(true);
            var owner = filter.get(monitor);
            var contents = owner.getClass().getMethod("getFilterContainer").invoke(owner);
            var planks = Class.forName(prefix + "common.support.resource.ItemResource").getConstructor(Item.class)
                    .newInstance(Items.OAK_PLANKS);
            var amount = Class.forName(prefix + "api.resource.ResourceAmount");
            var key = Class.forName(prefix + "api.resource.ResourceKey");
            contents.getClass().getMethod("set", int.class, amount)
                    .invoke(contents, 0, amount.getConstructor(key, long.class).newInstance(planks, 1L));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to configure the storage monitor pattern", failure);
        }
    }

    public static void requestPreview(ServerPlayer player, ServerLevel level, BlockPos pos) {
        try {
            var monitor = level.getBlockEntity(pos);
            monitor.getClass().getMethod("extract", ServerPlayer.class).invoke(monitor, player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected a storage monitor", failure);
        }
    }

    public static boolean previewReady(AbstractContainerMenu menu) {
        if (!menu.getClass().getSimpleName().equals("AutocraftingStorageMonitorContainerMenu")) return false;
        try {
            var current = menu.getClass().getSuperclass().getDeclaredMethod("getCurrentRequest");
            current.setAccessible(true);
            var request = current.invoke(menu);
            for (String getter : List.of("getPreview", "getTreePreview")) {
                var result = request.getClass().getDeclaredMethod(getter);
                result.setAccessible(true);
                if (result.invoke(request) != null) return true;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected an autocrafting preview", failure);
        }
    }

    public static final String CRAFTING = "rs-wireless_crafting_grid";
    public static final List<Upgrade> UPGRADES =
            List.of(new Upgrade("insert", 0), new Upgrade("export", 1), new Upgrade("magnet", 2),
                    new Upgrade("block_picker", 3));

    public record Upgrade(String name, int index) {
        public String id() { return "rsinsertexportupgrade:" + name + "_upgrade"; }
        public String label() { return "rs-" + name; }
        public String action() { return index == 0 ? "rs-upgrade" : label(); }
        public boolean magnet() { return name.equals("magnet"); }
        public boolean picker() { return name.equals("block_picker"); }
        public int source() { return 9 + index; }

        public net.minecraft.world.inventory.Slot socket(AbstractContainerMenu menu) {
            return menu.slots.stream().filter(slot -> slot.x == 204 && slot.y == 6 + 18 * index
                    && slot.getClass().getSimpleName().equals("UpgradeSlot")).findFirst().orElseThrow();
        }

        public AbstractWidget button(AbstractContainerScreen<?> owner) {
            for (var child : owner.children()) {
                if (!(child instanceof AbstractWidget widget) || !widget.visible) continue;
                if (picker() && widget.getClass().getSimpleName().equals("BlockPickerAmountSideButtonWidget"))
                    return widget;
                if (!widget.getClass().getSimpleName().equals("UpgradeSideButtonWidget")) continue;
                try {
                    var type = widget.getClass().getDeclaredField("type");
                    type.setAccessible(true);
                    if (((Enum<?>) type.get(widget)).name().equalsIgnoreCase(name)) return widget;
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Expected an upgrade type", failure);
                }
            }
            throw new IllegalStateException("Missing " + name + " upgrade action");
        }

        public boolean selected(Object screen) {
            try {
                if (magnet()) {
                    var menu = ((AbstractContainerScreen<?>) screen).getMenu();
                    var type = menu.getClass().getField("TO_NETWORK").get(null);
                    var properties = Class.forName("com.refinedmods.refinedstorage.common.support.AbstractBaseContainerMenu")
                            .getDeclaredField("propertyMap");
                    properties.setAccessible(true);
                    var property = ((java.util.Map<?, ?>) properties.get(menu)).get(type);
                    return ((net.minecraft.world.inventory.DataSlot) property).get() == 1;
                }
                var field = screen.getClass().getDeclaredField("selectedInventorySlots");
                field.setAccessible(true);
                return ((int[]) field.get(screen))[9] == 1;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Expected a wireless selection editor", failure);
            }
        }

        public boolean stored(AbstractContainerMenu menu, Item item) {
            var stack = socket(menu).getItem();
            if (!stack.is(item) || stack.getCount() != 1) return false;
            try {
                String prefix = "com.ultramega.refinedwirelessupgrades.common.menu.";
                if (magnet()) {
                    var config = Class.forName(prefix + "MagnetConfiguration");
                    return (boolean) config.getMethod("getOption", ItemStack.class, String.class)
                            .invoke(null, stack, "ToNetwork");
                }
                var config = Class.forName(prefix + "UpgradeConfiguration");
                if (picker()) return (int) config.getMethod("getBlockPickerAmount", ItemStack.class).invoke(null, stack) == 11;
                var selected = config.getMethod("getSelectedInventorySlots", ItemStack.class);
                return ((int[]) selected.invoke(null, stack))[9] == 1;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Expected wireless upgrade selection storage", failure);
            }
        }
    }

    public static boolean pickerAmount(Object dialog, int value) {
        return dialog instanceof Screen screen && screen.getClass().getSimpleName().equals("BlockPickerAmountScreen")
                && screen.children().stream().anyMatch(widget -> widget instanceof EditBox box && box.visible
                        && box.getValue().equals(Integer.toString(value)));
    }

    public static void pickerIncrement(Object dialog, String version, int increment) {
        var screen = (Screen) dialog;
        var button = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(w -> w.getMessage().getString().equals("+" + increment)).findFirst().orElseThrow();
        clickPicker(screen, version, button);
    }

    public static void pickerConfirm(Object dialog, String version) {
        try {
            var button = Class.forName("com.refinedmods.refinedstorage.common.support.amount.AbstractAmountScreen")
                    .getDeclaredField("confirmButton");
            button.setAccessible(true);
            clickPicker((Screen) dialog, version, (AbstractWidget) button.get(dialog));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing block picker confirm button", failure);
        }
    }

    private static void clickPicker(Screen screen, String version, AbstractWidget widget) {
        if (!widget.visible || !widget.active) throw new IllegalStateException("Inactive block picker control");
        HostedInput.click(screen, version, widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0);
    }

    public static AbstractWidget magnetTarget(AbstractContainerScreen<?> owner) {
        return owner.children().stream().filter(child -> child instanceof AbstractWidget widget && widget.visible
                        && widget.getClass().getSimpleName().equals("MagnetOptionSideButtonWidget"))
                .map(AbstractWidget.class::cast).findFirst().orElseThrow();
    }

    public static net.minecraft.world.inventory.Slot classicFilter(AbstractContainerMenu menu) {
        for (var slot : menu.slots)
            if (slot.getClass().getName().equals("com.ultramega.cabletiers.container.slot.TieredFilterSlot"))
                return slot;
        throw new IllegalStateException("Missing Forge interface export filter");
    }

    public static boolean classicAmount(AbstractContainerMenu menu, int amount) {
        var stack = classicFilter(menu).getItem();
        return stack.is(Items.STONE) && stack.getCount() == amount;
    }

    public static boolean classicUpgrade(String label) {
        return label.equals("rs-classic-insert_upgrade") || label.equals("rs-classic-export_upgrade");
    }

    public static net.minecraft.world.inventory.Slot classicSelector(AbstractContainerMenu menu) {
        for (var slot : menu.slots)
            if (slot.getClass().getName().equals("com.ultramega.rsinsertexportupgrade.container.UpgradePlayerSlot"))
                return slot;
        throw new IllegalStateException("Missing Forge inventory selector");
    }

    public static boolean classicSelected(ItemStack stack) {
        try {
            var type = stack.getItem().getClass();
            var slots = (int[]) type.getMethod("getSelectedInventorySlots", ItemStack.class).invoke(null, stack);
            if (slots.length != 36 || slots[0] != 1) return false;
            for (int i = 1; i < slots.length; ++i) if (slots[i] != 0) return false;
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Forge upgrade selector state", failure);
        }
    }

    public static boolean wireless(String label) {
        if (label.startsWith("rs-worn-")) return RefinedGear.kind(label).startsWith("wireless_");
        return label.startsWith("rs-classic-wireless_")
                || label.startsWith("rs-wireless_") && !label.equals("rs-wireless_transmitter");
    }

    public static void prepareHeld(ServerPlayer player, ServerLevel level, BlockPos pos, Item item,
                                   Function<String, Block> lookup) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        place(player, level, pos.south(), lookup.apply("refinedstorage:creative_controller"));
        place(player, level, pos.south(2), lookup.apply("refinedstorage:1k_storage_block"));
        place(player, level, pos, lookup.apply("refinedstorage:wireless_transmitter"));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static void bind(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, -0.5), Direction.NORTH, pos, false));
    }

    public static boolean bound(ItemStack item) {
        try {
            String type = item.getItem().getClass().getName();
            if (type.startsWith("com.refinedmods.refinedstorage.item.") || type.startsWith("com.ultramega.universalgrid.item."))
                return (boolean) item.getItem().getClass().getMethod("isValid", ItemStack.class).invoke(null, item);
            return (boolean) item.getItem().getClass().getMethod("isBound", ItemStack.class).invoke(item.getItem(), item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected a bindable wireless item", failure);
        }
    }

    private static boolean classicBlock(Block block) {
        // Add-ons derive their own machines from the same Forge network-node base classes.
        for (Class<?> type = block.getClass(); type != Block.class; type = type.getSuperclass())
            if (type.getName().startsWith("com.refinedmods.refinedstorage.block.")) return true;
        return false;
    }

    static void place(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        if (block == null || block == Blocks.AIR) throw new IllegalStateException("Missing Refined Storage block");
        if (level.getBlockState(pos).is(block)) return;
        if (block.getClass().getName().equals("com.refinedmods.refinedstorage.common.networking.WirelessTransmitterBlock")) {
            attachTransmitter(player, level, pos, block);
            return;
        }
        boolean classicAntenna = block.getClass().getName().equals(
                "com.ultramega.creativewirelesstransmitter.block.CreativeWirelessTransmitterBlock");
        if (classicAntenna || classicBlock(block)) {
            // RS 1.12.4 discovers new network nodes in Forge's EntityPlaceEvent.
            // Direct setBlock bypasses that event, leaving a disconnected manager.
            var support = pos.below();
            // The remote antenna is mounted directly on its controller.
            if (!classicAntenna || level.getBlockState(support).isAir()) {
                // A powered tiered destructor mines the support below it. Keep
                // the shared network empty for the later wireless deposit.
                boolean destructor = block.getClass().getName().equals("com.ultramega.cabletiers.blocks.TieredDestructorBlock");
                level.setBlock(support, (destructor ? Blocks.BEDROCK : Blocks.DIRT).defaultBlockState(), 3);
            }
            var hit = new BlockHitResult(new Vec3(pos.getX() + .5, pos.getY(), pos.getZ() + .5),
                    Direction.UP, support, false);
            var previous = player.getMainHandItem();
            var pose = player.getPose();
            boolean crouching = player.isShiftKeyDown();
            try {
                // Portable grid opens the held screen unless placed while crouching.
                player.setShiftKeyDown(true);
                player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
                var stack = new ItemStack(block.asItem());
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                if (!level.getBlockState(pos).is(block)) throw new IllegalStateException("Could not place " + block);
            } finally {
                player.setItemInHand(InteractionHand.MAIN_HAND, previous);
                player.setPose(pose);
                player.setShiftKeyDown(crouching);
            }
            return;
        }
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
    }

    public static boolean active(AbstractContainerScreen<?> screen, boolean populated) {
        return active(screen, populated, true);
    }

    public static boolean active(AbstractContainerScreen<?> screen, boolean populated, boolean expectedActive) {
        var menu = screen.getMenu();
        try {
            if (menu.getClass().getName().equals("com.refinedmods.refinedstorage.container.GridContainerMenu")) {
                var grid = screen.getClass().getMethod("getGrid").invoke(screen);
                if (!(boolean) grid.getClass().getMethod("isGridActive").invoke(grid)) return false;
                var view = screen.getClass().getMethod("getView").invoke(screen);
                var stacks = (List<?>) view.getClass().getMethod("getStacks").invoke(view);
                return stacks.size() == (populated ? 1 : 0);
            }
            if ((boolean) menu.getClass().getMethod("isActive").invoke(menu) != expectedActive) return false;
            var repository = menu.getClass().getMethod("getRepository").invoke(menu);
            var view = (List<?>) repository.getClass().getMethod("getViewList").invoke(repository);
            return view.size() == (populated ? 1 : 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Refined Storage grid repository", failure);
        }
    }

    public static String priorityProbe(String label) {
        if (label.equals("rs-1k_storage_block") || label.equals("rs-classic-1k_storage_block"))
            return "rs-priority";
        boolean addon = label.startsWith("rs-type-") || label.startsWith("rs-extra-block_") || label.startsWith("rs-disks-")
                || label.startsWith("rs-classic-extra-block_")
                || label.startsWith("rs-classic-disks-") && !label.contains("-infinite");
        return addon ? label + "-priority" : null;
    }

    public static Object classicPriorityKey(AbstractContainerMenu menu) {
        try {
            // The Forge addons inherit StorageScreen but publish their own parameters.
            Object owner = menu.getClass().getMethod("getBlockEntity").invoke(menu);
            return owner.getClass().getField("PRIORITY").get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve the storage block priority", failure);
        }
    }

    public static boolean priority(AbstractContainerMenu menu, int expected) {
        try {
            if (menu.getClass().getSuperclass().getName().equals("com.refinedmods.refinedstorage.container.BaseContainerMenu")) {
                if (menu.getClass().getMethod("getPlayer").invoke(menu) instanceof ServerPlayer) {
                    var block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
                    var node = block.getClass().getMethod("getNode").invoke(block);
                    return (int) node.getClass().getMethod("getPriority").invoke(node) == expected;
                }
                var parameter = classicPriorityKey(menu);
                return (int) parameter.getClass().getMethod("getValue").invoke(parameter) == expected;
            }
            String root = "com.refinedmods.refinedstorage.common.";
            var properties = Class.forName(root + "support.AbstractBaseContainerMenu").getDeclaredField("propertyMap");
            properties.setAccessible(true);
            var map = (java.util.Map<?, ?>) properties.get(menu);
            var types = Class.forName(root + "storage.StoragePropertyTypes");
            // ServerProperty.getValue() is intentionally unsupported. DataSlot.get()
            // observes the live backing supplier and the client's last synchronized integer.
            for (String field : List.of("INSERT_PRIORITY", "EXTRACT_PRIORITY")) {
                var property = (net.minecraft.world.inventory.DataSlot) map.get(types.getField(field).get(null));
                if (property.get() != expected) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Refined Storage priorities", failure);
        }
    }

    public static final List<String> PATTERNS = List.of("processing", "stonecutter", "smithing", "crafting");
    public static final String FLUID_PATTERN = "refinedfluidsubstitution:fluid_substitution_pattern";

    public static void insertFluidMedia(AbstractContainerMenu menu, Item blank) {
        var input = menu.getSlot(40);
        var pattern = new ItemStack(blank);
        if (!input.mayPlace(pattern) || input.hasItem() || menu.getSlot(41).hasItem())
            throw new IllegalStateException("Pattern Grid rejected empty fluid media");
        input.set(pattern);
    }

    /** The native reference seeds the ghost recipe. On SIU the JEI button must replace all nine iron inputs. */
    public static void prepareFluidPattern(AbstractContainerMenu menu, Item blank) {
        insertFluidMedia(menu, blank);
        for (int i = 42; i < 51; ++i) menu.getSlot(i).set(ItemStack.EMPTY);
        menu.getSlot(42).set(new ItemStack(Items.WATER_BUCKET));
        menu.getSlot(43).set(new ItemStack(Items.SPONGE));
    }

    public static AbstractWidget encodePatternButton(AbstractContainerScreen<?> owner) {
        try {
            var button = owner.getClass().getDeclaredField("createPatternButton");
            button.setAccessible(true);
            return (AbstractWidget) button.get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Pattern Grid encoder", failure);
        }
    }

    public static boolean fluidInputs(AbstractContainerMenu menu) {
        return menu.getSlot(42).getItem().is(Items.WATER_BUCKET) && menu.getSlot(43).getItem().is(Items.SPONGE)
                && menu.slots.subList(44, 51).stream().noneMatch(slot -> slot.hasItem());
    }

    public static boolean fluidPatternReady(AbstractContainerScreen<?> owner) {
        return owner.getMenu().getSlot(51).getItem().is(Items.WET_SPONGE) && encodePatternButton(owner).active;
    }

    public static boolean fluidPattern(AbstractContainerMenu menu, Item pattern, net.minecraft.world.level.Level level) {
        var stack = menu.getSlot(41).getItem();
        if (!stack.is(pattern) || stack.getCount() != 1 || menu.getSlot(40).hasItem()) return false;
        try {
            var type = Class.forName("com.ultramega.refinedfluidsubstitution.common.fluidsubstitutionpattern.FluidSubstitutionPatternResolver");
            var resolved = ((java.util.Optional<?>) type.getMethod("resolve", ItemStack.class, net.minecraft.world.level.Level.class)
                    .invoke(null, stack, level)).orElseThrow();
            var substitutions = (List<?>) resolved.getClass().getMethod("substitutions").invoke(resolved);
            if (substitutions.size() != 1) return false;
            var entry = substitutions.get(0);
            return (int) entry.getClass().getMethod("slot").invoke(entry) == 0 && fluidInputs(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing substitution metadata on encoded pattern", failure);
        }
    }

    public static AbstractWidget patternButton(AbstractContainerScreen<?> screen, String mode) {
        int index = (PATTERNS.indexOf(mode) + 1) % PATTERNS.size();
        var buttons = screen.children().stream().filter(child -> child instanceof AbstractWidget widget
                        && widget.visible && widget.getClass().getSimpleName().equals("PatternTypeButton"))
                .map(AbstractWidget.class::cast).sorted(java.util.Comparator.comparingInt(AbstractWidget::getY)).toList();
        if (buttons.size() != 4) throw new IllegalStateException("Expected four pattern selectors");
        return buttons.get(index);
    }

    public static boolean pattern(AbstractContainerMenu menu, String mode) {
        // Both releases order 36 player slots, four smithing slots, two pattern slots,
        // nine crafting inputs and result, processing matrices, then the stonecutter.
        if (menu.slots.size() < 54 || !PATTERNS.contains(mode)) return false;
        for (int i = 36; i < 52; ++i) {
            boolean expected = i < 40 ? mode.equals("smithing") : i < 42 || mode.equals("crafting");
            if (menu.getSlot(i).isActive() != expected) return false;
        }
        // Processing has scrollable rows. Its first cell is always in view on entry.
        return menu.getSlot(52).isActive() == mode.equals("processing")
                && menu.getSlot(menu.slots.size() - 1).isActive() == mode.equals("stonecutter");
    }

    public static int cableFilter(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.getClass().getSimpleName().equals("AdvancedResourceSlot"))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Cable Tiers filter")).index;
    }

    public static AbstractWidget tagControl(Object dialog, boolean confirm) {
        var screen = (AbstractContainerScreen<?>) dialog;
        return screen.children().stream().filter(child -> child instanceof AbstractWidget widget && widget.visible
                        && widget.active && (confirm ? widget.getHeight() == 20 && widget.getMessage().getString().equals("Done")
                        : widget.getClass().getSimpleName().equals("CheckboxWidget")))
                .map(AbstractWidget.class::cast).findFirst().orElseThrow(() ->
                        new IllegalStateException("Missing tag " + (confirm ? "confirmation" : "checkbox")));
    }

    public static boolean tagSelected(Object dialog) {
        try {
            var checkbox = tagControl(dialog, false);
            return Boolean.TRUE.equals(checkbox.getClass().getMethod("isSelected").invoke(checkbox));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cable Tiers checkbox state unavailable", failure);
        }
    }

    public static boolean tagged(AbstractContainerMenu menu) {
        try {
            return menu.getClass().getMethod("getTagFilter", int.class).invoke(menu, cableFilter(menu)) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cable Tiers tag not available", failure);
        }
    }

    public static boolean advancedFilter(String label) {
        return label.startsWith("rs-extra-advanced_") || label.startsWith("rs-classic-extra-advanced_");
    }

    public static int filterIndex(String label) {
        // Exercise the far corner of both rows. Classic has four upgrade
        // sockets first, followed by alternating item and fluid filters.
        if (!advancedFilter(label)) return 0;
        return label.startsWith("rs-classic-") ? 4 + 17 * 2 : 17;
    }

    public static boolean filter(AbstractContainerMenu menu, String label, boolean populated) {
        if (!advancedFilter(label)) return filter(menu, 0, populated);
        boolean classic = label.startsWith("rs-classic-");
        for (int i = 0; i < 18; i++) {
            var slot = menu.getSlot(classic ? 4 + 2 * i : i);
            if (slot.x != 8 + 18 * (i % 9) || slot.y != 20 + 18 * (i / 9)) return false;
            boolean filled = populated && i == 17;
            if (classic) {
                if (!slot.getClass().getSimpleName().equals("FilterSlot")) return false;
                if (filled ? !slot.getItem().is(Items.STONE) || slot.getItem().getCount() != 1 : slot.hasItem()) return false;
            } else if (!filter(menu, i, filled)) return false;
        }
        return true;
    }

    public static boolean filterCustody(ServerPlayer player, ItemStack carried, boolean populated) {
        var source = player.getInventory().getItem(9);
        var stock = populated ? carried : source;
        return stock.is(Items.STONE) && stock.getCount() == 32 && (populated ? source : carried).isEmpty();
    }

    public static boolean filter(AbstractContainerMenu menu, int index, boolean populated) {
        try {
            var slot = menu.getSlot(index);
            var key = slot.getClass().getMethod("getResource").invoke(slot);
            return populated ? key != null && key.getClass().getMethod("item").invoke(key) == Items.STONE : key == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Refined Storage resource filter at " + index, failure);
        }
    }

    public static boolean stored(ServerLevel level, BlockPos pos, int count) {
        return stored(level, pos, Items.STONE, count);
    }

    public static boolean stored(ServerLevel level, BlockPos pos, Item expected, int count) {
        try {
            var owner = level.getBlockEntity(pos);
            if (owner.getClass().getName().startsWith("com.refinedmods.refinedstorage.blockentity.")) {
                var node = owner.getClass().getMethod("getNode").invoke(owner);
                var cache = node.getClass().getMethod("getStorageCache").invoke(node);
                var list = cache.getClass().getMethod("getList").invoke(cache);
                var entries = (java.util.Collection<?>) list.getClass().getMethod("getStacks").invoke(list);
                if (count == 0) return entries.isEmpty();
                if (entries.size() != 1) return false;
                var entry = entries.iterator().next();
                var stack = (ItemStack) entry.getClass().getMethod("getStack").invoke(entry);
                return stack.is(expected) && stack.getCount() == count;
            }
            var actor = Class.forName("com.refinedmods.refinedstorage.common.api.storage.PlayerActor");
            var entries = (List<?>) owner.getClass().getMethod("getResources", Class.class).invoke(owner, actor);
            if (count == 0) return entries.isEmpty();
            if (entries.size() != 1) return false;
            var entry = entries.get(0);
            var amount = entry.getClass().getMethod("resourceAmount").invoke(entry);
            var key = amount.getClass().getMethod("resource").invoke(amount);
            return key.getClass().getMethod("item").invoke(key) == expected
                    && ((Number) amount.getClass().getMethod("amount").invoke(amount)).longValue() == count;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected authoritative Refined Storage contents", failure);
        }
    }
}
