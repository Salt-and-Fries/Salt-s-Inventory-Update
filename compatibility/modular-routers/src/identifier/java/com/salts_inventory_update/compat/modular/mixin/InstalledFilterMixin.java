package com.salts_inventory_update.compat.modular.mixin;

import me.desht.modularrouters.item.module.ModuleItem;
import me.desht.modularrouters.item.smartfilter.InspectionFilter;
import me.desht.modularrouters.item.smartfilter.ModFilter;
import me.desht.modularrouters.item.smartfilter.RegexFilter;
import me.desht.modularrouters.item.smartfilter.TagFilter;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ItemUtil.getStack returns a snapshot. The publisher saves a filter into
 * that snapshot and dirties the block without replacing the installed module. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.util.MFLocator", remap = false)
abstract class InstalledFilterMixin {
    @Shadow private void setFilterInModule(ItemStack module, ItemStack filter) { throw new AssertionError(); }

    @Inject(method = "setFilterStack", at = @At("HEAD"), cancellable = true)
    private void siu$saveInstalled(Player owner, ItemStack proposed, CallbackInfo ci) {
        if (!(owner instanceof ServerPlayer player)) return;
        var locator = (MFLocator) (Object) this;
        var socket = locator.routerAndSlot().orElse(null);
        if (socket == null || locator.itemType() != MFLocator.ItemType.FILTER) return;
        var version = ModList.get().getModContainerById("modularrouters").orElseThrow().getModInfo().getVersion().toString();
        if (!version.equals("26.1.2.2") && !version.equals("26.2.0.1")) return;
        var item = proposed.getItem();
        if (!(item instanceof RegexFilter || item instanceof InspectionFilter
                || item instanceof ModFilter || item instanceof TagFilter)) return;
        ci.cancel();
        if (player.isSpectator() || proposed.getCount() != 1 || socket.slot() < 0 || socket.slot() >= 9
                || locator.filterSlot() < 0 || locator.filterSlot() >= 9
                || Vec3.atCenterOf(socket.pos()).distanceToSqr(player.position()) > 64) return;
        var router = locator.getRouter(player.level()).orElse(null);
        if (router == null || router.isRemoved() || !router.isPermitted(player)) return;
        var module = locator.getModuleStack(player);
        var current = locator.getTargetItem(player);
        if (!(module.getItem() instanceof ModuleItem) || !current.is(item) || current.getCount() != 1) return;
        // Preserve all server-owned components and the module's other slots.
        if (item instanceof RegexFilter) {
            var patterns = RegexFilter.getRegexList(proposed);
            if (patterns.size() > RegexFilter.MAX_SIZE) return;
            RegexFilter.setRegexList(current, patterns);
        } else if (item instanceof InspectionFilter) {
            var rules = InspectionFilter.getComparisonList(proposed);
            if (rules.items().size() > InspectionFilter.MAX_SIZE) return;
            InspectionFilter.setComparisonList(current, rules);
        } else if (item instanceof ModFilter) {
            var mods = ModFilter.getModList(proposed);
            if (mods.size() > ModFilter.MAX_SIZE) return;
            ModFilter.setModList(current, mods);
        } else {
            TagFilter.setTagList(current, TagFilter.getTagList(proposed));
        }
        setFilterInModule(module, current);
        locator.setModuleStack(player, module);
    }
}
