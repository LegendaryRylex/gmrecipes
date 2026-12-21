package dev.rylex.gmrecipes.client.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.rylex.gmrecipes.client.check.RecipeCoverage.Kind;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class RecipeCoverageTest {

    private static final String CRAFTING = "minecraft:crafting";
    private static final String MILLING = "create:milling";
    private static final String ALTAR = "someaddon:altar";
    private static final String RITUAL = "othermod:ritual";

    private static final Map<String, String> RECIPES = Map.of(
            "minecraft:crafting_table", CRAFTING,
            "create:milling/wheat", MILLING,
            "someaddon:altar/sword", ALTAR,
            "othermod:ritual/dawn", RITUAL);

    private static final Function<String, Optional<String>> LOOKUP = id -> Optional.ofNullable(RECIPES.get(id));

    private static final RecipeCoverage<String> FALLBACK_ON =
            new RecipeCoverage<>(Set.of(CRAFTING, MILLING), Set.of(ALTAR));

    private static final RecipeCoverage<String> FALLBACK_OFF =
            new RecipeCoverage<>(Set.of(CRAFTING, MILLING), Set.of());

    @Test
    void absentRecipeIsMissing() {
        assertEquals(Kind.MISSING_RECIPE, FALLBACK_ON.classifyRecipe("minecraft:does_not_exist", LOOKUP));
    }

    @Test
    void recipeOfARenderedTypeIsFine() {
        assertNull(FALLBACK_ON.classifyRecipe("minecraft:crafting_table", LOOKUP));
        assertNull(FALLBACK_ON.classifyRecipe("create:milling/wheat", LOOKUP));
    }

    @Test
    void typeOnlyTheFallbackCoversIsFallbackOnly() {
        assertEquals(Kind.GENERIC_FALLBACK_ONLY, FALLBACK_ON.classifyRecipe("someaddon:altar/sword", LOOKUP));
    }

    @Test
    void typeNoStageCoversHasNoRenderer() {
        assertEquals(Kind.NO_RENDERER, FALLBACK_ON.classifyRecipe("othermod:ritual/dawn", LOOKUP));
        assertEquals(Kind.NO_RENDERER, FALLBACK_OFF.classifyRecipe("someaddon:altar/sword", LOOKUP));
    }

    @Test
    void typesClassifyTheSameWay() {
        assertNull(FALLBACK_OFF.classifyType(MILLING));
        assertEquals(Kind.GENERIC_FALLBACK_ONLY, FALLBACK_ON.classifyType(ALTAR));
        assertEquals(Kind.NO_RENDERER, FALLBACK_OFF.classifyType(RITUAL));
        assertEquals(true, Kind.NO_RENDERER.missingCompat());
        assertEquals(false, Kind.MISSING_RECIPE.missingCompat());
    }
}
