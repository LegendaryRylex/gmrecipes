package dev.rylex.gmrecipes.compat.ftbunearthed;

import dev.ftb.mods.ftbunearthed.crafting.ItemWithChance;
import dev.ftb.mods.ftbunearthed.crafting.recipe.UneartherRecipe;
import dev.ftb.mods.ftbunearthed.item.WorkerToken;
import dev.rylex.gmrecipes.GmRecipes;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

public final class FtbUnearthedPlaceholderRecipes {

    private FtbUnearthedPlaceholderRecipes() {}

    @Nullable
    public static RecipeHolder<?> unearther() {
        VillagerProfession profession =
                BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse("minecraft:mason"));
        if (profession == null) {
            return null;
        }
        UneartherRecipe recipe = new UneartherRecipe(
                "minecraft:gravel",
                new WorkerToken.WorkerData(profession, 2),
                Ingredient.of(Items.BRUSH),
                100,
                List.of(
                        new ItemWithChance(new ItemStack(Items.FLINT), 0.45),
                        new ItemWithChance(new ItemStack(Items.IRON_NUGGET, 2), 0.18),
                        new ItemWithChance(new ItemStack(Items.CLAY_BALL), 0.15),
                        new ItemWithChance(new ItemStack(Items.BONE_MEAL), 0.05)),
                0.2F);
        return new RecipeHolder<>(GmRecipes.id("placeholder/ftbunearthed/unearther"), recipe);
    }
}
