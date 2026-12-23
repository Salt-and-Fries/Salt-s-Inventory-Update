package org.siu.fixture;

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

    private NeuralFixture() {}

    public static void load(AbstractContainerMenu menu, String id, Function<String, Item> items) {
        var model = items.apply("hostilenetworks:data_model");
        // Sheep has 18 drops on all releases, including a full second page.
        insert(menu, 0, model(new ItemStack(id.equals(LOOT) ? items.apply("hostilenetworks:prediction") : model), "sheep"));
        if (id.equals(SIM)) insert(menu, 1, new ItemStack(items.apply("hostilenetworks:prediction_matrix"), 4));
        if (id.equals(CENTER) || id.equals(LEARNER)) insert(menu, 3, model(new ItemStack(model), "witch"));
        menu.broadcastChanges();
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
