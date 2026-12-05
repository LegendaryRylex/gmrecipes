package dev.rylex.gmrecipes.compat.fossilslegacy;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.internal.util.Platform;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import willatendo.fossilslegacy.server.analyzer_result.AnalyzerResult;
import willatendo.fossilslegacy.server.recipe.recipes.AnalyzationRecipe;
import willatendo.fossilslegacy.server.recipe.recipes.ArchaeologyRecipe;
import willatendo.fossilslegacy.server.recipe.recipes.CultivationRecipe;
import willatendo.fossilslegacy.server.registry.FARegistries;

public final class FossilsLegacyGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final int OUTPUT_COLUMNS = 4;

    private FossilsLegacyGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add("fossilslegacy:archaeology", FossilsLegacyGuideRecipes::archaeology);
        registrar.add("fossilslegacy:cultivation", FossilsLegacyGuideRecipes::cultivation);
        registrar.add("fossilslegacy:analyzation", FossilsLegacyGuideRecipes::analyzation);
    }

    private static LytBlock archaeology(RecipeHolder<ArchaeologyRecipe> holder) {
        ArchaeologyRecipe recipe = holder.value();
        return box("archaeology", icon("archaeology_workbench"))
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.ingredient))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.result))))
                .addBottom(time(recipe.getTime()))
                .build(holder);
    }

    private static LytBlock cultivation(RecipeHolder<CultivationRecipe> holder) {
        CultivationRecipe recipe = holder.value();
        return box("cultivation", icon("lime_cultivator"))
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.ingredient))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.result))))
                .addBottom(time(recipe.getTime()))
                .build(holder);
    }

    private static LytBlock analyzation(RecipeHolder<AnalyzationRecipe> holder) {
        AnalyzationRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("analyzation", icon("analyzer"))
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.ingredient))));
        List<AnalyzerResult> results = results(recipe);
        int total = 0;
        for (AnalyzerResult result : results) {
            total += Math.max(result.weight(), 0);
        }
        List<SlotContent> outputs = new ArrayList<>();
        for (AnalyzerResult result : results) {
            ItemStack stack = result.output();
            SlotContent content = SlotContent.of(stack);
            if (results.size() > 1 && total > 0) {
                content = content.withChance((float) result.weight() / total);
            }
            outputs.add(content);
        }
        if (outputs.stream().anyMatch(content -> !content.isEmpty())) {
            builder.output(LytIngredientGrid.wrapped(outputs, OUTPUT_COLUMNS));
        }
        return builder.addBottom(time(recipe.getTime())).build(holder);
    }

    private static List<AnalyzerResult> results(AnalyzationRecipe recipe) {
        List<AnalyzerResult> list = new ArrayList<>();
        try {
            var access = Platform.getClientRegistryAccess();
            var registry = access.registryOrThrow(FARegistries.ANALYZER_RESULT);
            HolderSet.Named<AnalyzerResult> set =
                    registry.getTag(recipe.results).orElse(null);
            if (set != null) {
                set.forEach(holder -> list.add(holder.value()));
            }
        } catch (RuntimeException e) {
            return list;
        }
        return list;
    }

    private static ItemLike icon(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("fossilslegacy", path));
    }

    private static LytLabel time(int ticks) {
        return label(Component.translatable(
                "gmrecipes.fossilslegacy.time",
                Component.translatable("gmrecipes.stat.ticks", ticks, DECIMAL.format(ticks / 20.0))));
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.fossilslegacy." + name);
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString());
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }
}
