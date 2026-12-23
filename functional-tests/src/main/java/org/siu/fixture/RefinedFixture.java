package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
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
        if (label.equals("rs-wireless_crafting_grid")) return "refinedstorage_quartz_arsenal:wireless_crafting_grid";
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
        if (block.equals("refinedstorage:grid") || block.equals("refinedstorage:detector"))
            player.getInventory().setItem(9, new ItemStack(Items.STONE, 32));
        player.inventoryMenu.broadcastChanges();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        if (!block.equals("refinedstorage:controller")) {
            place(player, level, pos.south(), lookup.apply("refinedstorage:creative_controller"));
            place(player, level, pos.south(2), lookup.apply("refinedstorage:1k_storage_block"));
        } else {
            level.setBlock(pos.south(), Blocks.AIR.defaultBlockState(), 3);
        }
        place(player, level, pos, lookup.apply(block));
    }

    public static final String CRAFTING = "rs-wireless_crafting_grid";
    public static final List<Upgrade> UPGRADES =
            List.of(new Upgrade("insert", 0), new Upgrade("export", 1), new Upgrade("magnet", 2));

    public record Upgrade(String name, int index) {
        public String id() { return "rsinsertexportupgrade:" + name + "_upgrade"; }
        public String label() { return "rs-" + name; }
        public String action() { return index == 0 ? "rs-upgrade" : label(); }
        public boolean magnet() { return name.equals("magnet"); }
        public int source() { return 9 + index; }

        public net.minecraft.world.inventory.Slot socket(AbstractContainerMenu menu) {
            return menu.slots.stream().filter(slot -> slot.x == 204 && slot.y == 6 + 18 * index
                    && slot.getClass().getSimpleName().equals("UpgradeSlot")).findFirst().orElseThrow();
        }

        public AbstractWidget button(AbstractContainerScreen<?> owner) {
            for (var child : owner.children()) {
                if (!(child instanceof AbstractWidget widget) || !widget.visible
                        || !widget.getClass().getSimpleName().equals("UpgradeSideButtonWidget")) continue;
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
                var selected = config.getMethod("getSelectedInventorySlots", ItemStack.class);
                return ((int[]) selected.invoke(null, stack))[9] == 1;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Expected wireless upgrade selection storage", failure);
            }
        }
    }

    public static AbstractWidget magnetTarget(AbstractContainerScreen<?> owner) {
        return owner.children().stream().filter(child -> child instanceof AbstractWidget widget && widget.visible
                        && widget.getClass().getSimpleName().equals("MagnetOptionSideButtonWidget"))
                .map(AbstractWidget.class::cast).findFirst().orElseThrow();
    }

    public static boolean wireless(String label) {
        return label.startsWith("rs-wireless_") && !label.equals("rs-wireless_transmitter");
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
            return (boolean) item.getItem().getClass().getMethod("isBound", ItemStack.class).invoke(item.getItem(), item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected a bindable wireless item", failure);
        }
    }

    private static void place(ServerPlayer player, ServerLevel level, BlockPos pos, Block block) {
        if (block == null || block == Blocks.AIR) throw new IllegalStateException("Missing Refined Storage block");
        if (level.getBlockState(pos).is(block)) return;
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
    }

    public static boolean active(AbstractContainerMenu menu, boolean populated) {
        try {
            if (!(boolean) menu.getClass().getMethod("isActive").invoke(menu)) return false;
            var repository = menu.getClass().getMethod("getRepository").invoke(menu);
            var view = (List<?>) repository.getClass().getMethod("getViewList").invoke(repository);
            return view.size() == (populated ? 1 : 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Refined Storage grid repository", failure);
        }
    }

    public static boolean priority(AbstractContainerMenu menu, int expected) {
        try {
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

    public static boolean filter(AbstractContainerMenu menu, boolean populated) {
        try {
            var slot = menu.getSlot(0);
            var key = slot.getClass().getMethod("getResource").invoke(slot);
            return populated ? key != null && key.getClass().getMethod("item").invoke(key) == Items.STONE : key == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Refined Storage detector filter", failure);
        }
    }

    public static boolean stored(ServerLevel level, BlockPos pos, int count) {
        try {
            var owner = level.getBlockEntity(pos);
            var actor = Class.forName("com.refinedmods.refinedstorage.common.api.storage.PlayerActor");
            var entries = (List<?>) owner.getClass().getMethod("getResources", Class.class).invoke(owner, actor);
            if (count == 0) return entries.isEmpty();
            if (entries.size() != 1) return false;
            var entry = entries.get(0);
            var amount = entry.getClass().getMethod("resourceAmount").invoke(entry);
            var key = amount.getClass().getMethod("resource").invoke(amount);
            return key.getClass().getMethod("item").invoke(key) == Items.STONE
                    && ((Number) amount.getClass().getMethod("amount").invoke(amount)).longValue() == count;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected authoritative Refined Storage contents", failure);
        }
    }
}
