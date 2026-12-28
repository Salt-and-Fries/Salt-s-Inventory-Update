package org.siu.fixture;

import static org.siu.fixture.WorkshopFixture.member;
import static org.siu.fixture.WorkshopFixture.read;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Drive both publisher bindings and follow a search hit through the real result row. */
public final class OracleGuide {
    private final boolean classic;
    private final String version;
    private final Supplier<Screen> current;
    private Screen search;
    private Object target;

    public OracleGuide(String version, Supplier<Screen> current) {
        this.version = version;
        classic = CreativeInput.classic(version);
        this.current = current;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, Runnable inventory) {
        steps.add("oracle-guide", () -> binding("ORACLE_WIKI"), () -> is("OracleScreen"),
                () -> capture.accept("oracle-guide"), 18);
        steps.add("oracle-dismiss", this::escape, () -> current.get() == null, () -> {}, 6);
        steps.add("oracle-search", () -> {
            requireIndex();
            binding("ORACLE_SEARCH");
        },
                () -> is("SearchScreen") && (boolean) member(current.get(), "searchReady"), () -> {
                    search = current.get();
                    capture.accept("oracle-search");
                }, 16);
        steps.add("oracle-results", () -> CreativeInput.type(search, "markdown", classic),
                () -> current.get() == search && ((EditBox) member(search, "searchField")).getValue().equals("markdown")
                        && markdown() != null, () -> capture.accept("oracle-results"), 18);
        steps.add("oracle-article", () -> {
            Object row = markdown();
            target = member(row, "target");
            HostedInput.click(search, version, (int) read(row, "getX") + (int) read(row, "getWidth") / 2.,
                    (int) read(row, "getY") + 9);
        }, () -> is("OracleScreen") && target.equals(member(current.get(), "activeEntry")),
                () -> capture.accept("oracle-article"), 20);
        steps.add("oracle-back", this::escape, () -> current.get() == search,
                () -> capture.accept("oracle-back"), 12);
        steps.add("oracle-exit", this::escape, () -> current.get() == null, () -> {}, 8);
        inventory.run();
    }

    private static void requireIndex() {
        try {
            var type = Class.forName("rearth.oracle.SemanticSearch");
            if (((java.util.concurrent.atomic.AtomicBoolean) type.getField("EMBEDDING_ERRORED").get(null)).get()) {
                // Oracle records only Throwable.getMessage(), which is null for initializer
                // errors. Expose the cause in the failed hosted job without mutating its index.
                Class.forName("ai.djl.huggingface.tokenizers.jni.LibUtils").getMethod("checkStatus").invoke(null);
                Class.forName("dev.langchain4j.model.embedding.onnx.allminilml6v2q.AllMiniLmL6V2QuantizedEmbeddingModel")
                        .getConstructor().newInstance();
                throw new IllegalStateException("Oracle failed while indexing its bundled guide");
            }
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Cannot initialize Oracle search", failure);
        }
    }

    private void binding(String name) {
        try {
            var mapping = (KeyMapping) Class.forName("rearth.oracle.OracleClient").getField(name).get(null);
            if (mapping.isUnbound()) HostedInput.click(mapping, () -> {});
            else HostedInput.press(mapping);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use Oracle binding " + name, failure);
        }
    }

    private Object markdown() {
        var rows = (List<?>) read(member(search, "resultsPanel"), "children");
        return rows.stream().filter(row -> row.getClass().getSimpleName().equals("SearchResultRow")
                && String.valueOf(member(row, "target")).contains("markdown")).findFirst().orElse(null);
    }

    private void escape() {
        CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, classic);
    }

    private boolean is(String type) {
        return current.get() != null && current.get().getClass().getSimpleName().equals(type);
    }
}
