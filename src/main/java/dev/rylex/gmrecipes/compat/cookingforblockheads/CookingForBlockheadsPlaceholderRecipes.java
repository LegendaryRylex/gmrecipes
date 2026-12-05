package dev.rylex.gmrecipes.compat.cookingforblockheads;

import dev.rylex.gmrecipes.GmRecipes;
import net.blay09.mods.cookingforblockheads.recipe.OvenRecipe;
import net.blay09.mods.cookingforblockheads.recipe.ToasterRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class CookingForBlockheadsPlaceholderRecipes {

    private CookingForBlockheadsPlaceholderRecipes() {}

    public static RecipeHolder<?> oven() {
        return new RecipeHolder<>(
                GmRecipes.id("placeholder/cookingforblockheads/oven"),
                new OvenRecipe(Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF)));
    }

    public static RecipeHolder<?> toaster() {
        return new RecipeHolder<>(
                GmRecipes.id("placeholder/cookingforblockheads/toaster"),
                new ToasterRecipe(Ingredient.of(Items.BREAD), new ItemStack(Items.BAKED_POTATO)));
    }
}
