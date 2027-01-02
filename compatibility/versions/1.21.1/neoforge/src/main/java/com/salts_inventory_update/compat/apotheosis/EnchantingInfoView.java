package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.compat.client.WindowHeaderButtons;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;

/** The publisher builds the help screen, including its three offers, power slider and list.
 * Give the actual screen a local viewport without installing a second Minecraft GUI layer. */
public final class EnchantingInfoView implements DesktopWindowDefinition<EnchantingInfoView.Info, Void> {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "enchanting_info");
    private static final int WIDTH = 240, HEIGHT = 170;
    private static final DesktopWindowSize SIZE = DesktopWindowSize.of(WIDTH, HEIGHT);
    private static final DesktopWindowSurface SURFACE = new DesktopWindowSurface(DesktopSurfaceMode.SALT,
        DesktopInsets.ZERO, true, List.of(), DesktopViewportPolicy.CLAMP);
    private static final DesktopWindowOptions OPTIONS = new DesktopWindowOptions(true, false, true, false, false);

    record Info(EnchantmentMenu owner, Screen screen, ItemStack input, int[] clues, int[] costs) {
        boolean live() {
            return DesktopClientApi.findHostedMenu(owner.containerId, owner.getType()) == owner
                && ItemStack.matches(owner.getSlot(0).getItem(), input)
                && Arrays.equals(owner.enchantClue, clues) && Arrays.equals(owner.costs, costs);
        }
    }

    public static void install() {
        DesktopClientApi.registerView(ID, Info.class, new EnchantingInfoView());
    }

    public static DesktopWindowHandle open(EnchantmentMenu owner, Screen dialog) {
        if (DesktopClientApi.findHostedMenu(owner.containerId, owner.getType()) != owner) return null;
        var info = new Info(owner, dialog, owner.getSlot(0).getItem().copy(), owner.enchantClue.clone(), owner.costs.clone());
        return DesktopClientApi.openView(ID, Integer.toString(owner.containerId), info, dialog.getTitle()).orElse(null);
    }

    @Override public DesktopWindowSize defaultSize(DesktopWindowSetupContext<Info> c) { return SIZE; }
    @Override public DesktopWindowSize minSize(DesktopWindowContext<Info, Void> c) { return SIZE; }
    @Override public DesktopWindowSize maxSize(DesktopWindowContext<Info, Void> c) { return SIZE; }
    @Override public DesktopWindowSurface surface(DesktopWindowContext<Info, Void> c) { return SURFACE; }
    @Override public DesktopWindowOptions options(DesktopWindowContext<Info, Void> c) { return OPTIONS; }
    @Override public void opened(DesktopWindowContext<Info, Void> c) {
        c.model().screen().init(c.minecraft(), WIDTH, HEIGHT);
    }
    @Override public void closed(DesktopWindowContext<Info, Void> c) {
        c.model().screen().removed();
    }
    @Override public void tick(DesktopWindowContext<Info, Void> c) {
        if (!c.model().live()) c.windowHandle().close();
        else c.model().screen().tick();
    }
    @Override public DesktopWindowDecoration<Info, Void> decoration(DesktopWindowContext<Info, Void> c) {
        // The first 16 native pixels already provide a draggable title above all widgets.
        return EnchantingInfoView::draw;
    }
    private static void draw(DesktopRenderContext<Info, Void> c, List<DesktopControlState> controls) {
        // Apoth retains the owner's live clue array but calculates powers only once.
        if (!c.model().live()) return;
        int x = c.contentX(), y = c.contentY();
        c.withTransform(x, y, 1, () -> c.model().screen().render(c.nativeGraphics(),
            c.mouseX() - x, c.mouseY() - y, c.minecraft().getTimer().getGameTimeDeltaPartialTick(false)));
        WindowHeaderButtons.draw(c, controls);
    }
    @Override public boolean mouseClicked(DesktopInputContext<Info, Void> c, MouseButtonEvent e, boolean twice) {
        if (!c.model().live()) return true;
        c.model().screen().mouseClicked(e.x() - c.contentX(), e.y() - c.contentY(), e.button());
        return true;
    }
    @Override public boolean mouseDragged(DesktopInputContext<Info, Void> c, MouseButtonEvent e, double dx, double dy) {
        if (c.model().live()) c.model().screen().mouseDragged(e.x() - c.contentX(), e.y() - c.contentY(), e.button(), dx, dy);
        return true;
    }
    @Override public boolean mouseReleased(DesktopInputContext<Info, Void> c, MouseButtonEvent e) {
        c.model().screen().mouseReleased(e.x() - c.contentX(), e.y() - c.contentY(), e.button());
        return true;
    }
    @Override public boolean mouseScrolled(DesktopInputContext<Info, Void> c, double x, double y, double sx, double sy) {
        if (c.model().live()) c.model().screen().mouseScrolled(x - c.contentX(), y - c.contentY(), sx, sy);
        return true;
    }
    @Override public boolean keyPressed(DesktopInputContext<Info, Void> c, KeyEvent e) {
        if (e.isEscape()) return c.windowHandle().close();
        return c.model().live() && c.model().screen().keyPressed(e.key(), e.scancode(), e.modifiers());
    }
}
