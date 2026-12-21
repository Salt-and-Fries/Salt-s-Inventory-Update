package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import com.salts_inventory_update.compat.equipment.EquipmentPanelSelection;
import static com.salts_inventory_update.compat.equipment.EquipmentPanelSelection.Kind.CURIOS;
import java.util.UUID;
import io.netty.buffer.Unpooled;
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.client.CuriosKeyMappings;

public final class CuriosClientIntegration {
    static final Identifier ART = Identifier.fromNamespaceAndPath("curios", "textures/gui/curios/inventory.png");
    private static int heldDesktopKey = -1;
    private CuriosClientIntegration() { }
    public static void initialize() {
        DesktopMenuFactories.register(CuriosIntegration.MENU.get(), (minecraft, player, id, data) -> {
            RegistryFriendlyByteBuf buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
            try {
                var menu = new CuriosDesktopMenu(id, player.getInventory(), buffer);
                if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Curios opening data");
                return menu;
            } finally { buffer.release(); }
        });
        DesktopClientApi.registerWindow(CuriosIntegration.MENU.get(), new CuriosPanelDefinition());
        DesktopClientApi.registerBuiltinAttachment(CuriosIntegration.id("curios_character_button"),
            DesktopWorkspaceWindow.Kind.CHARACTER, CuriosCharacterButton::new);
        // A GUI does not enqueue gameplay key-mapping clicks. Handle only keys the desktop
        // leaves unconsumed, so typing in search/name fields and modal input retain priority.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.KeyPressed.Post event) -> {
            var mc = Minecraft.getInstance();
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (mc.player == null || !mc.isWindowActive() || !DesktopClientApi.isDesktopAvailable()
                || workspace == null || !workspace.isNativeScreenActive() || mc.gui.screen() != event.getScreen()
                || !CuriosKeyMappings.OPEN_CURIOS_INVENTORY.get().matches(event.getKeyEvent())) return;
            // Screen events include repeats. One physical press must toggle exactly once.
            if (heldDesktopKey != event.getKey()) {
                heldDesktopKey = event.getKey();
                toggle(workspace.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER));
            }
            event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((InputEvent.Key event) -> {
            if (event.getAction() == InputConstants.RELEASE && event.getKey() == heldDesktopKey) heldDesktopKey = -1;
            else if (event.getAction() == InputConstants.PRESS && Minecraft.getInstance().gui.screen() == null
                && CuriosKeyMappings.OPEN_CURIOS_INVENTORY.get().matches(event.getKeyEvent())) heldDesktopKey = event.getKey();
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ClientTickEvent.Post event) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null) EquipmentPanelSelection.DESKTOP.clear();
            if (mc.player == null || !mc.isWindowActive()) { heldDesktopKey = -1; return; }
            if (!DesktopClientApi.isDesktopAvailable() || mc.gui.screen() != null) return;
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (!CuriosKeyMappings.OPEN_CURIOS_INVENTORY.get().consumeClick()) return;
            if (workspace == null) {
                DesktopClientApi.openPlayerWorkspace();
                workspace = DesktopClientApi.currentWorkspace().orElse(null);
            }
            if (workspace != null) toggle(workspace.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER));
        });
    }
    static void toggle(DesktopWindowHandle owner) {
        if (!owner.isOpen() || !DesktopClientApi.isDesktopAvailable()) return;
        if (!EquipmentPanelSelection.DESKTOP.request(owner.instanceId(), CURIOS, System.nanoTime())) return;
        ClientPacketDistributor.sendToServer(new CuriosIntegration.Open(owner.instanceId()));
    }
    static void opened(UUID owner, DesktopWindowHandle panel) {
        if (!EquipmentPanelSelection.DESKTOP.accept(owner, CURIOS, panel)) panel.close();
    }
    static void closeAttached(UUID owner) { EquipmentPanelSelection.DESKTOP.close(owner, CURIOS); }
    static void closed(UUID owner, DesktopWindowHandle panel) { EquipmentPanelSelection.DESKTOP.closed(owner, CURIOS, panel); }
}
