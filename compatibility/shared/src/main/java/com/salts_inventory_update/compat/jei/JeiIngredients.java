package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.RandomAccess;
import net.minecraft.network.chat.Component;

/** Read-only projection of a single JEI filter snapshot. Size-only queries
 * and offscreen cells do not need RecipeBrowserEntry objects. */
final class JeiIngredients extends AbstractList<RecipeBrowserEntry> implements RandomAccess {
    private final String uid;
    private final Object type;
    private final List<?> ingredients;

    JeiIngredients(String uid, Object type, List<?> snapshot) {
        this.uid = uid;
        this.type = type;
        // The supported JEI releases return Stream.toList(). Preserve indexed
        // scrolling if a provider ever supplies a sequential list instead.
        ingredients = snapshot instanceof RandomAccess ? snapshot : List.copyOf(snapshot);
    }

    /** JEI adds the configured owner after the renderer builds its (possibly immutable) lines. */
    static List<Component> withOwner(List<Component> lines, Optional<Component> owner) {
        if (owner.isEmpty()) return lines;
        Component name = owner.get();
        if (lines.size() > 1 && name.getString().equals(lines.get(lines.size() - 1).getString())) return lines;
        var tooltip = new ArrayList<Component>(lines.size() + 1);
        tooltip.addAll(lines);
        tooltip.add(name);
        return tooltip;
    }

    @Override public int size() { return ingredients.size(); }

    @Override public RecipeBrowserEntry get(int index) {
        return new RecipeBrowserEntry(uid, type, ingredients.get(index));
    }
}
