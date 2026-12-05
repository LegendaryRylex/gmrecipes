package dev.rylex.gmrecipes.compat.cookingforblockheads;

import dev.rylex.gmrecipes.GmRecipes;
import net.blay09.mods.cookingforblockheads.recipe.OvenRecipe;
import net.blay09.mods.cookingforblockheads.recipe.ToasterRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class CookingForBlockheadsPlaceholderRecipes {

    private CookingForBlockheadsPlaceholderRecipes() {}

    public static RecipeHolder<?> oven() {
        return new RecipeHolder<>(
                ResourceKey.create(Registries.RECIPE, GmRecipes.id("placeholder/cookingforblockheads/oven")),
                new OvenRecipe(Ingredient.of(Items.BEEF), new ItemStackTemplate(Items.COOKED_BEEF)));
    }

    public static RecipeHolder<?> toaster() {
        return new RecipeHolder<>(
                ResourceKey.create(Registries.RECIPE, GmRecipes.id("placeholder/cookingforblockheads/toaster")),
                new ToasterRecipe(Ingredient.of(Items.BREAD), new ItemStackTemplate(Items.BAKED_POTATO)));
    }
}
