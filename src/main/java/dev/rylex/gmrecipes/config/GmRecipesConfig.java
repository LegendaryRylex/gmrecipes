package dev.rylex.gmrecipes.config;

import dev.rylex.gmrecipes.GmRecipes;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class GmRecipesConfig {

    private static final boolean GENERIC_FALLBACK_DEFAULT = false;

    public static final ModConfigSpec CLIENT_SPEC;

    private static final ModConfigSpec.BooleanValue GENERIC_FALLBACK;

    private static final boolean JEI_DRAWINGS_DEFAULT = true;

    private static final double JEI_SCALE_DEFAULT = 0.75;

    private static final ModConfigSpec.BooleanValue JEI_DRAWINGS;

    private static final ModConfigSpec.DoubleValue JEI_SCALE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        GENERIC_FALLBACK = builder.comment(
                        "Render every installed recipe type that nothing else handles, using only the vanilla recipe interface.",
                        "Each registered type is scanned in full whenever a page uses <RecipeFor>, so a large pack pays for this on every page open.",
                        "Read once when the first guide page opens; a change takes effect after a game restart.")
                .translation(GmRecipes.MOD_ID + ".configuration.generic_fallback_for_unknown_types")
                .define("generic_fallback_for_unknown_types", GENERIC_FALLBACK_DEFAULT);
        JEI_DRAWINGS = builder.comment(
                        "When JEI is installed, draw each recipe JEI shows with JEI's own layout instead of this mod's compact box.",
                        "Takes effect after a game restart, since GuideMe keeps compiled pages until then.")
                .translation(GmRecipes.MOD_ID + ".configuration.jei_drawings")
                .define("jei_drawings", JEI_DRAWINGS_DEFAULT);
        JEI_SCALE = builder.comment(
                        "Size of a JEI drawing on the guide page, where 1.0 is the size JEI draws it at.",
                        "A recipe type can carry its own size, and a <Recipe scale=\"...\"> tag overrides both.",
                        "Takes effect after a game restart, since GuideMe keeps compiled pages until then.")
                .translation(GmRecipes.MOD_ID + ".configuration.jei_scale")
                .defineInRange("jei_scale", JEI_SCALE_DEFAULT, 0.25, 1.0);
        CLIENT_SPEC = builder.build();
    }

    private GmRecipesConfig() {}

    /**
     * Falls back to the default rather than throwing, since the spec is unloaded on a dedicated
     * server and during unit tests.
     */
    public static boolean genericFallbackForUnknownTypes() {
        return CLIENT_SPEC.isLoaded() ? GENERIC_FALLBACK.get() : GENERIC_FALLBACK_DEFAULT;
    }

    public static boolean jeiDrawings() {
        return CLIENT_SPEC.isLoaded() ? JEI_DRAWINGS.get() : JEI_DRAWINGS_DEFAULT;
    }

    public static float jeiScale() {
        return (float) (CLIENT_SPEC.isLoaded() ? JEI_SCALE.get() : JEI_SCALE_DEFAULT);
    }
}
