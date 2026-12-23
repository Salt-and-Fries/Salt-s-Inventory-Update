package com.salts_inventory_update.compat.titanium;

import com.buuz135.industrial.gui.conveyor.ContainerConveyor;
import com.buuz135.industrial.gui.transporter.ContainerTransporter;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the native translation keys for the selected upgrade. */
final class TransportWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private DesktopNativeLayout layout;

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (context.model() instanceof ContainerConveyor conveyor) {
            var upgrade = conveyor.getConveyor().getUpgradeMap().get(conveyor.getFacing());
            if (upgrade != null) {
                var item = BuiltInRegistries.ITEM.getKey(upgrade.getFactory().getUpgradeItem());
                return Component.translatable("conveyor.upgrade." + item.getNamespace() + "." + item.getPath());
            }
        } else if (context.model() instanceof ContainerTransporter transporter) {
            var upgrade = IndustrialVersion.tile(transporter).getTransporterTypeMap().get(transporter.getFacing());
            if (upgrade != null) return Component.translatable(upgrade.getFactory().getUpgradeItem().getDescriptionId());
        }
        return context.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        if (layout == null)
            layout = IndustrialLayout.transport(IndustrialLayout.augments(context.nativeView()), context.fontWidth(title(context)),
                    IndustrialVersion.TRANSPORT_HELP && context.model() instanceof ContainerTransporter);
        return layout;
    }
}
