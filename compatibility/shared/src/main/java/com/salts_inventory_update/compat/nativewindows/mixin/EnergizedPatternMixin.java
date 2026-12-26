package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Ask the matching upstream JEI tier to fill the current ghost pattern.
 * The 3x3 cells are templates, never ordinary crafting inputs. */
@Pseudo
@Mixin(targets = {
        "me.jddev0.ep.screen.AutoCrafterMenu",
        "me.jddev0.ep.screen.AdvancedAutoCrafterMenu",
        "me.jddev0.ep.screen.EliteAutoCrafterMenu"
}, remap = false)
abstract class EnergizedPatternMixin implements NativeCraftingOwner {
    @Unique private @Nullable DesktopNativeContext<?, ?> siu$patternOwner;

    @Override public @Nullable DesktopNativeContext<?, ?> siu$recipeOwner() { return siu$patternOwner; }
    @Override public void siu$recipeOwner(@Nullable DesktopNativeContext<?, ?> owner) { siu$patternOwner = owner; }

    @Override public String siu$craftTransferHandler() {
        return switch (getClass().getSimpleName()) {
            case "AutoCrafterMenu" -> "me.jddev0.ep.integration.jei.AutoCrafterTransferHandler";
            case "AdvancedAutoCrafterMenu" -> "me.jddev0.ep.integration.jei.AdvancedAutoCrafterTransferHandler";
            case "EliteAutoCrafterMenu" -> "me.jddev0.ep.integration.jei.EliteAutoCrafterTransferHandler";
            default -> throw new IllegalStateException("Unknown Energized Power crafter");
        };
    }

    @Override public boolean siu$hasCraftingGrid() {
        var menu = (AbstractContainerMenu) (Object) this;
        // EP disables the player grid during side I/O, and all pattern slots
        // during upgrades. In normal view only the selected pattern is active.
        if (!menu.getSlot(0).isActive()) return false;
        for (var slot : menu.slots)
            if (slot.isActive() && slot.getClass().getSuperclass().getSimpleName().equals("PatternSlot")) return true;
        return false;
    }
}
