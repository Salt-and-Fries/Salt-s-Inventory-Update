package com.salts_inventory_update.api.client.desktop;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public interface DesktopWindowContext<T, S> {
    Minecraft minecraft();

    /** The integration's model: its menu for container windows, its own model for client-only views. */
    T model();

    boolean inventoryAvailable();

    /** Eligible, visible contents. Hidden and disposed windows return false. */
    boolean visible();

    /** The desktop requests that retractable extensions show only their outer rim.
     * Keep fixed elements and the original placement footprint unchanged. */
    default boolean extensionsRetracted() { return false; }

    /** True for a shared, server-owned inventory companion. */
    boolean companion();

    /** Current parent session IDs; immutable and local to this connection. */
    java.util.List<Integer> companionOwnerSessionIds();

    DesktopWindowHandle windowHandle();

    /** The currently committed immutable surface. */
    DesktopWindowSurface surface();

    DesktopWindowEnvironment environment();

    DesktopGestureSnapshot gesture();

    boolean pointerCaptured();

    java.util.List<DesktopPopup> popups();

    /** Lifetime-owned scope; close individual observations when a subview stops using them. */
    DesktopWindowTasks tasks();

    default DesktopTransform surfaceTransform() { return new DesktopTransform(windowX(), windowY(), 1); }

    default DesktopTransform contentTransform() { return new DesktopTransform(contentX(), contentY(), 1); }

    Component originalTitle();

    int sessionId();

    String sourceKey();

    S state();

    List<Slot> containerSlots();

    int windowX();

    int windowY();

    int windowWidth();

    int windowHeight();

    /** Absolute GUI Y immediately below the window and its built-in bottom tabs, before attachments. */
    default int footerY() { return windowY() + windowHeight(); }

    /** Snapshot of a catalog result, never a player slot. Mutating the stack cannot alter the catalog. */
    final class CreativeItem {
        private final CreativeModeTab tab;
        private final String query;
        private final ItemStack source;
        private final ItemStack stack;

        public CreativeItem(CreativeModeTab tab, String query, ItemStack source) {
            this.tab = tab;
            this.query = query;
            // Copying can normalize tags or components (e.g. the rarity of a jetpack).
            // Only the original variant is a reliable key for native tab membership.
            this.source = source;
            this.stack = source.copy();
        }

        public CreativeModeTab tab() { return tab; }
        public String query() { return query; }
        public ItemStack stack() { return stack; }

        /**
         * Insert matching tab names and searched tags after the title of a mutable
         * tooltip. Exclude loader-specific searchable tabs from the list of owners.
         * A grouped result can supply an additional source tab when the displayed
         * stack differs from its catalog entry. Returns the insertion index for
         * details following the tabs, or zero for a category or empty tooltip.
         */
        public int insertCatalogLabels(List<Component> lines, Predicate<CreativeModeTab> searchable,
                                       boolean includeTabs, @Nullable CreativeModeTab sourceTab) {
            if (lines.isEmpty() || tab.getType() == CreativeModeTab.Type.CATEGORY) return 0;
            var search = query.strip().toLowerCase(Locale.ROOT);
            if (search.startsWith("#") && searchable.test(tab)) {
                String filter = search.substring(1);
                int separator = filter.indexOf(':');
                String namespace = separator < 0 ? "" : filter.substring(0, separator).strip();
                String path = filter.substring(separator + 1).strip();
                BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem()).tags().forEach(tag -> {
                    var id = tag.location();
                    if (id.getNamespace().contains(namespace) && id.getPath().contains(path))
                        lines.add(1, Component.literal("#" + id).withStyle(ChatFormatting.DARK_PURPLE));
                });
            }
            int position = 1;
            if (includeTabs) {
                var shown = new HashSet<String>();
                for (var candidate : CreativeModeTabs.tabs()) {
                    if (searchable.test(candidate) || !(candidate == sourceTab || candidate.contains(source))) continue;
                    var name = candidate.getDisplayName();
                    if (shown.add(name.getString())) lines.add(position++, name.copy().withStyle(ChatFormatting.BLUE));
                }
            }
            return position;
        }
    }

    /** Resolve the visible creative catalog entry at absolute GUI coordinates for this window. */
    default @Nullable CreativeItem creativeItemAt(double x, double y) { return null; }

    /** Present only while a creative category tab is selected. */
    default @Nullable DesktopCreativeGrid creativeGrid() { return null; }

    /** Absolute bounds reserved by the selected category before its search editor. */
    default @Nullable DesktopWindowBounds creativeCategoryControls(DesktopCreativeCategory owner) { return null; }

    /** Move a visible category to the requested row, clamped to its current contents. Reject stale tabs. */
    default boolean scrollCreativeGrid(CreativeModeTab tab, int firstRow) { return false; }

    int contentX();

    int contentY();

    int contentWidth();

    int contentHeight();

    /** Selected inventory transfer target, independent of text/keyboard focus. */
    boolean focused();

    boolean keyboardFocused();





    ItemStack carriedStack();

    boolean recipeBookVisible();

    boolean refreshRecipeBook();

    @Nullable Slot menuSlot(int menuSlotId);

    @Nullable Slot containerSlot(int containerSlotIndex);

    int menuSlotId(Slot slot);

    /** Visible item bounds for built-in inventory, character and storage slots. Empty for unexposed slots. */
    default java.util.Optional<DesktopWindowBounds> builtinSlotBounds(int menuSlotId) { return java.util.Optional.empty(); }

    int fontWidth(String text);

    int fontWidth(Component text);

    String trimToWidth(String text, int maxWidth);
}
