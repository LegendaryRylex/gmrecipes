package dev.rylex.gmrecipes.compat.cookingforblockheads;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.ArrayList;
import java.util.List;
import net.blay09.mods.cookingforblockheads.recipe.ModRecipes;
import net.blay09.mods.cookingforblockheads.recipe.OvenRecipe;
import net.blay09.mods.cookingforblockheads.recipe.ToasterRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public final class CookingForBlockheadsGuideRecipes {

    private static final ResourceLocation TOASTER = ResourceLocation.parse("cookingforblockheads:toaster");

    private static final ResourceLocation OVEN = ResourceLocation.parse("cookingforblockheads:oven");

    private static final int MAX_INPUTS = 64;

    private CookingForBlockheadsGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipes.TOASTER_RECIPE_ID, CookingForBlockheadsGuideRecipes::toaster);
        registrar.add(ModRecipes.OVEN_RECIPE_ID, CookingForBlockheadsGuideRecipes::oven);
    }

    private static LytBlock toaster(RecipeHolder<ToasterRecipe> holder) {
        return single(holder, "toaster", TOASTER, Items.BREAD);
    }

    private static LytBlock oven(RecipeHolder<OvenRecipe> holder) {
        return single(holder, "oven", OVEN, Items.FURNACE);
    }

    private static LytBlock single(
            RecipeHolder<? extends Recipe<SingleRecipeInput>> holder,
            String name,
            ResourceLocation machine,
            ItemLike fallbackIcon) {
        Recipe<SingleRecipeInput> recipe = holder.value();
        ItemLike icon = BuiltInRegistries.ITEM
                .getOptional(machine)
                .map(item -> (ItemLike) item)
                .orElse(fallbackIcon);
        LytStandardRecipeBox.Builder builder = box(name, icon);
        ItemStack result = resultOf(recipe);
        List<ItemStack> inputs = inputsOf(recipe);
        if (!inputs.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(SlotContent.ofItems(inputs))));
        }
        if (!result.isEmpty()) {
            builder.output(LytIngredientGrid.row(List.of(SlotContent.of(result))));
        }
        return builder.build(holder);
    }

    private static List<ItemStack> inputsOf(Recipe<SingleRecipeInput> recipe) {
        List<ItemStack> inputs = new ArrayList<>();
        try {
            for (Item item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (!stack.isEmpty() && recipe.matches(new SingleRecipeInput(stack), null)) {
                    inputs.add(stack);
                    if (inputs.size() >= MAX_INPUTS) {
                        break;
                    }
                }
            }
        } catch (RuntimeException e) {
            return inputs;
        }
        return inputs;
    }

    private static ItemStack resultOf(Recipe<SingleRecipeInput> recipe) {
        RegistryAccess access = registryAccess();
        return access == null ? ItemStack.EMPTY : recipe.getResultItem(access);
    }

    @Nullable
    private static RegistryAccess registryAccess() {
        try {
            return guideme.internal.util.Platform.getClientRegistryAccess();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.cookingforblockheads." + name);
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString());
    }
}
