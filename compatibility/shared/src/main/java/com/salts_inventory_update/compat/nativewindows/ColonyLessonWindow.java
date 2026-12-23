package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Give each editor its original transfer handler and the exact menu that previewed it. */
public final class ColonyLessonWindow extends CompactNativeTemplate<Void> {
    ColonyLessonWindow(boolean brewing) {
        super(view -> layout(brewing));
    }

    private static DesktopNativeLayout layout(boolean brewing) {
        var layout = DesktopNativeLayout.builder();
        if (brewing) {
            // The middle bottle reaches below the top of the player label.
            // Cut around it without breaking the fuel pipe or splitting a slot.
            layout.keep("fuel", new DesktopWindowBounds(4, 15, 50, 54), 0, 0)
                    .keep("machine", new DesktopWindowBounds(54, 15, 118, 61), 50, 0);
        } else {
            layout.keep("machine", new DesktopWindowBounds(4, 16, 168, 57), 0, 0);
        }
        // The publisher puts Done below the hotbar. Center it under the work area.
        return layout.keep("done", new DesktopWindowBounds(1, 170, 150, 20), 9, brewing ? 65 : 62).build();
    }

    public interface Target extends NativeCraftingOwner {
        @Override default String siu$craftTransferHandler() {
            var kind = switch (getClass().getName()) {
                case ColonyMenus.CONTAINER + "Crafting" -> "Crafting";
                case ColonyMenus.CONTAINER + "CraftingFurnace" -> "Smelting";
                case ColonyMenus.CONTAINER + "CraftingBrewingstand" -> "Brewing";
                default -> throw new IllegalStateException("Unknown teaching menu");
            };
            return "com.minecolonies.core.compatibility.jei.transfer.Private" + kind + "TeachingTransferHandler";
        }
    }

    public static @Nullable String channel(String message) {
        return switch (message) {
            case "com.minecolonies.core.network.messages.server.TransferRecipeCraftingTeachingMessage" -> ColonyLessons.TRANSFER;
            case "com.minecolonies.core.network.messages.server.SwitchRecipeCraftingTeachingMessage" -> ColonyLessons.SWITCH;
            default -> null;
        };
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context instanceof DesktopNativeContext<?, ?> owner) ((Target) context.model()).siu$recipeOwner(owner);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        ((Target) context.model()).siu$recipeOwner(null);
    }
}
