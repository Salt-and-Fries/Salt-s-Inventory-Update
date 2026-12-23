package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.common.network.serverbound.ChangeTabPayload;
import com.stal111.forbidden_arcanus.common.network.serverbound.CraftWandPayload;
import com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Only the three original menu operations are forwarded. They resolve
 * against the authenticated owner, independently of player.containerMenu. */
final class ForbiddenVersion {
    static final boolean WAND_DESK = true;
    private ForbiddenVersion() {}

    static void register() {
        ForbiddenMachines.bind(ForbiddenMachines.FORGE, false, null);
        var clibano = ForbiddenMachines.bind(ForbiddenMachines.CLIBANO, true, null);
        if (clibano != null) {
            DesktopServerApi.registerWindow(clibano, new MaterialSync());
            DesktopServerApi.registerNativePayload(clibano, ToggleSlotPayload.TYPE.id(), ForbiddenVersion::select);
        }
        var wand = ForbiddenMachines.bind(ForbiddenMachines.WAND, false, null);
        if (wand != null) {
            DesktopServerApi.registerNativePayload(wand, ChangeTabPayload.TYPE.id(), ForbiddenVersion::tab);
            DesktopServerApi.registerNativePayload(wand, CraftWandPayload.TYPE.id(), ForbiddenVersion::craft);
        }
    }

    private static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return context.visible() && !context.player().isSpectator() && context.menu().stillValid(context.player());
    }

    private static void select(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof ClibanoMenu menu) || !active(context)) return;
        var request = DesktopPayloadCodecs.decode(context.player().registryAccess(), ToggleSlotPayload.STREAM_CODEC,
                context.data()).state().getSelected();
        var actual = menu.getSelectedMaterialState();
        // The native screen sends the post-click state. A repeated request
        // must not toggle it off, and a recipe must really be a Clibano alloy.
        boolean valid = request.isEmpty() || request.get().map(
                material -> menu.getStoredMaterials().getAll().stream().anyMatch(m -> m.type().equals(material)),
                key -> context.player().level().recipeAccess().byKey(key)
                        .filter(recipe -> recipe.value() instanceof ClibanoAlloyingRecipe).isPresent());
        if (valid && !actual.getSelected().equals(request)) actual.toggleSlot(request.orElse(null));
        context.sendToClient(MaterialSync.SELECTION, actual, SelectedSlotState.STREAM_CODEC);
        if (context.state() instanceof MaterialSync.State state) state.selection = actual.getSelected();
    }

    private static void tab(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof WandDeskMenu menu) || !active(context)) return;
        var tab = DesktopPayloadCodecs.decode(context.player().registryAccess(), ChangeTabPayload.STREAM_CODEC,
                context.data()).tab();
        // TabbedContainerMenu assigns list.indexOf directly. An unknown
        // client tab would otherwise leave this data slot at minus one.
        if (!WandDeskMenu.EDIT_WAND.equals(tab) && !WandDeskMenu.EDIT_SPELLS.equals(tab)) return;
        menu.setActiveTab(tab);
        context.broadcastChanges();
    }

    private static void craft(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof WandDeskMenu menu) || !active(context)) return;
        DesktopPayloadCodecs.decode(context.player().registryAccess(), CraftWandPayload.STREAM_CODEC, context.data());
        if (!WandDeskMenu.EDIT_WAND.equals(menu.getActiveTab()) || !menu.getSlot(0).hasItem()
                || !menu.canCraftWand()) return;
        menu.craftWand();
        context.broadcastChanges();
    }
}
