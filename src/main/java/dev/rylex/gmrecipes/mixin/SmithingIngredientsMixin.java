package dev.rylex.gmrecipes.mixin;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {"guideme.document.block.recipes.LytSmithingRecipe", "guideme.internal.extensions.VanillaRecipes"})
abstract class SmithingIngredientsMixin {

    @Inject(
            method = {"getIngredients", "getSmithingIngredients"},
            at = @At("RETURN"),
            cancellable = true)
    private static void gmrecipes$readModdedIngredients(
            SmithingRecipe recipe, CallbackInfoReturnable<List<Ingredient>> cir) {
        if (!cir.getReturnValue().isEmpty()) {
            return;
        }
        List<Ingredient> found = new ArrayList<>();
        for (Field field : recipe.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !Ingredient.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                if (field.trySetAccessible() && field.get(recipe) instanceof Ingredient ingredient) {
                    found.add(ingredient);
                }
            } catch (IllegalAccessException | RuntimeException e) {
                return;
            }
        }
        if (!found.isEmpty()) {
            cir.setReturnValue(List.copyOf(found));
        }
    }
}
