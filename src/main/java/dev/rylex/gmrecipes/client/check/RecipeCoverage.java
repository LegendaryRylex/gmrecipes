package dev.rylex.gmrecipes.client.check;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

public record RecipeCoverage<T>(Set<T> renderers, Set<T> fallback) {

    public enum Kind {
        MISSING_RECIPE("missing_recipe"),
        NO_RECIPE_FOR_ITEM("no_recipe_for_item"),
        NO_RENDERER("no_renderer"),
        GENERIC_FALLBACK_ONLY("generic_fallback_only"),
        PAGE_FAILED("page_failed");

        private final String key;

        Kind(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }

        public boolean missingCompat() {
            return this == NO_RENDERER || this == GENERIC_FALLBACK_ONLY;
        }
    }

    public RecipeCoverage {
        renderers = Set.copyOf(renderers);
        fallback = Set.copyOf(fallback);
    }

    @Nullable
    public Kind classifyRecipe(T recipeId, Function<T, Optional<T>> typeOf) {
        Optional<T> type = typeOf.apply(recipeId);
        return type.isEmpty() ? Kind.MISSING_RECIPE : classifyType(type.get());
    }

    @Nullable
    public Kind classifyType(T typeId) {
        if (renderers.contains(typeId)) {
            return null;
        }
        return fallback.contains(typeId) ? Kind.GENERIC_FALLBACK_ONLY : Kind.NO_RENDERER;
    }
}
