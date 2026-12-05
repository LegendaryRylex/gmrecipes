package dev.rylex.gmrecipes.compat.chipped;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import earth.terrarium.chipped.common.recipes.ChippedRecipe;
import earth.terrarium.chipped.common.registry.ModItems;
import earth.terrarium.chipped.common.registry.ModRecipeTypes;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public final class ChippedGuideRecipes {

    private static final int COLUMNS = 8;

    private ChippedGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipeTypes.WORKBENCH.get(), ChippedGuideRecipes::workbench);
    }

    private static LytStandardRecipeBox workbench(RecipeHolder<ChippedRecipe> holder) {
        ChippedRecipe recipe = holder.value();
        ItemLike icon = BuiltInRegistries.ITEM
                .getOptional(holder.id())
                .map(item -> (ItemLike) item)
                .orElseGet(ModItems.MASON_TABLE::get);

        List<SlotContent> groups = new ArrayList<>();
        for (Ingredient ingredient : recipe.ingredients()) {
            SlotContent content = SlotContent.of(ingredient);
            if (!content.isEmpty()) {
                groups.add(content);
            }
        }

        LytStandardRecipeBox.Builder builder =
                LytStandardRecipeBox.builder().icon(icon).title(title(icon));
        if (!groups.isEmpty()) {
            builder.customBody(LytIngredientGrid.wrapped(groups, COLUMNS));
            builder.addBottom(new LytLabel(
                    Component.translatable("gmrecipes.chipped.groups", groups.size())
                            .getString(),
                    RecipeBoxStyle.TEXT));
        }
        return builder.build(holder);
    }

    private static String title(ItemLike icon) {
        Item item = icon.asItem();
        return new ItemStack(item).getHoverName().getString();
    }
}
