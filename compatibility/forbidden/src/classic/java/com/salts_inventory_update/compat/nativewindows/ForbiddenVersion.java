package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ResiduesStorage;
import com.stal111.forbidden_arcanus.common.inventory.clibano.ClibanoMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The original residue packet resolves through player.containerMenu.
 * Mirror the owning block's residue map only for this visible session. */
final class ForbiddenVersion implements DesktopServerWindowHandler<AbstractContainerMenu, ResiduesStorage> {
    static final boolean WAND_DESK = false;
    static final ResourceLocation RESIDUES = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "fa/residues");

    static void register() {
        var slots = SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS;
        ForbiddenMachines.bind(ForbiddenMachines.FORGE, false, slots);
        var type = ForbiddenMachines.bind(ForbiddenMachines.CLIBANO, true, slots);
        if (type != null) DesktopServerApi.registerWindow(type, new ForbiddenVersion());
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof ClibanoMenu;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public ResiduesStorage createState(DesktopServerSessionContext<AbstractContainerMenu, ResiduesStorage> context) {
        var snapshot = new ResiduesStorage();
        snapshot.getResidueTypeAmountMap().putAll(((ClibanoMenu) context.menu()).getResidueData());
        return snapshot;
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, ResiduesStorage> context) {
        if (!context.visible()) return;
        var current = ((ClibanoMenu) context.menu()).getResidueData();
        var previous = context.state().getResidueTypeAmountMap();
        if (previous.equals(current)) return;
        previous.clear();
        previous.putAll(current);
        context.sendToClient(RESIDUES, context.state(), ResiduesStorage.STREAM_CODEC);
    }
}
