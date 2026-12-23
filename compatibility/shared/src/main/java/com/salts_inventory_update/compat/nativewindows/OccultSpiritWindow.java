package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the live entity preview, job information, age, inventory and all filters. */
final class OccultSpiritWindow implements DesktopNativeTemplate<AbstractContainerMenu, OccultSpiritWindow.State> {
    record State(Component heading, boolean timedTransporter) {}

    static void install() {
        NativeWindowPolish.installTemplate("occultism", "occultism:spirit", OccultSpiritWindow::new);
        NativeWindowPolish.installTemplate("occultism", "occultism:spirit_transporter", OccultSpiritWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, State> context) {
        // Classic layouts print the job in the body. Newer layouts put it in the
        // removed purple header. Preserve it in SIU's title bar beside the controls.
        if (context.state() != null && context instanceof DesktopNativeContext<?, ?> nativeContext
                && nativeContext.nativeView().imageBounds().width() == 182) return context.state().heading();
        return context.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, State> context) {
        var view = context.nativeView();
        int inventoryTop = view.slotBounds(0).orElseThrow().y();
        // The modern inventory moves down for a timed spirit. Preserve the extra lifetime row.
        var body = view.imageBounds().width() == 182
            ? new DesktopWindowBounds(0, 18, 182, inventoryTop - 36 + (context.state() != null && context.state().timedTransporter() ? 13 : 0))
            : new DesktopWindowBounds(4, 12, 168, inventoryTop - 15);
        return DesktopNativeLayout.builder().keep("spirit", body, 0, 0).build();
    }

    @Override public State createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        var menu = context.model();
        try {
            var spirit = menu.getClass().getField("spirit").get(menu);
            if (!Class.forName(OccultStorage.ROOT + "common.entity.spirit.SpiritEntity").isInstance(spirit))
                return new State(context.originalTitle(), false); // e.g. the greedy familiar
            var job = (String) ForeignMenuAccess.invoke(spirit, "getJobID");
            var heading = job == null || job.isBlank() ? context.originalTitle()
                : Component.translatable("gui.occultism.spirit.job", Component.translatable("job." + job.replace(':', '.')));
            return new State(heading, menu.slots.size() == 38 && (int) ForeignMenuAccess.invoke(spirit, "getSpiritMaxAge") >= 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to resolve Occultism spirit details", failure);
        }
    }
}
