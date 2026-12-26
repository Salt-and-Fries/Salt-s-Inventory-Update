package com.salts_inventory_update.compat.ae2.nativeview;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Translate the synthetic desktop caption into AE2's embedded screen title. */
final class NativeContentTitle {
    private NativeContentTitle() {}

    static Component resolve(AbstractContainerMenu menu, Component title) {
        if (!(title.getContents() instanceof TranslatableContents text)
                || !text.getKey().startsWith("gui.ae2.DesktopWindow.")) return title;

        var siblings = title.getSiblings();
        // AE2 already names the crafting panel below its search results. Keep
        // the original short heading above them, even on a wireless terminal.
        if (siblings.isEmpty() && switch (text.getKey()) {
            case "gui.ae2.DesktopWindow.craftingterm" ->
                    menu.getClass().getName().equals("appeng.menu.me.items.CraftingTermMenu");
            case "gui.ae2.DesktopWindow.wirelesscraftingterm" ->
                    menu.getClass().getName().equals("appeng.menu.me.items.WirelessCraftingTermMenu");
            default -> false;
        }) return Component.translatable("gui.ae2.Terminal").withStyle(title.getStyle());

        if (!Component.translatable(text.getKey()).getString().equals(text.getKey())) return title;
        // Unnamed addon menus fall back to the native screen-document title.
        // MenuTypeBuilder may append a custom name after the untranslated key.
        var nativeTitle = Component.empty().withStyle(title.getStyle());
        int first = !siblings.isEmpty() && siblings.get(0).getString().equals(" - ") ? 1 : 0;
        for (int i = first; i < siblings.size(); i++) nativeTitle.append(siblings.get(i).copy());
        return nativeTitle;
    }
}
