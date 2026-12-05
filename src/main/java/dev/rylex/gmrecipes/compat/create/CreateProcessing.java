package dev.rylex.gmrecipes.compat.create;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import dev.rylex.gmrecipes.guide.SlotContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

public final class CreateProcessing {

    private CreateProcessing() {}

    public static List<SizedFluidIngredient> fluidInputs(Recipe<?> recipe) {
        return recipe instanceof ProcessingRecipe<?, ?> processing ? processing.getFluidIngredients() : List.of();
    }

    public static List<SlotContent> outputs(Recipe<?> recipe) {
        List<SlotContent> outputs = new ArrayList<>();
        if (recipe instanceof ProcessingRecipe<?, ?> processing) {
            for (ProcessingOutput output : processing.getRollableResults()) {
                outputs.add(SlotContent.of(output.getStack()).withChance(output.getChance()));
            }
            for (FluidStack fluid : processing.getFluidResults()) {
                outputs.add(SlotContent.of(fluid));
            }
        }
        return outputs;
    }

    public static int duration(Recipe<?> recipe) {
        return recipe instanceof ProcessingRecipe<?, ?> processing ? processing.getProcessingDuration() : 0;
    }

    @Nullable
    public static String heatName(Recipe<?> recipe) {
        if (recipe instanceof ProcessingRecipe<?, ?> processing && processing.getRequiredHeat() != HeatCondition.NONE) {
            return processing.getRequiredHeat().getSerializedName();
        }
        return null;
    }
}
