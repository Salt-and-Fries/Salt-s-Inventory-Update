package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the original slot artwork and machine progress. A second header and
 * the separate player-inventory panel belong outside the projected surface. */
record OccultismWindow(String path, boolean machine) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        OccultSpiritWindow.install();
        NativeWindowPolish.installTemplate("occultism", "occultism:otherworld_miner",
            () -> new OccultismWindow("dimensional_mineshaft", true));
        NativeWindowPolish.installTemplate("occultism", "occultism:otherworld_butcher",
            () -> new OccultismWindow("dimensional_battlefield", true));
        NativeWindowPolish.installTemplate("occultism", "occultism:teleport_tablet",
            () -> new OccultismWindow("wormhole_tablet", false));
        for (var bag : List.of("satchel", "ritual_satchel_t1", "ritual_satchel_t2"))
            NativeWindowPolish.installTemplate("occultism", "occultism:" + bag, () -> new OccultismWindow(bag, false));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        var original = context.originalTitle();
        if (machine)
            return original.getString().equals(path) ? Component.translatable("block.occultism." + path) : original;
        var name = Component.translatable("item.occultism." + path);
        return original.getString().equals("[" + name.getString() + "]") ? name : original;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // TabletLayouts.teleport defines the compass rose above topPos and the
        // independent player panel at y=158. Keep the entire native ring and frame.
        if (path.equals("wormhole_tablet"))
            return DesktopNativeLayout.builder().keep("tablet", new DesktopWindowBounds(3, -20, 176, 176), 0, 0).build();
        var view = context.nativeView();
        var body = DesktopNativeView.union(view.slots().stream().filter(slot -> !slot.player() && slot.active())
            .map(DesktopNativeView.Slot::bounds).toList()).orElse(view.automaticBounds());
        // The dark machine panels have a clear margin around the outer cells.
        // Keep a strip of that surface without the native title or outer border.
        if (machine && body.y() >= 22 && body.x() >= 4 && body.x() + body.width() + 4 <= view.imageBounds().width())
            body = new DesktopWindowBounds(body.x() - 4, body.y() - 4, body.width() + 8, body.height() + 8);
        var layout = DesktopNativeLayout.builder().keep("occultism", body, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 44);
    }
}
