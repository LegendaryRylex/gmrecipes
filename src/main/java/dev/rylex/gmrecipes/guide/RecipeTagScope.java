package dev.rylex.gmrecipes.guide;

import org.jetbrains.annotations.Nullable;

public final class RecipeTagScope {

    private static final float MIN_SCALE = 0.25F;

    private static final float MAX_SCALE = 2.0F;

    private static final ThreadLocal<Scope> CURRENT = ThreadLocal.withInitial(() -> Scope.NONE);

    private RecipeTagScope() {}

    public static boolean ownDrawingsOnly() {
        return CURRENT.get().ownDrawings();
    }

    @Nullable
    public static Float scale() {
        return CURRENT.get().scale();
    }

    public static void within(String scaleAttribute, String viewerAttribute, Runnable step) {
        Scope previous = CURRENT.get();
        Float scale = parseScale(scaleAttribute);
        boolean ownDrawings = viewerAttribute.trim().equals("gmrecipes")
                || (!viewerAttribute.trim().equals("jei") && previous.ownDrawings());
        CURRENT.set(new Scope(scale != null ? scale : previous.scale(), ownDrawings));
        try {
            step.run();
        } finally {
            CURRENT.set(previous);
        }
    }

    @Nullable
    private static Float parseScale(String attribute) {
        try {
            float value = Float.parseFloat(attribute.trim());
            return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private record Scope(@Nullable Float scale, boolean ownDrawings) {
        static final Scope NONE = new Scope(null, false);
    }
}
