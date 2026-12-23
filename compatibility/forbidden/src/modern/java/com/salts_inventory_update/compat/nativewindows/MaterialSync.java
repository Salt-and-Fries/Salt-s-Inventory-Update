package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** InsertMoltenMaterialPayload has no position or session. Compare the
 * actual menu-owned storage, preserving its order and avoiding unrelated
 * machines' packets. The opening buffer already contains both snapshots. */
final class MaterialSync implements DesktopServerWindowHandler<AbstractContainerMenu, MaterialSync.State> {
    static final Identifier MATERIALS = Identifier.fromNamespaceAndPath("salts_inventory_compat", "fa/materials");
    static final Identifier SELECTION = Identifier.fromNamespaceAndPath("salts_inventory_compat", "fa/selection");

    static final class State {
        List<MoltenMaterial> materials;
        Optional<?> selection;
        State(ClibanoMenu menu) {
            materials = menu.getStoredMaterials().getAll();
            selection = menu.getSelectedMaterialState().getSelected();
        }
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof ClibanoMenu;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        return new State((ClibanoMenu) context.menu());
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        // Only visible smelters need display updates. Selection clicks also
        // get an immediate confirmation through the authenticated handler.
        if (!context.visible() || context.player().tickCount % 4 != 0) return;
        var menu = (ClibanoMenu) context.menu();
        var state = context.state();
        var current = menu.getStoredMaterials().getAll();
        if (!current.equals(state.materials)) {
            state.materials = current;
            context.sendToClient(MATERIALS, menu.getStoredMaterials(), MaterialStorage.STREAM_CODEC);
        }
        var selected = menu.getSelectedMaterialState().getSelected();
        if (!selected.equals(state.selection)) {
            state.selection = selected;
            context.sendToClient(SELECTION, menu.getSelectedMaterialState(), SelectedSlotState.STREAM_CODEC);
        }
    }
}
