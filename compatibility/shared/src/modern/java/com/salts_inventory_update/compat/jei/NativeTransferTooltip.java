package com.salts_inventory_update.compat.jei;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** Collect JEI's transfer messages even on releases without a GUI helper factory. */
final class NativeTransferTooltip implements ITooltipBuilder {
    private final List<Either<FormattedText, TooltipComponent>> lines = new ArrayList<>();

    static List<Component> lines(IRecipeTransferError error) {
        var builder = new NativeTransferTooltip();
        error.getTooltip(builder);
        return builder.toLegacyToComponents();
    }

    @Override public void add(FormattedText text) { lines.add(Either.left(text)); }
    @Override public void add(TooltipComponent component) { lines.add(Either.right(component)); }
    @Override public void addAll(Collection<? extends FormattedText> text) { text.forEach(this::add); }
    @Override public void clear() { lines.clear(); }
    @Override public List<Either<FormattedText, TooltipComponent>> getLines() { return lines; }

    // Newer JEI builders add this callback. The 1.21.1 Fabric API predates it.
    public void addKeyUsageComponent(String key, IJeiKeyMapping mapping) {
        if (!mapping.isUnbound()) add(Component.translatable(key, mapping.getTranslatedKeyMessage()));
    }

    // These callbacks supply ingredient identity for JEI's item tooltip renderer.
    // The desktop only consumes the transfer button's text.
    @Override public void setIngredient(ITypedIngredient<?> ingredient) {}
    @Override public void clearIngredient() {}

    // Both methods are part of the JEI 19 builder contract.
    public List<Component> toLegacyToComponents() {
        var result = new ArrayList<Component>();
        for (var line : lines) {
            line.left().ifPresent(text -> result.add(text instanceof Component component
                    ? component : Component.literal(text.getString())));
        }
        return result;
    }

    public void removeAll(List<Component> components) {
        lines.removeIf(line -> line.left().filter(components::contains).isPresent());
    }
}
