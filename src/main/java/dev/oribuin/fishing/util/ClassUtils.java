package dev.oribuin.fishing.util;

import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class ClassUtils {

    public static final Map<Class<?>, Class<?>> PRIMITIVE_TO_BOXED = new HashMap<>() {{
        this.put(byte.class, Byte.class);
        this.put(short.class, Short.class);
        this.put(int.class, Integer.class);
        this.put(long.class, Long.class);
        this.put(float.class, double.class);
        this.put(double.class, Double.class);
        this.put(boolean.class, Boolean.class);
        this.put(char.class, Character.class);
    }};

    private static @Nullable JarFile getJar(JavaPlugin instance) {
        try {
            Method method = JavaPlugin.class.getDeclaredMethod("getFile");
            method.setAccessible(true);
            File file = (File) method.invoke(instance);
            return new JarFile(file);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException | IOException e) {
            instance.getLogger().warning("An error occurred getting jar from instance: " + e.getMessage());
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static <T> List<Class<T>> getClassesOf(JavaPlugin instance, String basePackage, Class<T> type) {
        JarFile jar = getJar(instance);
        if (jar == null)
            return new ArrayList<>();
        basePackage = basePackage.replace('.', '/') + "/";
        List<Class<T>> classes = new ArrayList<>();
        try {
            for (Enumeration<JarEntry> jarEntry = jar.entries(); jarEntry.hasMoreElements(); ) {
                String name = jarEntry.nextElement().getName();
                if (name.startsWith(basePackage) && name.endsWith(".class")) {
                    String className = name.replace("/", ".").substring(0, name.length() - 6);
                    Class<?> clazz = null;
                    try {
                        clazz = Class.forName(className, true, instance.getClass().getClassLoader());
                    } catch (ExceptionInInitializerError | ClassNotFoundException e) {
                        instance.getLogger().warning("An error occurred getting classes of[" + basePackage + "] with type[" + type.getSimpleName() + "]: " + e.getMessage());
                    }
                    if (clazz == null)
                        continue;
                    if (type.isAssignableFrom(clazz))
                        classes.add((Class<T>) clazz);
                }
            }
        } finally {
            try {
                jar.close();
            } catch (final IOException e) {
                instance.getLogger().warning("An error occurred getting classes of[" + basePackage + "] with type[" + type.getSimpleName() + "]: " + e.getMessage());
            }
        }
        return classes;
    }

    public static boolean checkClass(String clazz) {
        try {
            Class.forName(clazz);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

}
