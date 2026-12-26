package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import java.util.UUID;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.client.screen.TemplateManagerGUI", remap = false)
abstract class GadgetNameFieldMixin {
    @Shadow public static UUID gadgetUUID;
    @Shadow public static UUID templateUUID;
    @Shadow private int renderSlot;
    @Shadow private EditBox nameField;
    @Unique private static final UUID siu$emptySlot = new UUID(0, 0);
    @Unique private UUID siu$seenGadget;
    @Unique private UUID siu$seenTemplate;
    @Unique private boolean siu$emptyPanel;

    // Resizing rebuilds the field from the saved item. Keep the local draft on a
    // previously hosted screen. A slot change still refreshes it in updateAsNeeded.
    @WrapMethod(method = {"init", "m_7856_"}, remap = false, require = 1)
    private void siu$keepDraft(Operation<Void> init) {
        String draft = siu$seenTemplate == null ? null : nameField.getValue();
        init.call();
        if (draft != null) nameField.setValue(draft);
    }

    // The publisher compares both slots with the last rendered manager. With two
    // managers open, that comparison otherwise erases unsaved edits every frame.
    @WrapMethod(method = "updateAsNeeded", remap = false)
    private void siu$compareOwnSlots(Operation<Void> update) {
        if (DesktopNativeRenderTarget.current().isEmpty()) {
            update.call();
            return;
        }
        var previousGadget = gadgetUUID;
        var previousTemplate = templateUUID;
        try {
            gadgetUUID = siu$seenGadget;
            templateUUID = siu$seenTemplate;
            update.call();
            siu$seenGadget = gadgetUUID;
            siu$seenTemplate = templateUUID;
            siu$emptyPanel = siu$slotEmpty();
        } finally {
            gadgetUUID = previousGadget;
            templateUUID = previousTemplate;
        }
    }

    @Unique private boolean siu$slotEmpty() {
        return !((AbstractContainerScreen<?>) (Object) this).getMenu().getSlot(renderSlot).hasItem();
    }

    // Let an empty transition reset the camera and materials once. Repeating it
    // randomizes the shared mesh revision, forcing the other editor to rebuild
    // all vertex buffers every frame. Populated editors still use the real cache.
    @Inject(method = "updatePanelIfNeeded", at = @At("HEAD"), cancellable = true)
    private void siu$keepEmptyPanel(CallbackInfoReturnable<Boolean> result) {
        if (siu$emptyPanel && siu$slotEmpty() && DesktopNativeRenderTarget.current().isPresent()) {
            result.setReturnValue(false);
        }
    }

    // The 1.x editor reads both slot UUIDs on every render. A random UUID for
    // an empty slot falsely signals an item change and erases the current edit.
    @WrapOperation(method = "updateAsNeeded", require = 2, at = @At(value = "INVOKE",
            target = "Lcom/direwolf20/buildinggadgets2/util/GadgetNBT;getUUID(Lnet/minecraft/world/item/ItemStack;)Ljava/util/UUID;"))
    private UUID siu$stableEmptySlot(ItemStack stack, Operation<UUID> read) {
        return stack.isEmpty() && DesktopNativeRenderTarget.current().isPresent() ? siu$emptySlot : read.call(stack);
    }
}
