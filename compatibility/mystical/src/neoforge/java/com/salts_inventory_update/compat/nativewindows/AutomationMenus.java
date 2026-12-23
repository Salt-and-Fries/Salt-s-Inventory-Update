package com.salts_inventory_update.compat.nativewindows;

import com.blakebr0.mysticalautomation.container.slot.FakeSlot;
import com.blakebr0.mysticalautomation.container.slot.HiddenSlot;
import com.blakebr0.mysticalautomation.network.payload.EnchanternatorSelectLevelPayload;
import com.blakebr0.mysticalautomation.network.payload.InfuserSelectIndexPayload;
import com.blakebr0.mysticalautomation.network.payload.SetFakeRecipeSlotPayload;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.util.IFakeRecipeContainer;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class AutomationMenus {
    private AutomationMenus() {}

    private static final DesktopMenuBindings.SlotAccess SLOTS = new DesktopMenuBindings.SlotAccess() {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            return slot instanceof FakeSlot || slot instanceof HiddenSlot;
        }
    };

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(
                MysticalMenus.AUTOMATION, AutomationMenus::install));
    }

    static void install() {
        for (var name : MysticalMenus.AUTOMATED) {
            var type = MysticalMenus.bind(MysticalMenus.AUTOMATION + ":" + name, SLOTS);
            if (type == null) continue;
            if (name.equals("infuser"))
                DesktopServerApi.registerNativePayload(type, InfuserSelectIndexPayload.TYPE.id(),
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) AutomationMenus::index);
            if (name.equals("enchanternator"))
                DesktopServerApi.registerNativePayload(type, EnchanternatorSelectLevelPayload.TYPE.id(),
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) AutomationMenus::level);
            if (MysticalMenus.hasRecipe(name))
                DesktopServerApi.registerNativePayload(type, SetFakeRecipeSlotPayload.TYPE.id(),
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) AutomationMenus::recipe);
        }
    }

    private static BlockEntity machine(DesktopServerPayloadContext<AbstractContainerMenu> ctx) {
        if (!ctx.visible() || ctx.player().isSpectator() || !(ctx.menu() instanceof DesktopNativeBlockSource source)) return null;
        var position = source.desktopSourcePosition();
        return position == null ? null : ctx.player().level().getBlockEntity(position);
    }

    private static void index(DesktopServerPayloadContext<AbstractContainerMenu> ctx) {
        if (!(machine(ctx) instanceof InfuserTileEntity machine)) return;
        var packet = DesktopPayloadCodecs.decode(ctx.player().registryAccess(), InfuserSelectIndexPayload.STREAM_CODEC, ctx.data());
        if (!packet.pos().equals(machine.getBlockPos()) || !MysticalMenus.selectable(packet.index())) return;
        machine.setSelectedIndex(machine.getSelectedIndex() == packet.index() ? 0 : packet.index());
        ctx.broadcastChanges();
    }

    private static void level(DesktopServerPayloadContext<AbstractContainerMenu> ctx) {
        if (!(machine(ctx) instanceof EnchanternatorTileEntity machine)) return;
        var packet = DesktopPayloadCodecs.decode(ctx.player().registryAccess(), EnchanternatorSelectLevelPayload.STREAM_CODEC, ctx.data());
        if (!packet.pos().equals(machine.getBlockPos()) || !MysticalMenus.selectable(packet.level())) return;
        machine.setSelectedLevel(machine.getSelectedLevel() == packet.level() ? 0 : packet.level());
        ctx.broadcastChanges();
    }

    private static void recipe(DesktopServerPayloadContext<AbstractContainerMenu> ctx) {
        if (machine(ctx) == null || !(ctx.menu() instanceof IFakeRecipeContainer recipe)) return;
        var packet = DesktopPayloadCodecs.decode(ctx.player().registryAccess(), SetFakeRecipeSlotPayload.STREAM_CODEC, ctx.data());
        if (packet.slot() < 0 || packet.slot() >= ctx.menu().slots.size()
                || !(ctx.menu().getSlot(packet.slot()) instanceof FakeSlot slot)) return;
        recipe.setFakeRecipeSlot(slot, packet.stack().copyWithCount(1));
        ctx.broadcastChanges();
    }
}
