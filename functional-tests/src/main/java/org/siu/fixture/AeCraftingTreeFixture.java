package org.siu.fixture;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.siu.fixture.WirelessTerminalFixture.Action;

/** A real craft request from the wireless terminal. Only the provider is seeded. */
public final class AeCraftingTreeFixture {
    public static final String AMOUNT = "ae2-tree-amount";
    public static final List<Action> ACTIONS = List.of(
            new Action("ae2-tree-confirm", "gui.ae2.Next", "CraftConfirmScreen", null),
            new Action("ae2-tree-open", "gui.ae2ct.ShowTree", "CraftingTreeScreen", null),
            new Action("ae2-tree-settings", "gui.ae2ct.Setting", "SettingScreen", null),
            new Action("ae2-tree-return", "gui.ae2ct.ShowTree", "CraftingTreeScreen", null),
            new Action("ae2-tree-back", "item.ae2.wireless_crafting_terminal", "CraftConfirmScreen", null));
    private Object originalMenu;
    private Screen confirmation;

    private final boolean expanded;

    public AeCraftingTreeFixture(boolean expanded) {
        this.expanded = expanded;
    }

    private static Object ingredients(Class<?> stack, List<ItemStack> items, boolean legacy) throws ReflectiveOperationException {
        var convert = stack.getMethod("fromItemStack", ItemStack.class);
        var values = new ArrayList<>(items.size());
        for (var item : items) values.add(convert.invoke(null, item));
        return legacy ? values.toArray((Object[]) Array.newInstance(stack, values.size())) : values;
    }

    static ItemStack processingPattern(String version) throws ReflectiveOperationException {
        return pattern(version, Items.IRON_BLOCK, List.of(new ItemStack(Items.IRON_INGOT, 9)));
    }

    private static ItemStack pattern(String version, Item output, List<ItemStack> inputs) throws ReflectiveOperationException {
        var stack = Class.forName("appeng.api.stacks.GenericStack");
        boolean legacy = version.equals("1.20.1");
        var parameter = legacy ? stack.arrayType() : List.class;
        return (ItemStack) Class.forName("appeng.api.crafting.PatternDetailsHelper")
                .getMethod("encodeProcessingPattern", parameter, parameter)
                .invoke(null, ingredients(stack, inputs, legacy), ingredients(stack, List.of(new ItemStack(output)), legacy));
    }

    public void prepare(MinecraftServer server, BlockPos access, String version) {
        try {
            var pos = access.south().west();
            if (!expanded) {
                install(server, pos, List.of(processingPattern(version)));
                return;
            }
            // A synthetic disassembly job for the planner only. Each of nine
            // branches needs one of the 17 stored ingots. Eight have two stages.
            var first = List.of(Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_HOE,
                    Items.IRON_SHOVEL, Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_HELMET, Items.IRON_CHESTPLATE);
            var second = List.of(Items.IRON_BARS, Items.IRON_TRAPDOOR, Items.IRON_DOOR, Items.IRON_NUGGET,
                    Items.HEAVY_WEIGHTED_PRESSURE_PLATE, Items.SHEARS, Items.BUCKET, Items.CAULDRON);
            var parts = new ArrayList<ItemStack>();
            var assembly = new ArrayList<ItemStack>();
            var inputs = new ArrayList<ItemStack>();
            for (int i = 0; i < first.size(); i++) {
                var intermediate = first.get(i);
                parts.add(pattern(version, intermediate, List.of(new ItemStack(Items.IRON_INGOT))));
                if (i < second.size()) {
                    assembly.add(pattern(version, second.get(i), List.of(new ItemStack(intermediate))));
                    intermediate = second.get(i);
                }
                inputs.add(new ItemStack(intermediate));
            }
            assembly.add(pattern(version, Items.IRON_BLOCK, inputs));
            install(server, pos, parts);
            install(server, pos.west(), assembly);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot encode ME processing order", failure);
        }
    }

    private static void install(MinecraftServer server, BlockPos pos, List<ItemStack> patterns) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ae2:pattern_provider");
        try {
            var provider = server.overworld().getBlockEntity(pos);
            var logic = provider.getClass().getMethod("getLogic").invoke(provider);
            var inventory = logic.getClass().getMethod("getPatternInv").invoke(logic);
            var add = Class.forName("appeng.api.inventories.InternalInventory").getMethod("addItems", ItemStack.class);
            for (var pattern : patterns) {
                var rest = (ItemStack) add.invoke(inventory, pattern);
                if (!rest.isEmpty()) throw new IllegalStateException("ME pattern provider rejected its recipe");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare ME crafting pattern", failure);
        }
    }

    public static Slot recipe(List<?> slots) {
        return slots.stream().filter(s -> s.getClass().getName().equals("appeng.client.gui.me.common.RepoSlot"))
                .map(Slot.class::cast).filter(s -> s.getItem().is(Items.IRON_BLOCK)).findFirst().orElse(null);
    }

    public boolean ready(Action action, Screen view, Object menu) {
        if (!action.ready(view, menu)) return false;
        try {
            if (originalMenu == null) {
                var plan = menu.getClass().getMethod("getPlan").invoke(menu);
                if (plan == null) return false;
                var job = plan.getClass().getMethod("getJob").invoke(plan);
                int recipes = job == null ? 0 : ((List<?>) job.getClass().getField("recipes").get(job)).size();
                if (recipes != (expanded ? 18 : 1))
                    throw new IllegalStateException("Unexpected number of planned recipes " + recipes);
                originalMenu = menu;
                confirmation = view;
            }
            if (menu != originalMenu) throw new IllegalStateException("Crafting Tree changed the confirmation menu");
            if (action.screen().equals("CraftConfirmScreen")) return view == confirmation;
            if (action.screen().equals("SettingScreen")) {
                return view.children().stream().filter(w -> w instanceof AbstractWidget a && a.visible && a.active
                        && w.getClass().getSimpleName().equals("AECheckbox")).count() == 3;
            }
            // The addon builds its graph asynchronously. Wait for a populated graph
            // instead of capturing a blank canvas as soon as the screen switches.
            var widget = field(view, "craftingTreeWidget");
            var nodes = field(widget, "_nodeManager");
            return nodes != null && ((Map<?, ?>) nodes.getClass().getField("map").get(nodes)).size() >= (expanded ? 19 : 2);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect live crafting plan", failure);
        }
    }

    public static float zoom(Screen screen) {
        try {
            return (float) field(field(screen, "craftingTreeWidget"), "scroll");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read tree zoom", failure);
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
