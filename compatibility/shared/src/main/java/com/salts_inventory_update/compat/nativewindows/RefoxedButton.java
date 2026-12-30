package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Inventory Tweaks ReFoxed controls. Buttons and shortcuts can be disabled independently. */
abstract class RefoxedButton implements DesktopBuiltinAttachment {
    static final class Bindings {
        private final Method sort, button, ranks, matches, quick, all, order, throwAll, handledElsewhere;
        private final KeyMapping player, inventory, either;
        private final RefoxedStorage.Rules rules;

        static Bindings bind(boolean legacy) {
            try {
                return new Bindings(legacy);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unsupported Inventory Tweaks client controls", failure);
            }
        }

        private Bindings(boolean legacy) throws ReflectiveOperationException {
            var config = RefoxedSort.type("config.InvTweaksConfig");
            sort = config.getMethod("isSortEnabled", boolean.class);
            button = config.getMethod("isButtonEnabled", boolean.class);
            ranks = legacy ? null : RefoxedSort.type("util.ClientSortOrder").getMethod("ranks", Player.class, boolean.class);
            quick = legacy ? null : config.getMethod("isQuickStackEnabled");
            all = legacy ? null : RefoxedSort.type("util.ClientUtils").getMethod("isQuickStackAllDown");
            order = legacy ? null : RefoxedSort.type("util.ClientSortOrder").getMethod("comparator");
            throwAll = legacy ? null : config.getMethod("isThrowAllEnabled");
            handledElsewhere = legacy ? null : RefoxedSort.type("util.ThrowAll").getMethod("isHandledElsewhere");
            rules = new RefoxedStorage.Rules();
            var keys = RefoxedSort.type("events.KeyMappings");
            player = (KeyMapping) keys.getField("SORT_PLAYER").get(null);
            inventory = (KeyMapping) keys.getField("SORT_INVENTORY").get(null);
            either = (KeyMapping) keys.getField("SORT_EITHER").get(null);
            // Respect the configured Forge/NeoForge modifier and GUI conflict context.
            matches = KeyMapping.class.getMethod("isActiveAndMatches", InputConstants.Key.class);
            // ReFoxed injects its player row even on machines. SIU owns these controls on
            // Inventory and on eligible storage through the same published settings.
            DesktopNativeView.claimPlayerWidget((type, label) ->
                    type.equals("invtweaks.gui.InvTweaksButtonSort")
                    || type.equals("invtweaks.gui.InvTweaksButtonQuickStack"));
        }

        boolean enabled(Method option, Object... args) {
            try {
                return option != null && (boolean) option.invoke(null, args);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Inventory Tweaks client config", failure);
            }
        }

        boolean matches(InputConstants.Key key, boolean storage, boolean overSlot) {
            try {
                return (boolean) matches.invoke(storage ? inventory : player, key)
                    || overSlot && (boolean) matches.invoke(either, key);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot query Inventory Tweaks key mappings", failure);
            }
        }

        @SuppressWarnings("unchecked")
        byte[] request(Player owner, AbstractContainerMenu storage) {
            if (ranks == null) return new byte[1];
            try {
                if (storage != null) return StorageRanks.order(storage, (Comparator<ItemStack>) order.invoke(null));
                var order = (IntList) ranks.invoke(null, owner, true);
                byte[] data = new byte[RefoxedSort.SLOTS];
                for (int i = 0; i < data.length; i++) data[i] = (byte) order.getInt(i);
                return data;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot rank Inventory Tweaks items", failure);
            }
        }
    }

    private final Bindings bindings;
    private final boolean storage;
    private boolean enabled, visible, quick;
    private List<DesktopWindowRegion> area = List.of();
    RefoxedButton(Bindings bindings, boolean storage) { this.bindings = bindings; this.storage = storage; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    protected boolean replaceButtons(AbstractContainerMenu menu) { return false; }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var owner = c.minecraft().player;
        boolean active = c.visible() && !c.companion() && owner != null && !owner.isCreative() && !owner.isSpectator();
        // ReFoxed excludes CraftingContainer inputs when placing sort and quick-stack buttons.
        if (storage && active && RefoxedStorage.grid(c.model())) active = false;
        if (storage && active) {
            try {
                Object override = bindings.rules.lookup(owner, c.model());
                boolean positioned = bindings.rules.explicitPosition(override);
                active = bindings.rules.enabled(override) && (RefoxedStorage.furnace(c.model())
                    ? RefoxedStorage.factoryControls(c.model(), positioned)
                    : positioned || c.containerSlots().size() >= 9);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect Inventory Tweaks storage settings", failure);
            }
        }
        enabled = active && bindings.enabled(bindings.sort, !storage);
        // Button visibility is independent of ReFoxed key and mouse shortcuts.
        boolean buttons = active && !replaceButtons(c.model());
        visible = buttons && enabled && bindings.enabled(bindings.button, !storage);
        quick = buttons && storage && bindings.enabled(bindings.quick);
        if (!visible && !quick) area = List.of();
    }

