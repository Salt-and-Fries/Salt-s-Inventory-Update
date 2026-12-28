package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** The one-XP JEI ingredient has a dedicated renderer and is neither an item nor a fluid stack. */
public final class XpCatalog {
    private static final String QUERY = "@experiencelib -fluid -bucket";

    private XpCatalog() {}

    public static boolean experience(Object value) {
        return value != null && value.getClass().getName().startsWith("es.degrassi.experiencelib.")
                && value.getClass().getSimpleName().equals("ExperienceStack")
                && "experiencelib:experience".equals(WorkshopFixture.read(value, "getId").toString());
    }

    public static void schedule(HostedSteps steps, Consumer<String> filter, BooleanSupplier visible,
                                Runnable hover, BooleanSupplier pointed, Runnable away, Consumer<String> capture) {
        steps.add("xp-result", () -> {
            away.run();
            filter.accept(QUERY);
        }, visible, () -> capture.accept("xp-result"), 12);
        steps.add("xp-hover", hover, pointed, () -> capture.accept("xp-hover"), 10);
        steps.add("xp-miss", () -> filter.accept("siu-no-matching-experience"),
                () -> !visible.getAsBoolean() && !pointed.getAsBoolean(), () -> {}, 9);
        steps.add("xp-return", () -> filter.accept(QUERY), pointed, () -> {}, 10);
        steps.add("xp-reset", () -> {
            away.run();
            filter.accept("");
        }, () -> !pointed.getAsBoolean(), () -> capture.accept("xp-reset"), 10);
    }
}
