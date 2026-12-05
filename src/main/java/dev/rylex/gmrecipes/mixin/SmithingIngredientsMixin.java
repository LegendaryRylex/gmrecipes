package dev.rylex.gmrecipes.mixin;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "guideme.internal.extensions.VanillaRecipes")
abstract class SmithingIngredientsMixin {

    @Inject(method = "getSmithingIngredients", at = @At("RETURN"), cancellable = true)
    private static void gmrecipes$readModdedIngredients(
            SmithingRecipe recipe, CallbackInfoReturnable<List<Ingredient>> cir) {
        if (!cir.getReturnValue().isEmpty()) {
            return;
        }
        cir.setReturnValue(Arrays.asList(
                recipe.templateIngredient().orElse(null),
                recipe.baseIngredient(),
                recipe.additionIngredient().orElse(null)));
    }
}