    // Preserve the original 14x16 tab, attached to the first external edge instead of covering
    // a resized grid's last column or scroll bar. Follow a moved trash tab on the same edge.
    static int top(int left, DesktopWindowRegion trash) {
        int y = 24;
        if (trash != null && trash.x() < left + 14 && trash.x() + trash.width() > left
                && trash.y() < y + 16 && trash.y() + trash.height() > y) {
            y = trash.y() + trash.height() + 2;
        }
        return y;
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        int count = (visible ? 1 : 0) + (quick ? 2 : 0);
        if (count == 0) return List.of();
        int x = c.windowWidth() - 2;
        // An explicit override can enable the three controls on a single-row hopper.
        // Move them up, then close the gaps if necessary. Keep the full hit targets.
        int step = count == 1 ? 18 : Math.max(16, Math.min(18, (c.windowHeight() - 18) / (count - 1)));
        int height = 16 + step * (count - 1);
        int y = storage ? Math.max(1, Math.min(24, c.windowHeight() - height - 1))
            : top(x, TrashSlotPanel.location(c.windowHandle()));
        if (storage) for (var r : c.surface().regions()) {
            if (r.y() >= y + height || r.y() + r.height() <= y || r.x() + r.width() <= x) continue;
            // A furnace's gear can flip to the right when the window nears
            // the left edge. Dock under the tab or against the open drawer.
            if (RefoxedStorage.furnace(c.model())) {
                int below = r.y() + r.height() + 2;
                if (below + height <= c.windowHeight()) y = below;
                else x = r.x() + r.width();
            } else x = r.x() + r.width() + 2;
        }
        if (area.size() != count || area.get(0).x() != x || area.get(0).y() != y
                || count > 1 && area.get(1).y() != y + step) {
            var regions = new ArrayList<DesktopWindowRegion>(count);
            for (int i = 0; i < count; i++) regions.add(
                DesktopWindowRegion.visualAndInteractive(x, y + step * i, 14, 16).withRole(DesktopHitRole.CONTROL));
            area = List.copyOf(regions);
        }
        return area;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return control(c, x, y) >= 0;
    }

    private int control(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var regions = regions(c);
        for (int i = 0; i < regions.size(); i++) {
            if (regions.get(i).contains(c.windowX(), c.windowY(), x, y)) return visible ? i : i + 1;
        }
        return -1;
    }

    protected abstract void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, int u, boolean hover);
    protected abstract boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var regions = regions(c);
        boolean shift = quick && bindings.enabled(bindings.all);
        for (int i = 0; i < regions.size(); i++) {
            var r = regions.get(i);
            int action = visible ? i : i + 1;
            int u = 14 * action + (action > 0 && shift ? 28 : 0);
            draw(c, c.windowX() + r.x(), c.windowY() + r.y(), u,
                r.contains(c.windowX(), c.windowY(), c.mouseX(), c.mouseY()));
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        int action = control(c, x, y);
        if (action < 0) return false;
        String label = switch (action) {
            case RefoxedStorage.DEPOSIT -> "invtweaks.button.quick_stack.to_container";
            case RefoxedStorage.WITHDRAW -> "invtweaks.button.quick_stack.to_player";
            default -> storage ? "key.invtweaks_sort_inventory.desc" : "key.invtweaks_sort_player.desc";
        };
        c.tooltip(Component.translatable(label).getString().lines().<Component>map(Component::literal).toList(), x, y);
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        int action = control(c, x, y);
        if (button != 0 || action < 0) return false;
        perform(c, action);
        return true;
    }

    protected final boolean canThrowAll(DesktopInputContext<AbstractContainerMenu, Void> c, int id) {
        var owner = c.minecraft().player;
        if (id < 0 || id > Short.MAX_VALUE || owner == null || owner.isCreative() || owner.isSpectator()
                || !c.visible() || c.companion() || !c.inventoryAvailable() || !c.carriedStack().isEmpty()
                || !bindings.enabled(bindings.throwAll) || bindings.enabled(bindings.handledElsewhere)) return false;
        if (!storage && (id < 9 || id > 44)) return false;
        var slot = c.menuSlot(id);
        if (slot == null || !slot.hasItem() || !slot.isActive() || !slot.mayPickup(owner)) return false;
        try {
            return !storage || bindings.rules.allowsDrop(owner, c.model(), id);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Inventory Tweaks drop settings", failure);
        }
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int id, InputConstants.Key key) {
        return enabled && bindings.matches(key, storage, storage ? id >= 0 : id >= 9 && id <= 44)
            && perform(c, RefoxedStorage.SORT);
    }

    private boolean perform(DesktopInputContext<AbstractContainerMenu, Void> c, int action) {
        if (!c.inventoryAvailable() || !c.carriedStack().isEmpty()) return false;
        var data = action == RefoxedStorage.SORT ? bindings.request(c.minecraft().player, storage ? c.model() : null)
            : new byte[]{(byte) (action + (c.shiftDown() ? 2 : 0))};
        if (!send(c, data)) return false;
        c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }
}
