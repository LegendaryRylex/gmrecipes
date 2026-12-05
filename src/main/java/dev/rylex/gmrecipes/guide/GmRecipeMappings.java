package dev.rylex.gmrecipes.guide;

import dev.rylex.gmrecipes.GmRecipes;
import dev.rylex.gmrecipes.compat.jei.JeiRecipeView;
import dev.rylex.gmrecipes.config.GmRecipesConfig;
import dev.rylex.gmrecipes.guide.SupportedMods.SupportedMod;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.document.block.LytBlock;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.ModList;

public final class GmRecipeMappings implements RecipeTypeMappingSupplier {

    private static volatile boolean collected;

    public static void ensureCollected() {
        if (collected) {
            return;
        }
        new GmRecipeMappings().collect(new RecipeTypeMappings() {
            @Override
            public <T extends Recipe<C>, C extends RecipeInput> void add(
                    RecipeType<T> type, Function<RecipeHolder<T>, LytBlock> factory) {}

            @Override
            public <T extends Recipe<C>, C extends RecipeInput> void addStreamFactory(
                    RecipeType<T> type,
                    Function<RecipeHolder<T>, java.util.stream.Stream<? extends LytBlock>> factory) {}
        });
    }

    /**
     * GuideMe scans mappings in registration order and takes the first match, so tiers are added
     * most specific first and a later duplicate for the same type never runs; GuideMe also swallows
     * anything thrown here, so each stage is caught and logged on its own rather than left silent.
     */
    @Override
    public void collect(RecipeTypeMappings mappings) {
        MappingRegistrar registrar = new MappingRegistrar(mappings);
        boolean jei = ModList.get().isLoaded("jei");
        if (jei) {
            registrar.preferFirst(JeiRecipeView::render);
        }
        for (SupportedMod mod : SupportedMods.ALL) {
            if (ModList.get().isLoaded(mod.modId())) {
                guarded(registrar, mod.modId(), () -> mod.guideRecipes().accept(registrar));
            }
        }
        guarded(registrar, "minecraft", () -> vanillaTypes(registrar));
        guarded(registrar, "simple renderers", () -> SimpleModRecipeMappings.collectAll(registrar));
        guarded(registrar, "generic fallback", () -> genericFallback(registrar));
        if (jei) {
            try {
                JeiRecipeView.collectRemaining(mappings, registrar.coveredTypes());
            } catch (RuntimeException | LinkageError e) {
                GmRecipes.LOGGER.error("JEI drawing registration failed", e);
            }
        }
        collected = true;
        GmRecipes.LOGGER.info(
                "registered {} recipe type mapping(s), skipped {}", registrar.registered(), registrar.skipped());
    }

    private static void guarded(MappingRegistrar registrar, String stage, Runnable step) {
        Set<Identifier> before = registrar.coveredTypes();
        try {
            step.run();
        } catch (RuntimeException | LinkageError e) {
            GmRecipes.LOGGER.error("recipe type registration failed for {}", stage, e);
        }
        Set<Identifier> added = new TreeSet<>(registrar.coveredTypes());
        added.removeAll(before);
        GmRecipes.LOGGER.debug("recipe types covered by {}: {}", stage, added);
    }

    /** The vanilla types GuideMe has no mapping for. */
    private static final Map<String, String> VANILLA_TYPES = Map.of(
            "minecraft:campfire_cooking", "minecraft:campfire",
            "minecraft:smoking", "minecraft:smoker",
            "minecraft:stonecutting", "minecraft:stonecutter");

    private static void vanillaTypes(MappingRegistrar registrar) {
        VANILLA_TYPES.forEach((typeId, blockId) -> {
            Identifier id = Identifier.parse(typeId);
            GenericRecipeRenderer renderer = GenericRecipeRenderer.of(
                    id, SimpleModRecipeMappings.icon(blockId), "gmrecipes.recipe.minecraft." + id.getPath());
            registrar.add(id, renderer::render);
        });
    }

    private static void genericFallback(MappingRegistrar registrar) {
        if (!GmRecipesConfig.genericFallbackForUnknownTypes()) {
            return;
        }
        Set<Identifier> alreadyHandled = guideMeHandledTypes();
        for (Identifier id : BuiltInRegistries.RECIPE_TYPE.keySet()) {
            if (alreadyHandled.contains(id) || registrar.covers(id)) {
                continue;
            }
            GenericRecipeRenderer renderer = GenericRecipeRenderer.of(id);
            registrar.add(id, holder -> renderer.render(holder));
        }
    }

    /**
     * GuideMe registers these as extension-point mappings, which are scanned before service-loader
     * ones, so covering them here would only add scan cost.
     */
    private static Set<Identifier> guideMeHandledTypes() {
        return Set.of(
                BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.CRAFTING),
                BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.SMELTING),
                BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.BLASTING),
                BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.SMITHING));
    }
}
