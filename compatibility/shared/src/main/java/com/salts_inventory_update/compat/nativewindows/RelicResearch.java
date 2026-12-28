package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopGesturePhase;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspace;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Restore the native hold gesture on real player slots when the desktop replaces the inventory. */
abstract class RelicResearch implements DesktopBuiltinAttachment {
    static final class Bindings {
        private static final String ROOT = "it.hurts.sskirillss.relics.";
        private final Class<?> relic;
        private final KeyMapping key;
        private final Method held, overField, gather, cached;
        private final Field progress, previous;
        private final Constructor<? extends Screen> description;
        private final String hint;
        private final Predicate<KeyMapping> legacyPoll;

        Bindings(boolean forge, Predicate<KeyMapping> legacyPoll) throws ReflectiveOperationException {
            this.legacyPoll = legacyPoll;
            Class<?> hotkeys;
            try { hotkeys = Class.forName(ROOT + "init.RelicsHotkeys"); }
            catch (ClassNotFoundException olderRelease) { hotkeys = Class.forName(ROOT + "init.HotkeyRegistry"); }
            boolean modern = hotkeys.getSimpleName().equals("RelicsHotkeys");
            key = (KeyMapping) hotkeys.getField("RESEARCH_RELIC").get(null);
            held = modern ? hotkeys.getMethod("isHeld", KeyMapping.class) : null;
            overField = modern ? Class.forName(ROOT + "client.astral.AstralStorageOverlay").getMethod("isMouseOver") : null;
            relic = Class.forName(ROOT + (modern ? "api.relics.IRelicItem" : "items.relics.base.IRelicItem"));
            hint = modern ? "relics.description.researching.info" : "tooltip.relics.researching.info";

            var handler = Class.forName(ROOT + "client.handlers.DescriptionHandler");
            progress = handler.getDeclaredField("ticksCount");
            progress.setAccessible(true);
            previous = forge ? null : handler.getDeclaredField("ticksCountOld");
            if (previous != null) previous.setAccessible(true);
            var utils = Class.forName(ROOT + "client.screen.description.misc.DescriptionUtils");
            gather = utils.getMethod("gatherRelicStack", Player.class, int.class);
            // Relics 0.10 resumes the last viewed category. 0.8 and 0.12 open directly.
            cached = forge || modern ? null : utils.getMethod("openCachedScreen", relic, Player.class, int.class, Screen.class);
            description = cached != null ? null : Class.forName(ROOT + "client.screen.description."
                + (forge ? "" : "relic.") + "RelicDescriptionScreen").asSubclass(Screen.class)
                .getConstructor(Player.class, int.class, int.class, Screen.class);
        }

        void tooltip(ItemStack stack, List<Component> lines) {
            if (!relic.isInstance(stack.getItem())) return;
            var mc = Minecraft.getInstance();
            if (!mc.isSameThread() || mc.player == null
                    || mc.player.containerMenu != mc.player.inventoryMenu
                    || !DesktopClientApi.currentWorkspace().map(DesktopWorkspace::isNativeScreenActive).orElse(false)) return;
            // Recipe and storage previews may show the same relic, but research needs
            // the actual stack in the player's equipment or inventory.
            var slots = mc.player.inventoryMenu.slots;
            int slot = 5;
            while (slot < slots.size() && slots.get(slot).getItem() != stack) slot++;
            if (slot == slots.size()) return;
            // ItemMixin and ItemClientMixin use two single-space components around the
            // prompt, omitting only the translated line on non-container screens.
            var prompt = Component.translatable(hint, key.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY);
            // Reliquified Artifacts 0.5 inserts a fixed English hint even when the binding changed.
            if (stack.getItem().getClass().getName().startsWith("it.hurts.octostudios.rarcompat.")) {
                for (int i = 0; i < lines.size(); i++) {
                    if (!lines.get(i).getString().equals("Hold [Shift] to research...")) continue;
                    if (key.isUnbound()) lines.remove(i);
                    else lines.set(i, prompt);
                    return;
                }
            }
            if (key.isUnbound()) return;
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i - 1).getString().isBlank() && lines.get(i).getString().isBlank()) {
                    lines.add(i, prompt);
                    return;
                }
            }
        }

        boolean down() {
            if (key.isUnbound()) return false;
            try {
                return held == null ? legacyPoll.test(key)
                    : (boolean) held.invoke(null, key) && !(boolean) overField.invoke(null);
            } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        }

        void setProgress(int ticks) {
            try {
                if (previous != null) previous.setInt(null, Math.max(0, ticks - 1));
                progress.setInt(null, ticks);
            } catch (IllegalAccessException failure) { throw new IllegalStateException(failure); }
        }

        void open(Player player, int slotId, Screen desktop, Consumer<Screen> show) {
            try {
                var stack = (ItemStack) gather.invoke(null, player, slotId);
                if (stack.isEmpty() || !relic.isInstance(stack.getItem())) return;
                if (cached != null) cached.invoke(null, stack.getItem(), player, slotId, desktop);
                else show.accept(description.newInstance(player, player.inventoryMenu.containerId, slotId, desktop));
            } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot open relic research", failure); }
        }
    }

    private final Bindings bindings;
    private int slot = -1;
    private Item item;
    private int ticks;

    RelicResearch(Bindings bindings) { this.bindings = bindings; }

    final void poll(DesktopWindowContext<AbstractContainerMenu, Void> c, Screen desktop, double x, double y, Consumer<Screen> show) {
        var player = c.minecraft().player;
        if (desktop == null || player == null || !c.visible() || c.companion() || player.containerMenu != player.inventoryMenu
                || !c.carriedStack().isEmpty() || !bindings.down() || c.gesture().phase() != DesktopGesturePhase.NONE
                || !DesktopClientApi.currentWorkspace().map(DesktopWorkspace::isNativeScreenActive).orElse(false)) {
            reset();
            return;
        }
        int id = c.windowHandle().playerSlotAt(x, y);
        if (id < 0 || !bindings.relic.isInstance(player.inventoryMenu.getSlot(id).getItem().getItem())) {
            reset();
            return;
        }
        Item current = player.inventoryMenu.getSlot(id).getItem().getItem();
        if (id != slot || item != current) reset();
        item = current;
        slot = id;
        bindings.setProgress(++ticks);
        if (ticks >= 20 && DesktopClientApi.canDispatchOptimisticMutationNow()) {
            reset();
            bindings.open(player, id, desktop, show);
        }
    }

    private void reset() {
        if (ticks != 0) bindings.setProgress(0);
        ticks = 0;
        slot = -1;
        item = null;
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) { reset(); }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { reset(); }
}
