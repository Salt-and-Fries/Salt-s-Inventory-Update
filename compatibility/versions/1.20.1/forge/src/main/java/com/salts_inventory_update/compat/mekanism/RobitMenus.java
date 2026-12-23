package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.mekanism.mixin.ButtonAccess;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import com.salts_inventory_update.compat.mekanism.mixin.RobitAccess;
import mekanism.common.network.to_server.PacketGuiButtonPress;
import mekanism.common.network.to_server.PacketRobit;
import java.util.List;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.entity.IEntityContainer;
import mekanism.common.inventory.container.entity.robit.MainRobitContainer;
import mekanism.common.network.to_server.PacketGuiInteract;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Crafting and repair are vanilla menu subclasses. All five pages share the same live entity owner. */
final class RobitMenus {
    static final List<String> MENUS = List.of("main_robit", "inventory_robit", "smelting_robit",
            "crafting_robit", "repair_robit");

    private RobitMenus() {}

    private static EntityRobit owner(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof IEntityContainer<?> host) || !(host.getEntity() instanceof EntityRobit robit)
                || robit.level() != player.level() || !robit.isAlive()
                || player.level().getEntity(robit.getId()) != robit || !menu.stillValid(player)
                || !(menu instanceof ISecurityContainer access) || !MachinePackets.canAccess(player, access)) return null;
        return robit;
    }

    static void bind(MenuType<AbstractContainerMenu> type, String page) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return owner(player, menu) != null;
            }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
        MachinePackets.bind(type, PacketGuiButtonPress.class, PacketGuiButtonPress::decode, (context, packet) -> {
            var robot = owner(context.player(), context.menu());
            var click = (ButtonAccess) packet;
            if (robot == null || click.siu$robit() == null || click.siu$entity() != robot.getId()) {
                context.reject("Wrong Robit for navigation");
                return;
            }
            MachinePackets.handle(context, packet);
        });
        MachinePackets.bind(type, PacketGuiInteract.class, PacketGuiInteract::decode, (context, packet) -> {
            var robot = owner(context.player(), context.menu());
            var message = (GuiInteractionAccess) packet;
            var action = message.siu$entityAction();
            boolean allowed = robot != null && message.siu$entity() == robot.getId() && action != null && switch (action) {
                case NEXT_SECURITY_MODE, PREVIOUS_SECURITY_MODE -> true;
                case CONTAINER_TRACK_SKIN_SELECT, CONTAINER_STOP_TRACKING ->
                        context.menu() instanceof MainRobitContainer && message.siu$value() == MekanismContainer.SKIN_SELECT_WINDOW;
            };
            if (allowed) MachinePackets.handle(context, packet);
            else context.reject("Wrong Robit control");
        });
        if (!page.equals("main_robit")) return;
        MachinePackets.bind(type, PacketRobit.class, PacketRobit::decode, (context, packet) -> {
            var robot = owner(context.player(), context.menu());
            if (robot == null || ((RobitAccess) packet).siu$entity() != robot.getId()) {
                context.reject("Wrong Robit");
                return;
            }
            MachinePackets.handle(context, packet);
        });
    }
}
