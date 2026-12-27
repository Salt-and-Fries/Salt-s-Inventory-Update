package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use real key presses. The original screens poll the physical key during keyPressed. */
public enum RefinedShortcuts {
    FOCUS("getFocusSearchBar", "f7"),
    NETWORK("getClearCraftingGridMatrixToNetwork", "f8"),
    INVENTORY("getClearCraftingGridMatrixToInventory", "f9");

    private final String getter;
    private final String key;

    RefinedShortcuts(String getter, String key) {
        this.getter = getter;
        this.key = key;
    }

    private KeyMapping mapping() throws ReflectiveOperationException {
        var type = Class.forName("com.refinedmods.refinedstorage.common.content.KeyMappings");
        return (KeyMapping) type.getMethod(getter).invoke(type.getField("INSTANCE").get(null));
    }

    public void press() {
        try {
            var mapping = mapping();
            var saved = HostedInput.key(mapping);
            try {
                mapping.setKey(InputConstants.getKey("key.keyboard." + key));
                KeyMapping.resetMapping();
                HostedInput.press(mapping);
            } finally {
                mapping.setKey(saved);
                KeyMapping.resetMapping();
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot trigger RS " + getter, failure);
        }
    }

    public static boolean ready(boolean fabric) {
        try {
            return FOCUS.mapping() != null && (NETWORK.mapping() == null) == fabric && (INVENTORY.mapping() == null) == fabric;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect RS key bindings", failure);
        }
    }

    public static boolean focused(AbstractContainerScreen<?> view) {
        var box = view.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                .filter(boxInView -> boxInView.visible).findFirst().orElseThrow();
        return box.isFocused();
    }

    public static void seed(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 4));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean stack(ItemStack stack) {
        return stack.is(Items.STONE) && stack.getCount() == 4;
    }

    public boolean verified(ServerPlayer player, ServerLevel level, BlockPos origin, AbstractContainerMenu menu) {
        return menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && !RefinedGear.matrix(menu).hasItem() && player.getInventory().countItem(Items.STONE) == (this == NETWORK ? 0 : 4)
                && RefinedFixture.stored(level, origin, this == NETWORK ? 4 : 0);
    }
}
