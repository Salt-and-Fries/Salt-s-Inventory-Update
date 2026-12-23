package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Populate real machine slots with the publisher's models, components and prediction format. */
public final class NeuralFixture {
    public static final String LEARNER = "hostilenetworks:deep_learner";
    public static final String SIM = "hostilenetworks:sim_chamber";
    public static final String LOOT = "hostilenetworks:loot_fabricator";
    public static final String CENTER = "hostilenetworks:data_center";
    private static final String ROOT = "dev.shadowsoffire.hostilenetworks.";

    public static final CurioGear GEAR = new CurioGear("deep_learner", 0);

    private NeuralFixture() {}

    public static void openWorn() {
        try {
            var key = Class.forName(ROOT + "HostileClient").getField("KEY_OPEN_DEEP_LEARNER").get(null);
            // HNN consumes its own mapping in ClientTickEvent.Post.
            HostedInput.click((net.minecraft.client.KeyMapping) key, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing equipped learner shortcut", failure);
        }
    }

    public static void load(AbstractContainerMenu menu, String id, Function<String, Item> items) {
        var model = items.apply("hostilenetworks:data_model");
        // Sheep has 18 drops on all releases, including a full second page.
        insert(menu, 0, model(new ItemStack(id.equals(LOOT) ? items.apply("hostilenetworks:prediction") : model), "sheep"));
        if (id.equals(SIM)) insert(menu, 1, new ItemStack(items.apply("hostilenetworks:prediction_matrix"), 4));
        if (id.equals(CENTER) || id.equals(LEARNER)) insert(menu, 3, model(new ItemStack(model), "witch"));
        menu.broadcastChanges();
    }

    /** A single native-coordinate control plan for the original and the hosted screen.
     * Menu mutations must match on both sides. Page and preview state is client-only. */
    public enum Action {
        NEXT(11, 117), PREVIOUS(-15, 117),
        POWER(-13, 9), REDSTONE(237, 9), TRAINING(237, 29),
        EDIT(17, 29), SECOND(60, 74), FIXED(26, 18), RESET(87, 13), FIRST(27, 74),
        PICK(44, 18), QUEUE(189, 9), APPEND(62, 18), REMOVE(189, 39), WIPE(209, 9),
        BACK(-13, 9), REOPEN(17, 29), ESC(0, 0);

        public final int x, y;
        Action(int x, int y) { this.x = x; this.y = y; }

        public String frame(String label) { return label + "-" + name().toLowerCase(java.util.Locale.ROOT); }
        public boolean opens() { return this == EDIT || this == REOPEN; }
        public boolean returns() { return this == BACK || this == ESC; }
        public boolean changesMenu() {
            return switch (this) {
                case POWER, REDSTONE, TRAINING, FIXED, RESET, PICK, QUEUE, APPEND, REMOVE, WIPE -> true;
                default -> false;
            };
        }

        public boolean ready(String id, AbstractContainerMenu owner, Object preview, Object foreground) {
            if (id.equals(CENTER)) {
                boolean editor = foreground != null && foreground.getClass().getName().equals(ROOT + "gui.DataCenterFabConfigScreen");
                if (editor != (this != POWER && !returns())) return false;
                if (editor) preview = foreground;
            }
            if (changesMenu()) return accepted(id, owner);
            String field;
            int value;
            switch (this) {
                case NEXT, PREVIOUS -> { field = "selectedModel"; value = this == NEXT ? 3 : 0; }
                case SECOND, FIRST -> { field = "currentPage"; value = this == SECOND ? 1 : 0; }
                case EDIT, REOPEN -> { field = "slotIdx"; value = 0; }
                default -> { return loaded(owner, id); }
            }
            try {
                var member = preview.getClass().getDeclaredField(field);
                member.setAccessible(true);
                return member.getInt(preview) == value;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing neural screen control " + field, failure);
            }
        }

        public boolean accepted(String id, AbstractContainerMenu owner) {
            try {
                if (!loaded(owner, id)) return false;
                var type = owner.getClass();
                if (this == POWER || this == REDSTONE)
                    return ((Enum<?>) type.getMethod("getRedstoneState").invoke(owner)).name().equals("OFF_WHEN_POWERED");
                if (this == TRAINING)
                    return ((Enum<?>) type.getMethod("getSimMode").invoke(owner)).name().equals("TRAINING");
                Object selection;
                if (id.equals(CENTER)) {
                    selection = type.getMethod("getSelection", int.class).invoke(owner, 0);
                } else {
                    var item = Class.forName(ROOT + "item.DataModelItem");
                    var model = Class.forName(ROOT + "data.DataModel");
                    var holder = item.getMethod("getStoredModel", ItemStack.class).invoke(null, owner.getSlot(0).getItem());
                    var sheep = holder.getClass().getMethod("get").invoke(holder);
                    if (this == FIXED || this == RESET || this == PICK) {
                        int selected = (int) type.getMethod("getSelectedDrop", model).invoke(owner, sheep);
                        return selected == (this == FIXED ? 9 : this == PICK ? 1 : -1);
                    }
                    selection = type.getMethod("getSelection", model).invoke(owner, sheep);
                }
                String mode = ((Enum<?>) selection.getClass().getMethod("mode").invoke(selection)).name();
                var choices = selection.getClass().getMethod("entries").invoke(selection);
                var expected = switch (this) {
                    case FIXED -> List.of(9);
                    case PICK, QUEUE -> List.of(1);
                    case APPEND -> List.of(1, 2);
                    case REMOVE -> List.of(2);
                    case WIPE, RESET -> List.of();
                    default -> throw new IllegalStateException("No machine response for " + this);
                };
                boolean fixed = this == FIXED || this == RESET || this == PICK;
                return mode.equals(fixed ? "FIXED" : "QUEUE") && choices.equals(expected);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing machine state for " + this, failure);
            }
        }
    }

    public static List<Action> actions(String id, boolean legacy) {
        return switch (id) {
            case LEARNER -> List.of(Action.NEXT, Action.PREVIOUS);
            case SIM -> legacy ? List.of() : List.of(Action.REDSTONE, Action.TRAINING);
            case LOOT -> legacy ? List.of(Action.SECOND, Action.FIXED, Action.RESET, Action.FIRST, Action.PICK)
                    : List.of(Action.POWER, Action.SECOND, Action.FIXED, Action.RESET, Action.FIRST,
                              Action.PICK, Action.QUEUE, Action.APPEND, Action.REMOVE, Action.WIPE);
            case CENTER -> List.of(Action.POWER, Action.EDIT, Action.SECOND, Action.FIXED, Action.RESET, Action.FIRST,
                              Action.PICK, Action.QUEUE, Action.APPEND, Action.REMOVE, Action.WIPE,
                              Action.BACK, Action.REOPEN, Action.ESC);
            default -> throw new IllegalArgumentException("Unexpected neural machine " + id);
        };
    }

    private static void insert(AbstractContainerMenu menu, int index, ItemStack stack) {
        var slot = menu.getSlot(index);
        if (slot.hasItem() || !slot.mayPlace(stack)) throw new IllegalStateException("Rejected neural slot " + index);
        slot.set(stack);
    }

    private static ItemStack model(ItemStack stack, String key) {
        try {
            var item = Class.forName(ROOT + "item.DataModelItem");
            var model = Class.forName(ROOT + "data.DataModel");
            var registry = Class.forName(ROOT + "data.DataModelRegistry").getField("INSTANCE").get(null);
            var id = Class.forName(ROOT + "HostileNetworks").getMethod("loc", String.class).invoke(null, key);
            var data = registry.getClass().getMethod("getValue", id.getClass()).invoke(registry, id);
            if (!model.isInstance(data)) throw new IllegalStateException("Missing data model " + id);
            item.getMethod("setStoredModel", ItemStack.class, model).invoke(null, stack, data);
            item.getMethod("setData", ItemStack.class, int.class).invoke(null, stack, 9999);
            return stack;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not populate model " + key, failure);
        }
    }

    public static boolean loaded(AbstractContainerMenu menu, String id) {
        return menu.getSlot(0).hasItem() && switch (id) {
            case SIM -> menu.getSlot(1).getItem().getCount() == 4;
            case CENTER, LEARNER -> menu.getSlot(3).hasItem();
            case LOOT -> true;
            default -> false;
        };
    }
}
