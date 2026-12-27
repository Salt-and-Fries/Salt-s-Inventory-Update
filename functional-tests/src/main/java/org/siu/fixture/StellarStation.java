package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Compare the live publisher menu, the crafted components and the player's final balance. */
public final class StellarStation {
    public enum Job {
        UPGRADE("st-suit", 2, 0, "space_suit_chestplate", "fuel_module"),
        PLAN("st-plan", 36, 45, "space_station_blueprint"),
        RESEARCH("st-research", 1, 0, "pathogen_storage_cell");

        public final String label;
        public final int output, first;
        private final List<String> inputs;

        Job(String label, int output, int first, String... inputs) {
            this.label = label;
            this.output = output;
            this.first = first;
            this.inputs = List.of(inputs);
        }

        public int size() { return inputs.size(); }
    }

    public static final int PLAYER = 9;
    private static final String MODERN = "org.exodusstudio.stellaris.common.";
    private static final List<String> MATERIALS = List.of("stellaris:titanium_block", "stellaris:desh_ingot",
            "stellaris:silicon", "minecraft:iron_block", "stellaris:antenna", "minecraft:smooth_quartz",
            "stellaris:titanium_plating_block", "minecraft:glass");

    private final Job job;
    private final Function<String, Item> items;
    private final int[] cost = new int[MATERIALS.size()];
    private String station;
    private int stage;

    public StellarStation(Job job, Function<String, Item> items) {
        this.job = job;
        this.items = items;
    }

    /** The ordering of the three plans comes from the server's recipe set. */
    public void readPlan(Screen screen) {
        if (job != Job.PLAN) return;
        try {
            var recipe = StellarTablet.plan(screen);
            station = structure(recipe);
            var entries = (List<?>) recipe.getClass().getMethod("items").invoke(recipe);
            if (entries.size() != cost.length) throw new IllegalStateException("Unexpected station plan " + station);
            for (var entry : entries) {
                var matches = entry.getClass().getMethod("matches", ItemStack.class);
                for (int i = 0; i < cost.length; i++) {
                    if (matches.invoke(entry, new ItemStack(items.apply(MATERIALS.get(i)))).equals(true))
                        cost[i] = (int) entry.getClass().getMethod("count").invoke(entry);
                }
            }
            for (int amount : cost) if (amount <= 0) throw new IllegalStateException("Missing material for " + station);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot resolve selected station costs", e);
        }
    }

    public void stock(AbstractContainerMenu menu, Player player) {
        try {
            var inventory = player.getInventory();
            for (int i = 0; i < job.size(); i++) {
                var stack = new ItemStack(input(i));
                if (job == Job.RESEARCH) {
                    stage = progress(player) + 1;
                    fill(stack);
                }
                inventory.setItem(PLAYER + i, stack);
            }
            if (job == Job.PLAN) {
                for (int i = 0; i < cost.length; i++)
                    menu.getSlot(37 + i).set(new ItemStack(items.apply(MATERIALS.get(i)), cost[i]));
            }
            menu.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot stock the laboratory", e);
        }
    }

    public boolean stocked(AbstractContainerMenu menu, Player player) {
        for (int i = 0; i < job.size(); i++)
            if (!player.getInventory().getItem(PLAYER + i).is(input(i))) return false;
        if (job == Job.PLAN) {
            for (int i = 0; i < cost.length; i++) {
                var paid = menu.getSlot(37 + i).getItem();
                if (!paid.is(items.apply(MATERIALS.get(i))) || paid.getCount() != cost[i]) return false;
            }
        }
        return !menu.getSlot(job.output).hasItem();
    }

    public boolean funded(AbstractContainerMenu menu, int i) {
        var stack = menu.getSlot(job.first + i).getItem();
        return stack.is(input(i)) && stack.getCount() == 1;
    }

    public void requirePlan(AbstractContainerMenu menu, Screen screen, boolean build) {
        try {
            var field = screen.getClass().getDeclaredField("buildButton");
            field.setAccessible(true);
            var button = (AbstractWidget) field.get(screen);
            // Stellaris TexturedButton draws its own label, independent of the inherited narration message.
            var label = (Component) button.getClass().getField("text").get(button);
            boolean checked = menu.getClass().getField("checked").getBoolean(menu);
            var expected = Component.translatable("stellaris.screen.space_station_planner." + (build ? "build" : "check")).getString();
            var slots = (List<?>) menu.getClass().getField("materialSlot").get(menu);
            var recipe = StellarTablet.plan(screen);
            boolean matches = recipe != null && structure(recipe).equals(station)
                    && recipe.getClass().getMethod("hasMaterials", List.class).invoke(recipe, slots).equals(true);
            if (checked != build || !button.active || !label.getString().equals(expected) || matches == menu.getSlot(job.output).hasItem())
                throw new IllegalStateException("Expected " + expected + " for " + station + ", got " + label.getString()
                        + " checked=" + checked + " active=" + button.active + " x=" + button.getX() + " y=" + button.getY()
                        + " matching costs=" + matches + " ingredients="
                        + slots.stream().map(slot -> ((net.minecraft.world.inventory.Slot) slot).getItem().toString()).toList());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect station Check / Build button", e);
        }
    }

    public static boolean startActive(Screen screen) {
        try {
            var field = screen.getClass().getDeclaredField("startResearchButton");
            field.setAccessible(true);
            return ((AbstractWidget) field.get(screen)).active;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect research control", e);
        }
    }

