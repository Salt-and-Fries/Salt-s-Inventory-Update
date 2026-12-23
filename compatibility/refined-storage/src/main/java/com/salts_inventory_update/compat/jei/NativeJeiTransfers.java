package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferPlan;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTransferRect;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.refined.RefinedRecipeTarget;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Invoke approved network and pattern providers through JEI's own handler and preview. */
final class NativeJeiTransfers {
    private NativeJeiTransfers() {}
    private static final String AE_HANDLERS = "tamaized.ae2jeiintegration.integration.modules.jei.transfer.";
    private static final String UNIVERSAL = "mezz.jei.library.recipes.UniversalRecipeTransferHandlerAdapter";
    private static final ClassValue<Field> UNIVERSAL_HANDLER = new ClassValue<>() {
        @Override protected Field computeValue(Class<?> adapter) {
            try {
                Field field = adapter.getDeclaredField("universalRecipeTransferHandler");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException failure) {
                throw new IllegalStateException("Cannot identify the JEI universal transfer provider", failure);
            }
        }
    };

    static @Nullable RecipeBrowserTransferPlan plan(AbstractContainerMenu menu,
            IRecipeLayoutDrawable<?> layout, IRecipeTransferHandler<AbstractContainerMenu, Object> handler,
            Supplier<?> tooltipBuilder) {
        if (!(menu instanceof NativeRecipeMenu target) || !target.siu$hasRecipeTarget()) return null;
        String name = nativeHandlerName(handler);
        if (target instanceof RefinedRecipeTarget) {
            boolean pattern = menu.getClass().getName().equals(
                    "com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu");
            if (!RefinedRecipeTarget.accepts(pattern, name)) return null;
        } else if (!(name.equals(AE_HANDLERS + "UseCraftingRecipeTransfer")
                || name.equals(AE_HANDLERS + "EncodePatternTransferHandler"))) return null;
        var player = Minecraft.getInstance().player;
        var rect = layout.getRecipeTransferButtonArea();
        if (player == null || rect.getWidth() <= 0 || rect.getHeight() <= 0) return null;
        var slots = layout.getRecipeSlotsView();
        var recipe = layout.getRecipe();
        // The native handler knows the network and virtual pattern slots.
        // JEI's preview never performs transfers or sends an action.
        var preview = handler.transferRecipe(menu, recipe, slots, player, false, false);
        if (preview != null && preview.getType() == IRecipeTransferError.Type.INTERNAL) return null;
        boolean enabled = preview == null || preview.getType().allowsTransfer;
        var action = new RecipeBrowserNativeTransfer.Action(enabled,
                () -> nativeTransferTooltip(preview, name, tooltipBuilder), maximum -> {
            if (!enabled || player != Minecraft.getInstance().player || !target.siu$hasRecipeTarget()) return;
            target.siu$invokeRecipeTransfer(() ->
                    handler.transferRecipe(menu, recipe, slots, player, maximum, true));
        });
        return new RecipeBrowserTransferPlan(new RecipeBrowserTransferRect(rect.getX(), rect.getY(),
                rect.getWidth(), rect.getHeight()), List.of(), List.of(), action);
    }

    private static String nativeHandlerName(IRecipeTransferHandler<?, ?> handler) {
        // AE2's encoder and RS processing recipes are universal. Inspect its owner, then preview and
        // activate through the same adapter that JEI returned for this menu.
        if (!handler.getClass().getName().equals(UNIVERSAL)) return handler.getClass().getName();
        try {
            return UNIVERSAL_HANDLER.get(handler.getClass()).get(handler).getClass().getName();
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read the JEI universal transfer provider", failure);
        }
    }

    private static List<Component> nativeTransferTooltip(@Nullable IRecipeTransferError preview, String handler,
            Supplier<?> tooltipBuilder) {
        // The pack JEI exposes its builder through IGuiHelper. The older JEI
        // compile target has the same builder interface but no factory yet.
        if (preview != null && tooltipBuilder.get() instanceof ITooltipBuilder builder) {
            preview.getTooltip(builder);
            var lines = new ArrayList<Component>();
            for (var line : builder.getLines()) {
                line.left().ifPresent(text -> lines.add(text instanceof Component component
                        ? component : Component.literal(text.getString())));
            }
            if (!lines.isEmpty()) return lines;
        }
        var label = Component.translatable(handler.equals(AE_HANDLERS + "EncodePatternTransferHandler")
                ? "ae2.rei_jei_integration.encode_pattern" : "jei.tooltip.transfer");
        if (preview != null && !preview.getType().allowsTransfer) label.withStyle(net.minecraft.ChatFormatting.RED);
        return List.of(label);
    }
}
