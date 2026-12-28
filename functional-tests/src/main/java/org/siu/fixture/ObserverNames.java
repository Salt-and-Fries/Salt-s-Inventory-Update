package org.siu.fixture;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Loom remaps bytecode, but reflected Minecraft names in the hosted observer also need translation. */
public final class ObserverNames {
    private static final Map<String, String> CLASSES = new HashMap<>();
    private static final Map<String, String> FIELDS = new HashMap<>();
    private static final Map<String, String> METHODS = new HashMap<>();

    private ObserverNames() {}

    static {
        String tiny = System.getProperty("siu.qa.intermediaryMappings");
        if (tiny != null) {
            try (var input = Files.newBufferedReader(Path.of(tiny))) {
                if (!"tiny\t2\t0\tofficial\tintermediary\tnamed".equals(input.readLine()))
                    throw new IllegalArgumentException("Expected Loom's official/intermediary/named Tiny v2 mappings");
                String owner = null;
                for (String line; (line = input.readLine()) != null; ) {
                    if (line.startsWith("c\t")) {
                        String[] columns = line.split("\t");
                        owner = columns[2].replace('/', '.');
                        CLASSES.put(columns[3].replace('/', '.'), owner);
                    } else if (line.startsWith("\tf\t")) {
                        String[] columns = line.split("\t");
                        FIELDS.put(owner + "#" + columns[5], columns[4]);
                    } else if (line.startsWith("\tm\t")) {
                        String[] columns = line.split("\t");
                        // Intermediary method IDs follow the method through overrides.
                        if (columns[4].startsWith("method_") || columns[4].startsWith("comp_"))
                            METHODS.put(columns[4], columns[5]);
                    }
                }
            } catch (IOException failure) {
                throw new IllegalStateException("Cannot read the hosted observer mappings", failure);
            }
        }
    }

    public static String type(String name) {
        return CLASSES.getOrDefault(name, name);
    }

    public static String field(Class<?> owner, String name) {
        return FIELDS.isEmpty() ? name : FIELDS.getOrDefault(owner.getName() + "#" + name, name);
    }

    public static boolean matches(Method method, String name) {
        String id = method.getName();
        return id.equals(name) || name.equals(METHODS.get(id));
    }

    public static Method method(Class<?> owner, String name, Class<?>... parameters) throws NoSuchMethodException {
        if (METHODS.isEmpty()) return owner.getMethod(name, parameters);
        for (Method method : owner.getMethods()) {
            if (matches(method, name) && Arrays.equals(parameters, method.getParameterTypes())) return method;
        }
        throw new NoSuchMethodException(owner.getName() + "." + name);
    }
}
