package dev.rylex.gmrecipes.compat.cookingforblockheads;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.ArrayList;
import java.util.List;
import net.blay09.mods.cookingforblockheads.recipe.KitchenProvidedRecipe;
import net.blay09.mods.cookingforblockheads.recipe.OvenRecipe;
import net.blay09.mods.cookingforblockheads.recipe.ToasterRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;

public final class CookingForBlockheadsGuideRecipes {

    private static final Identifier TOASTER = Identifier.parse("cookingforblockheads:toaster");

    private static final Identifier OVEN = Identifier.parse("cookingforblockheads:oven");

    private static final int MAX_INPUTS = 64;

    private CookingForBlockheadsGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add("cookingforblockheads:toaster", CookingForBlockheadsGuideRecipes::toaster);
        registrar.add("cookingforblockheads:oven", CookingForBlockheadsGuideRecipes::oven);
        registrar.add("cookingforblockheads:kitchen", CookingForBlockheadsGuideRecipes::kitchen);
    }

    private static LytBlock toaster(RecipeHolder<ToasterRecipe> holder) {
        return single(holder, "toaster", TOASTER, Items.BREAD);
    }

    private static LytBlock oven(RecipeHolder<OvenRecipe> holder) {
        return single(holder, "oven", OVEN, Items.FURNACE);
    }

    private static LytBlock kitchen(RecipeHolder<KitchenProvidedRecipe> holder) {
        KitchenProvidedRecipe recipe = holder.value();
        ItemStack result = recipe.resultItem().create();
        ItemStack source = new ItemStack(item(recipe.source(), Items.FURNACE));
        LytStandardRecipeBox.Builder builder = box("kitchen", item(recipe.source(), Items.FURNACE));
        if (!source.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(SlotContent.of(source))));
        }
        if (!result.isEmpty()) {
            builder.output(LytIngredientGrid.row(List.of(SlotContent.of(result))));
        }
        return builder.build(holder);
    }

    private static LytBlock single(
            RecipeHolder<? extends Recipe<SingleRecipeInput>> holder,
            String name,
            Identifier machine,
            ItemLike fallbackIcon) {
        Recipe<SingleRecipeInput> recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box(name, item(machine, fallbackIcon.asItem()));
        List<ItemStack> inputs = inputsOf(recipe);
        if (!inputs.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(SlotContent.ofItems(inputs))));
            ItemStack result = resultOf(recipe, inputs.getFirst());
            if (!result.isEmpty()) {
                builder.output(LytIngredientGrid.row(List.of(SlotContent.of(result))));
            }
        }
        return builder.build(holder);
    }

    private static Item item(Identifier id, Item fallback) {
        return BuiltInRegistries.ITEM.getOptional(id).orElse(fallback);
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

    private static ItemStack resultOf(Recipe<SingleRecipeInput> recipe, ItemStack input) {
        try {
            return recipe.assemble(new SingleRecipeInput(input));
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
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
