package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowHandle;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Relics owns the entire Astral Storage view, eligibility, gestures, packets and server mutations. */
public final class RelicsSatchel implements DesktopBuiltinAttachment {
    private static final ResourceLocation SATCHEL = ResourceLocation.fromNamespaceAndPath("relics", "astral_satchel");
    private final Bridge bridge;

    private RelicsSatchel(Bridge bridge) { this.bridge = bridge; }

    public static void initialize() throws ReflectiveOperationException {
        // Older Relics releases have neither the item nor its overlay.
        if (!BuiltInRegistries.ITEM.containsKey(SATCHEL)) return;
        var bridge = new Bridge();
        DesktopClientApi.registerBuiltinAttachment(
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "relics/astral_satchel"),
            DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new RelicsSatchel(bridge));
        DesktopClientApi.registerBuiltinAttachment(
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "relics/astral_character"),
            DesktopWorkspaceWindow.Kind.CHARACTER, () -> new RelicsSatchel(bridge));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, bridge::press);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, bridge::key);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, bridge::drag);
        NeoForge.EVENT_BUS.addListener(bridge::render);
        NeoForge.EVENT_BUS.addListener(bridge::closing);
    }

    @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                   int slotId, MouseButtonEvent event) {
        var mc = c.minecraft();
        var player = mc.player;
        if (bridge.mirror != null || event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.hasShiftDown()
                || player == null || mc.screen == null || player.containerMenu != player.inventoryMenu
                || c.companion() || !c.visible() || !c.carriedStack().isEmpty()
                || !player.inventoryMenu.getSlot(slotId).getItem().is(BuiltInRegistries.ITEM.get(SATCHEL))
                || c.windowHandle().playerSlotAt(event.x(), event.y()) != slotId
                || !DesktopClientApi.canDispatchOptimisticMutationNow()) return false;
        var mirror = new Mirror(mc.screen, c.windowHandle(), player);
        boolean handled = bridge.dispatch(mirror, event.x(), event.y(), event.button());
        if (bridge.owns(mirror)) bridge.mirror = mirror;
        return handled;
    }

    @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                 int slotId, KeyEvent event) {
        var mc = c.minecraft();
        var player = mc.player;
        if (slotId < 0 || !mc.options.keyDrop.matches(event.key(), event.scancode()) || player == null
                || player.containerMenu != player.inventoryMenu || !c.carriedStack().isEmpty()) return false;
        var slot = player.inventoryMenu.getSlot(slotId);
        if (!slot.hasItem() || !bridge.canDeposit(player, slot)) return false;
        if (DesktopItemSources.isSlotLocked(player, slot) || bridge.locked(player, slot)) return true;
        return bridge.deposit(player, slotId, event.hasControlDown());
    }

    @Override public boolean inventoryOutsidePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                     MouseButtonEvent event) {
        var player = c.minecraft().player;
        if (player == null || player.containerMenu != player.inventoryMenu || c.carriedStack().isEmpty()
                || (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT && event.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT))
            return false;
        return bridge.deposit(player, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT);
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (bridge.mirror != null && bridge.live(c.minecraft().screen)) bridge.preview(c);
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (bridge.mirror != null && bridge.mirror.owner == c.windowHandle()) bridge.live(c.minecraft().screen);
    }

    @Override public void suspended(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (bridge.mirror != null && bridge.mirror.owner == c.windowHandle()) bridge.release();
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> c) { suspended(c); }

    /**
     * A coordinate adapter for Relics' container-only event handlers. Never installed as a screen,
     * never opens a new menu and never routes a click through vanilla's container transport.
     */
    private static final class Mirror extends AbstractContainerScreen<InventoryMenu> {
        final Screen desktop;
        final DesktopWindowHandle owner;

        Mirror(Screen desktop, DesktopWindowHandle owner, LocalPlayer player) {
            super(player.inventoryMenu, player.getInventory(), Component.empty());
            this.desktop = desktop;
            this.owner = owner;
            this.minecraft = Minecraft.getInstance();
            size();
        }

        void size() { width = desktop.width; height = desktop.height; }
        void point(double x, double y) {
            int id = owner.playerSlotAt(x, y);
            hoveredSlot = id < 0 ? null : menu.getSlot(id);
        }

        // Native drag distribution calls findSlot(), which uses these vanilla slot coordinates.
        @Override protected boolean isHovering(int x, int y, int w, int h, double mouseX, double mouseY) {
            return hoveredSlot != null && hoveredSlot.x == x && hoveredSlot.y == y;
        }

        @Override public boolean mouseReleased(double x, double y, int button) { return owner.cancelInput(); }
        @Override protected void renderBg(GuiGraphics g, float tick, int x, int y) { }
    }

    private static final class Bridge {
        private static final String ROOT = "it.hurts.sskirillss.relics.";
        private final Class<?> bag = Class.forName(ROOT + "items.AstralSatchelItem");
        private final Method canDeposit = bag.getMethod("isDepositSlot", Player.class, Slot.class);
        private final Method locked = bag.getMethod("isLocked", Player.class, Slot.class);
        private final Method inside = Class.forName(ROOT + "client.astral.AstralSpace").getMethod("isActive");
        private final Constructor<? extends CustomPacketPayload> drop = Class.forName(
            ROOT + "network.packets.item.astral_satchel.C2SDepositAstralSatchelItem").asSubclass(CustomPacketPayload.class)
            .getConstructor(int.class, int.class, boolean.class);
        private final Class<?> overlay = Class.forName(ROOT + "client.astral.AstralStorageOverlay");
        private final Method press = overlay.getMethod("onPress", ScreenEvent.MouseButtonPressed.Pre.class);
        private final Method key = overlay.getMethod("onKey", ScreenEvent.KeyPressed.Pre.class);
        private final Method foreground = overlay.getMethod("onRender", ContainerScreenEvent.Render.Foreground.class);
        private final Method tooltip = overlay.getMethod("onRenderPost", ScreenEvent.Render.Post.class);
        private final Method close = overlay.getMethod("onClose", ScreenEvent.Closing.class);
        private final Field active = overlay.getDeclaredField("active");
        private final Field screen = overlay.getDeclaredField("screen");
        private final Field source = overlay.getDeclaredField("slot");
        private final Field dragSlots = overlay.getDeclaredField("dragSlots");
        private final Method preview = overlay.getMethod("previewDistribution", GuiGraphics.class, Slot.class, ItemStack.class);
        private Mirror mirror;

        Bridge() throws ReflectiveOperationException {
            active.setAccessible(true);
            screen.setAccessible(true);
            source.setAccessible(true);
            dragSlots.setAccessible(true);
        }

        private static void invoke(Method method, Object event) {
            try { method.invoke(null, event); }
            catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Relics Astral Storage event failed: " + method.getName(), failure);
            }
        }

        private static Object get(Field field, Object instance) {
            try { return field.get(instance); }
            catch (IllegalAccessException failure) { throw new IllegalStateException(failure); }
        }

        boolean canDeposit(Player player, Slot slot) {
            try { return (boolean) canDeposit.invoke(null, player, slot); }
            catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        }

        boolean locked(Player player, Slot slot) {
            try { return (boolean) locked.invoke(null, player, slot); }
            catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        }

        boolean deposit(Player player, int slot, boolean full) {
            try {
                if (!(boolean) inside.invoke(null)) return false;
                // An unsettled drop must not fall through to an ordinary world toss. Relics
                // validates the real source, active state, capacity and count on its server.
                if (!player.isSpectator() && DesktopClientApi.canDispatchOptimisticMutationNow())
                    PacketDistributor.sendToServer(drop.newInstance(player.inventoryMenu.containerId, slot, full));
                return true;
            } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        }

        boolean owns(Mirror candidate) {
            Object state = get(active, null);
            return state != null && get(screen, state) == candidate;
        }

        boolean live(Screen desktop) {
            if (mirror == null) return false;
            var player = Minecraft.getInstance().player;
            if (mirror.desktop == desktop && mirror.owner.isOpen() && player != null && !player.isSpectator()
                    && player.inventoryMenu == mirror.getMenu() && player.containerMenu == player.inventoryMenu
                    && owns(mirror) && !DesktopItemSources.isSlotLocked(player, (Slot) get(source, get(active, null)))) return true;
            release();
            return false;
        }

        void release() {
            var previous = mirror;
            mirror = null;
            if (owns(previous)) invoke(close, new ScreenEvent.Closing(previous));
        }

        void closing(ScreenEvent.Closing event) {
            if (mirror != null && event.getScreen() == mirror.desktop) release();
        }

        boolean dispatch(Mirror view, double x, double y, int button) {
            view.point(x, y);
            var event = new ScreenEvent.MouseButtonPressed.Pre(view, x, y, button);
            invoke(press, event);
            return event.isCanceled();
        }

        void press(ScreenEvent.MouseButtonPressed.Pre event) {
            if (live(event.getScreen()) && dispatch(mirror, event.getMouseX(), event.getMouseY(), event.getButton()))
                event.setCanceled(true);
        }

        void key(ScreenEvent.KeyPressed.Pre event) {
            if (!live(event.getScreen())) return;
            if (event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE) {
                release();
                event.setCanceled(true);
                return;
            }
            var forwarded = new ScreenEvent.KeyPressed.Pre(mirror, event.getKeyCode(), event.getScanCode(), event.getModifiers());
            invoke(key, forwarded);
            if (forwarded.isCanceled()) event.setCanceled(true);
        }

        // Relics already receives drag, release and scroll from the real event bus. Supply only
        // the live slot mapping before its drag callback. Never replay those inputs a second time.
        void drag(ScreenEvent.MouseDragged.Pre event) {
            if (live(event.getScreen())) mirror.point(event.getMouseX(), event.getMouseY());
        }

        void preview(DesktopRenderContext<AbstractContainerMenu, Void> c) {
            // Native renderSlot is not called for SIU player cells. Repaint only the
            // visited cells at the owning window's current bounds, under later windows.
            var slots = (Map<?, ?>) get(dragSlots, get(active, null));
            if (slots.isEmpty()) return;
            for (Object key : slots.keySet()) {
                var slot = (Slot) key;
                var bounds = c.builtinSlotBounds(slot.index).orElse(null);
                if (bounds == null || slot.container != c.minecraft().player.getInventory()
                        || DesktopItemSources.isSlotLocked(c.minecraft().player, slot)) continue;
                c.withTransform(bounds.x() - slot.x, bounds.y() - slot.y, 1, () -> {
                    c.slotBackground(slot.x, slot.y);
                    try {
                        var stack = (ItemStack) preview.invoke(null, c.nativeGraphics(), slot, slot.getItem());
                        c.item(stack, slot.x, slot.y);
                    } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
                });
            }
        }

        void render(ScreenEvent.Render.Post event) {
            if (!live(event.getScreen())) return;
            mirror.size();
            var graphics = event.getGuiGraphics();
            int x = event.getMouseX(), y = event.getMouseY();
            mirror.point(x, y);
            invoke(foreground, new ContainerScreenEvent.Render.Foreground(mirror, graphics, x, y));
            if (owns(mirror)) invoke(tooltip, new ScreenEvent.Render.Post(mirror, graphics, x, y, event.getPartialTick()));
            else mirror = null;
        }
    }
}
