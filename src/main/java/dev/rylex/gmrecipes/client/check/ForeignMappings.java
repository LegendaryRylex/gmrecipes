package dev.rylex.gmrecipes.client.check;

import dev.rylex.gmrecipes.GmRecipes;
import dev.rylex.gmrecipes.guide.GmRecipeMappings;
import dev.rylex.gmrecipes.guide.UnregisteredRecipeTypes;
import guideme.Guide;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.compiler.tags.RecipeTypeMappingSupplier.RecipeTypeMappings;
import guideme.document.block.LytBlock;
import java.util.HashSet;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

final class ForeignMappings {

    private ForeignMappings() {}

    static Set<Identifier> shared() {
        Set<Identifier> types = new HashSet<>();
        try {
            ServiceLoader.load(RecipeTypeMappingSupplier.class).stream()
                    .filter(provider -> provider.type() != GmRecipeMappings.class)
                    .forEach(provider -> collect(provider.type().getName(), provider.get(), types));
        } catch (ServiceConfigurationError e) {
            GmRecipes.LOGGER.warn("recipe check could not list the shared recipe mappings", e);
        }
        return types;
    }

    static Set<Identifier> forGuide(Guide guide) {
        Set<Identifier> types = new HashSet<>();
        for (RecipeTypeMappingSupplier supplier :
                guide.getExtensions().get(RecipeTypeMappingSupplier.EXTENSION_POINT)) {
            collect(guide.getId().toString(), supplier, types);
        }
        return types;
    }

    private static void collect(String source, RecipeTypeMappingSupplier supplier, Set<Identifier> types) {
        try {
            supplier.collect(new RecipeTypeMappings() {
                @Override
                public <T extends Recipe<C>, C extends RecipeInput> void addStreamFactory(
                        RecipeType<T> type, Function<RecipeHolder<T>, Stream<? extends LytBlock>> factory) {
                    Identifier id = UnregisteredRecipeTypes.idOf(type);
                    if (id != null) {
                        types.add(id);
                    }
                }
            });
        } catch (RuntimeException | LinkageError e) {
            GmRecipes.LOGGER.warn("recipe check could not read the recipe mappings of {}", source, e);
        }
    }
}
