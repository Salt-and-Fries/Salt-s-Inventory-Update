package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.SessionFragments;
import jagm.classicpipes.inventory.menu.RequestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the coloured route rows, sample wells, checkboxes and request paging.
 * The title bar and inventory are already provided by the desktop. */
public final class ClassicPipeWindows {
    private ClassicPipeWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> ClassicPipeMenus.install());
        for (String name : ClassicPipeMenus.EDITORS)
            NativeWindowPolish.installTemplate(ClassicPipeMenus.MOD, ClassicPipeMenus.MOD + ":" + name,
                    () -> name.equals("request") ? new ClassicPipeRequest() : new Editor(name));
    }

    static DesktopNativeLayout layout(String name) {
        int bottom = switch (name) {
            case "diamond_pipe" -> 140;
            case "diamond_fluid_pipe" -> 128;
            case "advanced_copper_pipe" -> 52;
            case "advanced_copper_fluid_pipe", "matching_pipe" -> 37;
            case "storage_pipe" -> 70;
            case "provider_pipe", "stocking_pipe", "routing_pipe" -> 68;
            case "recipe_pipe" -> 89;
            case "request" -> 218;
            default -> throw new IllegalArgumentException("Unknown pipe editor " + name);
        };
        var layout = DesktopNativeLayout.builder();
        if (name.startsWith("diamond")) {
            // The six labels are part of the original artwork extending 32px
            // left of the menu. Keep their row centres aligned to the wells.
            layout.exterior("directions", new DesktopWindowBounds(-32, 18, 37, 106),
                    -37, DesktopInsets.SALT.top() + 2);
        }
        return layout.keep("pipe", new DesktopWindowBounds(5, 16, 167, bottom - 16), 0, 0).build();
    }

    static class Editor implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private final String name;

        Editor(String name) { this.name = name; }

        @Override public boolean supportsGhostIngredients() { return ClassicPipeMenus.filter(name); }

        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof NativeCraftingOwner target && context instanceof DesktopNativeContext<?, ?> owner)
                target.siu$recipeOwner(owner);
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout(name);
        }
    }

    public interface RequestPages {
        void siu$setHosted(boolean hosted);
    }

    abstract static class Terminal extends Editor {
        private final SessionFragments stream = new SessionFragments();

        Terminal() { super("request"); }

        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof RequestMenu menu) {
                ((RequestPages) menu).siu$setHosted(true);
                // The publisher computed the initial list in the menu constructor.
                if (menu.getMaxPage() > 0) menu.updateSearch();
            }
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            stream.clear();
            if (context.model() instanceof RequestPages menu) menu.siu$setHosted(false);
        }

        final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, byte[] fragment) {
            var player = context.minecraft().player;
            if (player == null || !(context.model() instanceof RequestMenu menu) || menu.containerId != context.sessionId())
                return;
            var bytes = stream.receive(fragment);
            if (bytes == null) return;
            var update = ClassicPipeMessages.decode(player, bytes);
            if (update.networkPos().equals(menu.getNetworkPos()) && update.requestPos().equals(menu.getRequestPos()))
                menu.update(update.existingItems(), update.craftableItems());
        }
    }
}
