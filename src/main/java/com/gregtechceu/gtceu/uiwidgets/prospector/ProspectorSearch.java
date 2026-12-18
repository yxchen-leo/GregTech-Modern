package com.gregtechceu.gtceu.uiwidgets.prospector;

import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.BiPredicate;

final class ProspectorSearch {

    private static final BiPredicate<String, CharSequence> CONTAINS = matcher();

    private ProspectorSearch() {}

    static boolean matches(String text, String query) {
        return query.isEmpty() || CONTAINS.test(text, query);
    }

    @SuppressWarnings("unchecked")
    private static BiPredicate<String, CharSequence> matcher() {
        // JECharacters transforms the old ProspectingMapWidget only. Use its same configured matcher for this UI.
        try {
            var type = Class.forName("me.towdium.jecharacters.utils.Match", false, ProspectorSearch.class.getClassLoader());
            var contains = MethodHandles.publicLookup().findStatic(type, "contains",
                    MethodType.methodType(boolean.class, String.class, CharSequence.class));
            return MethodHandleProxies.asInterfaceInstance(BiPredicate.class, contains);
        } catch (ClassNotFoundException absent) {
            return String::contains;
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            LoggerFactory.getLogger(ProspectorSearch.class).warn("Could not link JECharacters prospector search", ex);
            return String::contains;
        }
    }
}
