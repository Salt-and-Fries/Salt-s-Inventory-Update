package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.FilterBasicContainer;
import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Use the mod's translated face names and adjacent block icons. The original
 * holder rail and sample well remain outside the main work surface. */
public final class LaserWindows {
    private LaserWindows() {}

    /** Settings borrows a menu from its exact node screen. */
    public interface Settings {
        LaserNodeContainer siu$nodeMenu();
    }

    /** Only the two paginated filters read a row cached by the last render. */
    public interface TagList {
        void siu$pointAtTag(double x, double y);
    }

    /** LaserIO has already limited characters to [a-z0-9/:._-]. A slash is
     * valid only in the path, and an omitted namespace defaults to minecraft. */
    public static boolean validTag(String normalized) {
        int colon = normalized.indexOf(':');
        int slash = normalized.indexOf('/');
        return colon < normalized.length() - 1 && colon == normalized.lastIndexOf(':')
                && (slash == -1 || slash > colon);
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> LaserMenus.install());
        for (String editor : LaserMenus.EDITORS)
            NativeWindowPolish.installTemplate(LaserMenus.MOD, LaserMenus.id(editor), () -> new Editor(editor));
    }

    static DesktopNativeLayout layout(String name, boolean holder, boolean returnToNode) {
        boolean node = name.equals("laser_node");
        var layout = DesktopNativeLayout.builder();
        if (node) {
            layout.keep("node", new DesktopWindowBounds(4, -10, 168, 106), 0, 0);
        } else if (name.equals("filter_tag") || name.equals("filter_nbt")) {
            layout.keep("tags", new DesktopWindowBounds(4, 4, 168, 165), 0, 0)
                    .exterior("sample", new DesktopWindowBounds(175, 0, 25, 30),
                            168 + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top() - 4);
        } else if (name.equals("card_holder")) {
            layout.keep("cards", new DesktopWindowBounds(7, 16, 162, 54), 0, 0);
        } else {
            layout.keep("editor", new DesktopWindowBounds(4, 4, 168, 77), 0, 0);
            if (returnToNode) layout.exterior("return", new DesktopWindowBounds(-25, 1, 25, 20), -25, 5);
        }
        if (holder) layout.exterior("holder", new DesktopWindowBounds(-100, 24, 100, 68),
                -100, DesktopInsets.SALT.top() + (node ? 22 : 4));
        return layout.build();
    }

    private record Editor(String name) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public boolean supportsGhostIngredients() {
            return name.startsWith("filter_") || LaserActions.filters(name);
        }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof FilterBasicContainer basic) return basic.filterItem.getHoverName();
            return Component.translatable((name.equals("laser_node") ? "block." : "item.") + "laserio." + name);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            boolean holder = context.model() instanceof LaserNodeContainer node && !node.cardHolder.isEmpty()
                    || context.model() instanceof CardItemContainer card && !card.cardHolder.isEmpty();
            boolean returnToNode = context.nativeView().widgets().stream().anyMatch(widget ->
                    widget.visible() && widget.bounds().x() == -25 && widget.bounds().y() == 1);
            return layout(name, holder, returnToNode);
        }
    }
}
