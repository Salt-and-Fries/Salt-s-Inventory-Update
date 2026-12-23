package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

record ForceCraftWindow(ForceCraftMenus kind, boolean modern)
        implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(@Nullable Consumer<MenuType<AbstractContainerMenu>> card) {
        if (!DesktopEnvironment.isModLoaded(ForceCraftMenus.MOD)) return;
        ForceCraftMenus.bind(card);
        for (var kind : ForceCraftMenus.values())
            NativeWindowPolish.installTemplate(ForceCraftMenus.MOD, kind.id, () -> new ForceCraftWindow(kind, card == null));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        Component title = context.originalTitle();
        // The block entity supplies an untranslated key on all four releases.
        // Preserve renamed infusers and resource packs which supply that key.
        String text = title.getString();
        if (!text.isBlank() && (kind != ForceCraftMenus.INFUSER || !text.equals("forcecraft.container.infuser")))
            return title;
        return switch (kind) {
            case INFUSER -> Component.translatable(modern ? "block.forcecraft.force_infuser" : "block.forcecraft.infuser");
            case ENGINE -> Component.translatable("block.forcecraft.force_engine");
            case TOOL -> Component.translatable("forcecraft.container.force");
            default -> title;
        };
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof NativeCraftingOwner target && context instanceof DesktopNativeContext<?, ?> owner)
            target.siu$recipeOwner(owner);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(context.nativeView()), context.fontWidth(title(context)) + 100);
    }

    DesktopNativeLayout layout(DesktopNativeView view) {
        // Keep the native gauges intact. The furnace upgrade and card save control
        // overlap each original heading band and need their own source rectangles.
        return switch (kind) {
            case PACK, BELT, SPOILS -> DesktopNativeView.union(view.slots().stream()
                    .filter(slot -> !slot.player() && slot.active()).map(DesktopNativeView.Slot::bounds).toList())
                    .map(ForceCraftWindow::face).orElseGet(() -> NativeWindowPolish.machine(view));
            case CARD -> DesktopNativeLayout.builder()
                    .keep("editor", box(28, 16, 119, 55), 0, 0)
                    .keep("save", box(149, 6, 22, 22), 123, 0).build();
            case TOOL -> face(box(58, 15, 60, 63));
            case ENGINE -> face(box(39, 8, 98, 64));
            case FURNACE -> DesktopNativeLayout.builder()
                    .keep("upgrade", box(5, 5, 39, 65), 0, 0)
                    .keep("editor", box(51, 15, 90, 56), 46, 9).build();
            case INFUSER -> face(view.widgetBounds("forcecraft/guide").orElseGet(() -> box(6, 3, 165, 121)));
        };
    }

    private static DesktopWindowBounds box(int x, int y, int width, int height) {
        return new DesktopWindowBounds(x, y, width, height);
    }

    private static DesktopNativeLayout face(DesktopWindowBounds source) {
        return DesktopNativeLayout.builder().keep("editor", source, 0, 0).build();
    }
}
