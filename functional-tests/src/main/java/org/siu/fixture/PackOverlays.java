package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** ATM10 debug contributors and the file loaded by the live quest screen. */
public final class PackOverlays {
    public static final String QUESTS = "ftbquests:quests";
    public static final String WRAPPER = "dev.ftb.mods.ftblibrary.ui.ScreenWrapper";

    private PackOverlays() {}

    public static void debug(Minecraft mc, boolean enabled) {
        try {
            var hud = Minecraft.class.getMethod("getDebugOverlay").invoke(mc);
            var visible = hud.getClass().getMethod("showDebugScreen");
            if ((boolean) visible.invoke(hud) == enabled)
                throw new IllegalStateException("Debug visibility was already " + enabled);
            hud.getClass().getMethod("toggleOverlay").invoke(hud);
            if ((boolean) visible.invoke(hud) != enabled)
                throw new IllegalStateException("Debug visibility did not change");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot toggle the ATM10 debug overlay", failure);
        }
    }

    public static void contributors(Minecraft mc) {
        try {
            var hud = Minecraft.class.getMethod("getDebugOverlay").invoke(mc);
            var info = hud.getClass().getDeclaredMethod("getGameInformation");
            info.setAccessible(true);
            var left = (List<?>) info.invoke(hud);
            var renderer = left.stream().map(Object::toString).filter(s -> s.startsWith("[Fabric] Active renderer: "))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Renderer API debug entry not found"));
            var lines = new ArrayList<String>();
            Class.forName("dev.engine_room.flywheel.impl.FlwDebugInfo")
                    .getMethod("addDebugInfo", Minecraft.class, List.class).invoke(null, mc, lines);
            if (lines.stream().noneMatch(s -> s.contains("Flywheel: 1.0.6"))
                    || lines.stream().noneMatch(s -> s.contains("Backend: ")))
                throw new IllegalStateException("Missing Flywheel details " + lines);
            System.out.println("SIU_DEBUG " + renderer + " " + lines);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the pack debug lines", failure);
        }
    }

    public static boolean questScreen(Object screen) {
        return questScreen(screen, "1.21.1");
    }

    public static boolean questScreen(Object screen, String version) {
        String owner = CreativeInput.classic(version) ? WRAPPER : "dev.ftb.mods.ftblibrary.client.gui.widget.ScreenWrapper";
        if (screen == null || !screen.getClass().getName().equals(owner)) return false;
        try {
            return screen.getClass().getMethod("getGui").invoke(screen).getClass().getSimpleName().equals("QuestScreen");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify the FTB screen", failure);
        }
    }

    public static void openQuest(Object screen) {
        try {
            Object gui = screen.getClass().getMethod("getGui").invoke(screen);
            var field = gui.getClass().getDeclaredField("file");
            field.setAccessible(true);
            var file = field.get(gui);
            // chapter.snbt and chapters/applied_energistics_2.snbt are separate pack overrides.
            var chapter = file.getClass().getMethod("getChapter", long.class).invoke(file, 0x07210DDF872160BAL);
            var quest = file.getClass().getMethod("getQuest", long.class).invoke(file, 0x01F3F0C25BA72BDAL);
            checkTitle(chapter, "Applied Energistics 2");
            checkTitle(quest, "Spatial IO");
            gui.getClass().getMethod("selectChapter", chapter.getClass()).invoke(gui, chapter);
            gui.getClass().getMethod("viewQuest", quest.getClass()).invoke(gui, quest);
            if (gui.getClass().getMethod("getViewedQuest").invoke(gui) != quest)
                throw new IllegalStateException("The requested quest is not visible");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open the translated quest", failure);
        }
    }

    private static void checkTitle(Object entry, String expected) throws ReflectiveOperationException {
        if (entry == null) throw new IllegalStateException("Missing " + expected);
        var title = (Component) entry.getClass().getMethod("getTitle").invoke(entry);
        if (!expected.equals(title.getString()))
            throw new IllegalStateException("Expected " + expected + ", got " + title.getString());
    }

    public static void close(Object screen) {
        try {
            var gui = screen.getClass().getMethod("getGui").invoke(screen);
            gui.getClass().getMethod("closeQuest").invoke(gui);
            screen.getClass().getMethod("keyPressed", int.class, int.class, int.class).invoke(screen, 256, 0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot leave the quest screen", failure);
        }
    }
}
