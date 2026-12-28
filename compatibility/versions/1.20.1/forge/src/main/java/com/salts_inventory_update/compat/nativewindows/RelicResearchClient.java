package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.compat.ResourceIds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public final class RelicResearchClient extends RelicResearch {
    private RelicResearchClient(Bindings bindings) { super(bindings); }

    public static void initialize() throws ReflectiveOperationException {
        var bindings = new Bindings(true, mapping -> mapping.getKey().getType() == InputConstants.Type.KEYSYM
            && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), mapping.getKey().getValue()));
        for (var kind : new DesktopWorkspaceWindow.Kind[] {
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, DesktopWorkspaceWindow.Kind.CHARACTER }) {
            var id = ResourceIds.of("salts_inventory_compat",
                kind == DesktopWorkspaceWindow.Kind.CHARACTER ? "relics/character" : "relics/inventory");
            DesktopClientApi.registerBuiltinAttachment(id, kind, () -> new RelicResearchClient(bindings));
        }
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, (ItemTooltipEvent event) ->
            bindings.tooltip(event.getItemStack(), event.getToolTip()));
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var mc = c.minecraft();
        var window = mc.getWindow();
        poll(c, mc.screen, mc.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth(),
            mc.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight(), mc::setScreen);
    }
}
