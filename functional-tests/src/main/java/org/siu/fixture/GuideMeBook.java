package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.stream.Stream;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use a real guide provider. GuideME has its own layout and input scale, independent of the game UI. */
public final class GuideMeBook {
    public enum Step {
        INDEX, CHAPTER, BACK, FORWARD;

        public String label() {
            return "guideme-" + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private final String version;
    private final boolean ae;
    private ItemStack issued;

    public GuideMeBook(String version) {
        this.version = version;
        ae = useAe(version);
    }

    public static boolean useAe(String version) {
        return version.equals("1.20.1") || version.equals("26.2");
    }

    public String item() {
        return ae ? "ae2:guide" : version.equals("1.21.11") ? "guideme:guide" : "auroral:guide";
    }

    public void seed(MinecraftServer server, Player player, Item item) {
        player.getInventory().clearContent();
        String component = version.equals("1.21.11") ? "[guideme:guide_id=\"auroral:guide\"]" : "";
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "item replace entity @a weapon.mainhand with " + item() + component);
        issued = player.getMainHandItem().copy();
        if (!issued.is(item) || issued.getCount() != 1) throw new IllegalStateException("Missing guide " + item());
        player.inventoryMenu.broadcastFullState();
    }

    public boolean retained(Player player) {
        return issued != null && ItemStack.matches(issued, player.getMainHandItem())
                && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }

    public boolean visible(Object screen, Step step) {
        String chapter = ae ? "getting-started.md" : "getting_started/introduction.md";
        String path = step == Step.INDEX || step == Step.BACK ? "index.md" : chapter;
        return visible(screen, (ae ? "ae2:" : "auroral:") + path);
    }

    public static boolean visible(Object screen, String expected) {
        if (screen == null || !screen.getClass().getName().equals("guideme.internal.screen.GuideScreen")) return false;
        try {
            Object page = call(screen, "getCurrentPageId");
            if (!expected.equals(page.toString())) throw new IllegalStateException("Expected " + expected + ", got " + page);
            if (!(boolean) Class.forName("guideme.PageCollection").getMethod("pageExists", page.getClass())
                    .invoke(call(screen, "getGuide"), page))
                throw new IllegalStateException("Missing guide document " + page);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect GuideME page", e);
        }
    }

    public void close(Screen screen) {
        CreativeInput.tap(screen, InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    public int[] target(Screen screen, Step step) {
        try {
            double scale = (double) call(screen, "getEffectiveScale");
            if (step == Step.CHAPTER) return link(screen, scale);
            var toolbar = field(screen, "toolbar");
            var button = (AbstractWidget) field(toolbar, step == Step.BACK ? "backButton" : "forwardButton");
            if (!button.visible || !button.active) throw new IllegalStateException("Inactive guide history " + step);
            return point(scale, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot target guide " + step, e);
        }
    }

    private int[] link(Screen screen, double scale) throws ReflectiveOperationException {
        var method = screen.getClass().getDeclaredMethod("getDocument");
        method.setAccessible(true);
        Object bounds = linkBounds(method.invoke(screen), ae ? "Getting Started" : "Introduction");
        if (bounds == null) throw new IllegalStateException("Missing introductory link");
        Object rect = call(screen, "getDocumentRect");
        int x = center(bounds, "x", "width"), y = center(bounds, "y", "height");
        int height = (int) call(rect, "height");
        int scroll = (int) call(call(screen, "getDocumentViewport"), "y");
        if (y - scroll < 0 || y - scroll >= height) {
            var wheel = (scroll - y + height / 2.0) / 10.0;
            double mx = scale * center(rect, "x", "width"), my = scale * center(rect, "y", "height");
            if (version.equals("1.20.1"))
                Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class)
                        .invoke(screen, mx, my, wheel);
            else Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                        .invoke(screen, mx, my, 0.0, wheel);
            scroll = (int) call(call(screen, "getDocumentViewport"), "y");
        }
        if (y - scroll < 0 || y - scroll >= height) throw new IllegalStateException("Guide link off screen");
        return point(scale, (int) call(rect, "x") + x, (int) call(rect, "y") + y - scroll);
    }

    private static Object linkBounds(Object node, String title) throws ReflectiveOperationException {
        if (node.getClass().getSimpleName().equals("LytParagraph")) {
            for (var part : (Iterable<?>) call(node, "getContent")) {
                if (!part.getClass().getSimpleName().equals("LytFlowLink")) continue;
                for (var text : (Iterable<?>) call(part, "getChildren")) {
                    if (!text.getClass().getSimpleName().equals("LytFlowText") || !title.equals(call(text, "getText")))
                        continue;
                    var bounds = node.getClass().getMethod("enumerateContentBounds",
                            Class.forName("guideme.document.flow.LytFlowContent")).invoke(node, text);
                    return ((Stream<?>) bounds).findFirst().orElseThrow();
                }
            }
        }
        for (Object child : (Iterable<?>) call(node, "getChildren")) {
            var match = linkBounds(child, title);
            if (match != null) return match;
        }
        return null;
    }

    private static Object call(Object object, String member) throws ReflectiveOperationException {
        var method = object.getClass().getMethod(member);
        method.setAccessible(true);
        return method.invoke(object);
    }

    private static Object field(Object object, String name) throws ReflectiveOperationException {
        var field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private static int center(Object rect, String pos, String size) throws ReflectiveOperationException {
        return (int) call(rect, pos) + (int) call(rect, size) / 2;
    }

    private static int[] point(double scale, int x, int y) {
        return new int[]{(int) Math.round(scale * x), (int) Math.round(scale * y)};
    }
}