    // Model a pending completion after another player has filled the output.
    // The next real frame issues Stellaris's normal requestResearch packet.
    public static void pendingCompletion(AbstractContainerMenu menu) {
        try {
            var lab = menu.getClass().getField("blockEntity").get(menu);
            lab.getClass().getField("progressTickLeft").setInt(lab, 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot stage an overlapping research completion", e);
        }
    }

    public static int remaining(AbstractContainerMenu menu) {
        try {
            var laboratory = menu.getClass().getField("blockEntity").get(menu);
            return laboratory.getClass().getField("progressTickLeft").getInt(laboratory);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect active laboratory", e);
        }
    }

    public boolean produced(AbstractContainerMenu menu) {
        if (!menu.getSlot(job.output).hasItem()) return false;
        try {
            if (job == Job.RESEARCH && !Boolean.TRUE.equals(menu.getClass().getMethod("getResearchResult").invoke(menu)))
                return false;
            return result(menu.getSlot(job.output).getItem());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect " + job.label + " output", e);
        }
    }

    private static void fill(ItemStack stack) throws ReflectiveOperationException {
        var type = Class.forName(MODERN + "components.PathogenStorageComponent");
        var full = type.getConstructor(int.class, int.class).newInstance(500, 500);
        ItemStack.class.getMethod("set", componentType(), Object.class)
                .invoke(stack, component("PATHOGEN_STORED"), full);
    }

    private int stored(ItemStack cell) throws ReflectiveOperationException {
        if (!cell.is(input(0)) || cell.getCount() != 1) return -1;
        var charge = read(cell, "PATHOGEN_STORED");
        return charge == null ? -1 : (int) charge.getClass().getMethod("stored").invoke(charge);
    }

    /** Keep the real earned card in place. Return the spent cell and supply a second full cell. */
    public void restock(AbstractContainerMenu menu, Player player) {
        try {
            var cell = menu.getSlot(0);
            if (!result(menu.getSlot(1).getItem()) || stored(cell.getItem()) != 0 || progress(player) != stage)
                throw new IllegalStateException("First research payment or output was incorrect");
            player.getInventory().setItem(PLAYER + 1, cell.remove(1));
            var replacement = new ItemStack(input(0));
            fill(replacement);
            cell.set(replacement);
            menu.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot refill the laboratory", e);
        }
    }

    public boolean occupied(AbstractContainerMenu menu, Player player) {
        try {
            return stored(menu.getSlot(0).getItem()) == 500 && result(menu.getSlot(1).getItem())
                    && stored(player.getInventory().getItem(PLAYER + 1)) == 0;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot verify the occupied laboratory", e);
        }
    }

    public boolean collected(AbstractContainerMenu menu, Player player) {
        var inventory = player.getInventory();
        if (menu.getSlot(job.output).hasItem() || !menu.getCarried().isEmpty()) return false;
        var stack = inventory.getItem(PLAYER);
        try {
            if (!result(stack) || inventory.countItem(stack.getItem()) != 1) return false;
            return switch (job) {
                case UPGRADE -> !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                        && inventory.countItem(input(1)) == 0;
                case PLAN -> menu.slots.subList(37, 46).stream().noneMatch(slot -> slot.hasItem());
                case RESEARCH -> stored(menu.getSlot(0).getItem()) == 500 && inventory.countItem(input(0)) == 1
                        && stored(inventory.getItem(PLAYER + 1)) == 0
                        && (!(player instanceof net.minecraft.server.level.ServerPlayer) || progress(player) == stage);
            };
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot verify " + job.label + " payment", e);
        }
    }

    public boolean recovered(AbstractContainerMenu menu, Player player) {
        var inventory = player.getInventory();
        try {
            return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem() && menu.getCarried().isEmpty()
                    && inventory.countItem(input(0)) == 2 && result(inventory.getItem(PLAYER))
                    && stored(inventory.getItem(PLAYER + 1)) == 0 && stored(inventory.getItem(PLAYER + 2)) == 500
                    && (!(player instanceof net.minecraft.server.level.ServerPlayer) || progress(player) == stage);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot verify recovered pathogen cell", e);
        }
    }

    private boolean result(ItemStack stack) throws ReflectiveOperationException {
        if (stack.getCount() != 1) return false;
        return switch (job) {
            case PLAN -> stack.is(input(0)) && station.equals(structure(read(stack, "SPACE_STATION_BLUEPRINT")));
            case UPGRADE -> stack.is(input(0)) && ((ItemStack) Class.forName(
                    "com.st0x0ef.stellaris.common.data_components.SpaceSuitModules")
                    .getMethod("getIfContains", ItemStack.class, Item.class).invoke(null, stack, input(1))).is(input(1));
            case RESEARCH -> {
                var card = (ItemStack) lore().getMethod("getSdCardForStage", int.class).invoke(null, stage);
                yield stack.is(card.getItem()) && read(card, "SD_CARD_NAME").equals(read(stack, "SD_CARD_NAME"));
            }
        };
    }

    private Item input(int index) { return items.apply("stellaris:" + job.inputs.get(index)); }

    private static int progress(Player player) throws ReflectiveOperationException {
        return (int) lore().getMethod("getResearchProgressionStage", Player.class).invoke(null, player);
    }

    private static Class<?> lore() throws ClassNotFoundException {
        return Class.forName(MODERN + "utils.MoonLoreUtils");
    }

    private static String structure(Object recipe) throws ReflectiveOperationException {
        return recipe.getClass().getMethod("structureId").invoke(recipe).toString();
    }

    private static Object read(ItemStack stack, String name) throws ReflectiveOperationException {
        return ItemStack.class.getMethod("get", componentType()).invoke(stack, component(name));
    }

    private static Class<?> componentType() throws ClassNotFoundException {
        return Class.forName("net.minecraft.core.component.DataComponentType");
    }

    private static Object component(String name) throws ReflectiveOperationException {
        return ((Supplier<?>) Class.forName(MODERN + "registries.DataComponentsRegistry").getField(name).get(null)).get();
    }
}
