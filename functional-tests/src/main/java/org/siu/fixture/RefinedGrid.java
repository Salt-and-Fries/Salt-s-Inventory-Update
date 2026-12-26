package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Round-trip one stack through the real grid and its player inventory between deposit and final extraction. */
public enum RefinedGrid {
    SEARCH("search", 32, 0),
    CLEAR("clear", 32, 0),
    HALF("half", 16, 16),
    INSERT_ONE("insert-one", 17, 15),
    STOW("stow", 17, 0),
    SEND("wheel-send", 18, 0),
    TAKE("wheel-take", 17, 0),
    PICKUP("repick", 17, 15),
    DEPOSIT("restore", 32, 0),
    EXTRACT_ONE("wheel-cursor", 31, 1),
    RETURN_ONE("wheel-return", 32, 0);

    public final String label;
    private final int stored;
    private final int carried;

    RefinedGrid(String id, int stored, int carried) {
        this.label = "rs-grid-" + id;
        this.stored = stored;
        this.carried = carried;
    }

    public boolean playerSlot() {
        return this == STOW || this == SEND || this == TAKE || this == PICKUP;
    }

    public int x() {
        return this == SEARCH || this == CLEAR ? 105 : 15;
    }

    public int y() {
        return this == SEARCH || this == CLEAR ? 11 : 27;
    }

    public void perform(Screen screen, String version, double x, double y) {
        if (this == SEND || this == TAKE || this == EXTRACT_ONE) {
            HostedInput.modified(this == EXTRACT_ONE ? "CONTROL" : "SHIFT", () ->
                    Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                            .invoke(screen, x, y, 0D, this == SEND ? -1D : 1D));
        } else {
            HostedInput.click(screen, version, x, y, this == HALF || this == INSERT_ONE || this == CLEAR ? 1 : 0);
            if (this == SEARCH) CreativeInput.type(screen, "diamond", CreativeInput.classic(version));
        }
    }

    public boolean client(AbstractContainerScreen<?> grid, ItemStack cursor, ItemStack slot) {
        if (!inventory(cursor, slot)) return false;
        try {
            var menu = grid.getMenu();
            var field = grid.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                    .filter(box -> box.getClass().getSimpleName().equals("GridSearchBoxWidget")).findFirst().orElseThrow();
            if (!field.getValue().equals(this == SEARCH ? "diamond" : "")) return false;
            var repo = menu.getClass().getMethod("getRepository").invoke(menu);
            var view = (List<?>) repo.getClass().getMethod("getViewList").invoke(repo);
            if (this == SEARCH) return view.isEmpty();
            if (view.size() != 1) return false;
            var type = Class.forName("com.refinedmods.refinedstorage.api.resource.repository.ResourceRepository");
            var value = view.get(0);
            return (long) value.getClass().getMethod("getAmount", type).invoke(value, repo) == stored;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing live grid resource count", failure);
        }
    }

    public boolean server(ServerPlayer player, ServerLevel level, BlockPos origin, ItemStack cursor) {
        return server(player, level, origin, cursor, 9);
    }

    public boolean server(ServerPlayer player, ServerLevel level, BlockPos origin, ItemStack cursor, int index) {
        return inventory(cursor, player.getInventory().getItem(index)) && RefinedFixture.stored(level, origin, stored);
    }

    private boolean inventory(ItemStack cursor, ItemStack slot) {
        return matches(cursor, carried) && matches(slot, 32 - stored - carried);
    }

    private static boolean matches(ItemStack stack, int count) {
        return count == 0 ? stack.isEmpty() : stack.is(Items.STONE) && stack.getCount() == count;
    }
}
