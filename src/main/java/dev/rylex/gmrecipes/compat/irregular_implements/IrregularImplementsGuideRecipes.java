package dev.rylex.gmrecipes.compat.irregular_implements;

import dev.aaronhowser.mods.irregular_implements.recipe.machine.ImbuingRecipe;
import dev.aaronhowser.mods.irregular_implements.registry.ModBlocks;
import dev.aaronhowser.mods.irregular_implements.registry.ModRecipeTypes;
import dev.rylex.gmrecipes.guide.LytCanvas;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public final class IrregularImplementsGuideRecipes {

    private static final int[][] OUTER = {{20, 0}, {0, 20}, {20, 40}};
    private static final int CENTRE_X = 20;
    private static final int CENTRE_Y = 20;
    private static final int ARROW_X = 42;
    private static final int ARROW_Y = 22;
    private static final int OUTPUT_X = 68;

    private IrregularImplementsGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipeTypes.INSTANCE.getIMBUING().get(), IrregularImplementsGuideRecipes::imbuing);
    }

    private static LytBlock imbuing(RecipeHolder<ImbuingRecipe> holder) {
        ImbuingRecipe recipe = holder.value();
        List<Ingredient> outer = recipe.getOuterIngredients();
        LytCanvas canvas = new LytCanvas();
        for (int i = 0; i < Math.min(outer.size(), OUTER.length); i++) {
            canvas.slot(OUTER[i][0], OUTER[i][1], SlotContent.of(outer.get(i)));
        }
        canvas.slot(CENTRE_X, CENTRE_Y, SlotContent.of(recipe.getCenterIngredient()))
                .arrow(ARROW_X, ARROW_Y)
                .slot(OUTPUT_X, CENTRE_Y, SlotContent.of(recipe.getOutput()));
        return box("imbuing", ModBlocks.INSTANCE.getIMBUING_STATION().get())
                .customBody(canvas)
                .build(holder);
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.irregular_implements." + name);
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString());
    }
}
