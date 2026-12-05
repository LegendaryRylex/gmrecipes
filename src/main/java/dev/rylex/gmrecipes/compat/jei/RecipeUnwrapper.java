package dev.rylex.gmrecipes.compat.jei;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

final class RecipeUnwrapper {

    private final Map<Class<?>, List<Field>> fields = new HashMap<>();

    @Nullable
    Object unwrap(Object wrapper) {
        for (Field field : fieldsOf(wrapper.getClass())) {
            try {
                Object value = field.get(wrapper);
                if (value instanceof RecipeHolder<?> || value instanceof Recipe<?>) {
                    return value;
                }
            } catch (IllegalAccessException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private List<Field> fieldsOf(Class<?> type) {
        return fields.computeIfAbsent(type, RecipeUnwrapper::recipeFields);
    }

    private static List<Field> recipeFields(Class<?> type) {
        List<Field> found = new ArrayList<>();
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                boolean couldHold = RecipeHolder.class.isAssignableFrom(fieldType)
                        || Recipe.class.isAssignableFrom(fieldType)
                        || fieldType == Object.class;
                if (couldHold && field.trySetAccessible()) {
                    found.add(field);
                }
            }
        }
        return found;
    }
}
