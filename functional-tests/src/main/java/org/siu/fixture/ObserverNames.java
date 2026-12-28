package org.siu.fixture;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Translate reflective Minecraft names in the remapped production QA observer. */
public final class ObserverNames {
    private static final Map<String, String> CLASSES = new HashMap<>();
    private static final Map<String, String> FIELDS = new HashMap<>();
    private static final Map<String, String> METHODS = new HashMap<>();

    private ObserverNames() {}

    static {
        String srg = System.getProperty("siu.qa.srgMappings");
        if (srg != null) {
            try (var input = Files.newBufferedReader(Path.of(srg))) {
                for (String line; (line = input.readLine()) != null; ) {
                    if (!line.startsWith("FD: ") && !line.startsWith("MD: ")) continue;
                    String[] columns = line.split(" ");
                    String from = columns[1];
                    int split = from.lastIndexOf('/');
                    String id = from.substring(split + 1);
                    boolean field = columns[0].equals("FD:");
                    String to = columns[field ? 2 : 3];
                    String name = to.substring(to.lastIndexOf('/') + 1);
                    if (field) FIELDS.put(from.substring(0, split).replace('/', '.') + "#" + name, id);
                    else if (id.startsWith("m_")) METHODS.put(id, name);
                }
                if (FIELDS.isEmpty() || METHODS.isEmpty()) throw new IllegalArgumentException("Expected SRG to named mappings");
            } catch (IOException failure) {
                throw new IllegalStateException("Cannot read the hosted Forge mappings", failure);
            }
        }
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
        return lookup(owner, owner.getMethods(), name, parameters);
    }

    public static Method declaredMethod(Class<?> owner, String name, Class<?>... parameters) throws NoSuchMethodException {
        if (METHODS.isEmpty()) return owner.getDeclaredMethod(name, parameters);
        return lookup(owner, owner.getDeclaredMethods(), name, parameters);
    }

    private static Method lookup(Class<?> owner, Method[] methods, String name, Class<?>[] parameters)
            throws NoSuchMethodException {
        for (Method method : methods) {
            if (matches(method, name) && Arrays.equals(parameters, method.getParameterTypes())) return method;
        }
        throw new NoSuchMethodException(owner.getName() + "." + name);
    }
}
