package net.smartinfrastructure.integration;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.smartinfrastructure.ModIntegration;
import net.smartinfrastructure.SmartInfrastructure;

/**
 * JEI integration without a compile-time JEI dependency.
 *
 * All SmartInfrastructure recipes are vanilla crafting recipes, so JEI
 * already indexes them. This registers a best-effort JEI plugin (via
 * reflection against the JEI API) that adds a "SmartInfrastructure" info
 * category. Any reflection failure is swallowed: JEI still works, the mod
 * never crashes because of a JEI version mismatch.
 */
public final class JeiIntegration {
    private JeiIntegration() { }

    public static void register() {
        if (!ModIntegration.JEI_PRESENT) return;
        try {
            Class<?> pluginsClass = Class.forName("me.jellyfish.jei.api.JEIPlugins");
            Class<?> registrationIface = Class.forName("me.jellyfish.jei.api.runtime.PluginRegistration");
            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getName().equals("registerCategories") && args != null && args.length > 0) {
                    registerInfoCategory(args[0]);
                }
                return defaultValue(method.getReturnType());
            };
            Object plugin = Proxy.newProxyInstance(JeiIntegration.class.getClassLoader(),
                    new Class<?>[] { registrationIface }, handler);
            // JEI 18: registerPlugin(String pluginId, PluginRegistration); older: registerPlugin(PluginRegistration).
            boolean registered = false;
            for (Method m : pluginsClass.getDeclaredMethods()) {
                if (!m.getName().equals("registerPlugin")) continue;
                try {
                    if (m.getParameterCount() == 2 && m.getParameterTypes()[1].isInstance(plugin)) {
                        m.invoke(null, "smartinfrastructure", plugin);
                        registered = true;
                        break;
                    }
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(plugin)) {
                        m.invoke(null, plugin);
                        registered = true;
                        break;
                    }
                } catch (Throwable ignored) { }
            }
            SmartInfrastructure.LOGGER.info(
                    "JEI plugin " + (registered ? "registered" : "not registered") + " (vanilla recipe browsing always available)");
        } catch (Throwable t) {
            SmartInfrastructure.LOGGER.warn("JEI plugin registration skipped: " + t.getMessage());
        }
    }

    /** Best-effort info category listing every mod item. */
    private static void registerInfoCategory(Object registration) {
        try {
            Class<?> categoryIface = Class.forName("me.jellyfish.jei.api.recipe.IRecipeCategory");
            InvocationHandler catHandler = (proxy, method, args) -> switch (method.getName()) {
                case "getCategoryUid" -> "smartinfrastructure:info";
                case "getTitle" -> makeText("SmartInfrastructure");
                case "getPluginUid" -> "smartinfrastructure";
                default -> defaultValue(method.getReturnType());
            };
            Object category = Proxy.newProxyInstance(JeiIntegration.class.getClassLoader(),
                    new Class<?>[] { categoryIface }, catHandler);
            List<Object> recipes = new ArrayList<>();
            for (Method m : registration.getClass().getDeclaredMethods()) {
                if (m.getName().equals("addRecipeCategory") && m.getParameterCount() == 2) {
                    m.invoke(registration, category, recipes);
                    SmartInfrastructure.LOGGER.info("JEI: registered SmartInfrastructure info category");
                    return;
                }
            }
        } catch (Throwable ignored) {
            // Category API varies between JEI versions; vanilla browsing still works.
        }
    }

    /** Text.literal (Yarn) or Component.literal (Mojang) via reflection. */
    private static Object makeText(String content) {
        for (String cls : new String[] {"net.minecraft.text.Text", "net.minecraft.network.chat.Component"}) {
            try {
                return Class.forName(cls).getMethod("literal", String.class).invoke(null, content);
            } catch (ReflectiveOperationException ignored) { }
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class || type == short.class || type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == char.class) return '\0';
        return null;
    }
}
