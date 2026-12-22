package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Inventory Tweaks ReFoxed player controls. The widget and the key bindings can be disabled separately. */
abstract class RefoxedButton implements DesktopBuiltinAttachment {
    static final class Bindings {
        private final Method sort, button, ranks, matches;
        private final KeyMapping player, either;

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
            var keys = RefoxedSort.type("events.KeyMappings");
            player = (KeyMapping) keys.getField("SORT_PLAYER").get(null);
            either = (KeyMapping) keys.getField("SORT_EITHER").get(null);
            // Respect the configured Forge/NeoForge modifier and GUI conflict context.
            matches = KeyMapping.class.getMethod("isActiveAndMatches", InputConstants.Key.class);
        }

        boolean enabled(Method option) {
            try {
                return (boolean) option.invoke(null, true);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Inventory Tweaks client config", failure);
            }
        }

        boolean matches(InputConstants.Key key, boolean overSlot) {
            try {
                return (boolean) matches.invoke(player, key) || overSlot && (boolean) matches.invoke(either, key);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot query Inventory Tweaks key mappings", failure);
            }
        }

        byte[] request(Player owner) {
            if (ranks == null) return new byte[1];
            try {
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
    private boolean enabled, visible;
    private List<DesktopWindowRegion> area = List.of();
    RefoxedButton(Bindings bindings) { this.bindings = bindings; }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) { tick(c); }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var owner = c.minecraft().player;
        enabled = c.visible() && !c.companion() && owner != null && !owner.isCreative()
            && !owner.isSpectator() && bindings.enabled(bindings.sort);
        visible = enabled && bindings.enabled(bindings.button);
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
        if (!visible) return List.of();
        int x = c.windowWidth() - 2;
        int y = top(x, TrashSlotPanel.location(c.windowHandle()));
        if (area.isEmpty() || area.get(0).x() != x || area.get(0).y() != y) {
            area = List.of(DesktopWindowRegion.visualAndInteractive(x, y, 14, 16).withRole(DesktopHitRole.CONTROL));
        }
        return area;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return !regions(c).isEmpty() && area.get(0).contains(c.windowX(), c.windowY(), x, y);
    }

    protected abstract void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, boolean hover);
    protected abstract boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data);

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (regions(c).isEmpty()) return;
        var r = area.get(0);
        draw(c, c.windowX() + r.x(), c.windowY() + r.y(),
            r.contains(c.windowX(), c.windowY(), c.mouseX(), c.mouseY()));
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!occludes(c, x, y)) return false;
        c.tooltip(Component.translatable("key.invtweaks_sort_player.desc"), x, y);
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (button != 0 || !occludes(c, x, y)) return false;
        sort(c);
        return true;
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int id, InputConstants.Key key) {
        return enabled && bindings.matches(key, id >= 9 && id <= 44) && sort(c);
    }

    private boolean sort(DesktopInputContext<AbstractContainerMenu, Void> c) {
        if (!enabled || !c.inventoryAvailable() || !c.carriedStack().isEmpty()) return false;
        if (!send(c, bindings.request(c.minecraft().player))) return false;
        c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }
}
