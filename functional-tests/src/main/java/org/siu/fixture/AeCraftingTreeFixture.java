package org.siu.fixture;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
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

    public static void prepare(MinecraftServer server, BlockPos access) {
        var pos = access.south().west();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " ae2:pattern_provider");
        try {
            var stack = Class.forName("appeng.api.stacks.GenericStack").getMethod("fromItemStack", ItemStack.class);
            var pattern = Class.forName("appeng.api.crafting.PatternDetailsHelper")
                    .getMethod("encodeProcessingPattern", List.class, List.class)
                    .invoke(null, List.of(stack.invoke(null, new ItemStack(Items.IRON_INGOT, 9))),
                            List.of(stack.invoke(null, new ItemStack(Items.IRON_BLOCK))));
            var provider = server.overworld().getBlockEntity(pos);
            var logic = provider.getClass().getMethod("getLogic").invoke(provider);
            var inventory = logic.getClass().getMethod("getPatternInv").invoke(logic);
            var rest = (ItemStack) Class.forName("appeng.api.inventories.InternalInventory")
                    .getMethod("addItems", ItemStack.class).invoke(inventory, pattern);
            if (!rest.isEmpty()) throw new IllegalStateException("ME pattern provider rejected its recipe");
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
                if (job == null || ((List<?>) job.getClass().getField("recipes").get(job)).isEmpty())
                    throw new IllegalStateException("Confirmation has no processing job");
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
            return nodes != null && ((Map<?, ?>) nodes.getClass().getField("map").get(nodes)).size() >= 2;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect live crafting plan", failure);
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
