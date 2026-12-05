package dev.rylex.gmrecipes.compat.mekmm;

import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.RecyclerRecipe;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import dev.rylex.gmrecipes.compat.mekanism.MekanismChemicals;
import dev.rylex.gmrecipes.compat.mekanism.MekanismEnergy;
import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public final class MoreMachineGuideRecipes {

    private static final long PLANTING_TICKS = 200;

    private MoreMachineGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(MoreMachineRecipeType.PRESSING.get(), MoreMachineGuideRecipes::pressing);
        registrar.add(MoreMachineRecipeType.STAMPING.get(), MoreMachineGuideRecipes::stamper);
        registrar.add(MoreMachineRecipeType.PLANTING_STATION.get(), MoreMachineGuideRecipes::planting);
        registrar.add(MoreMachineRecipeType.RECYCLING.get(), MoreMachineGuideRecipes::recycler);
        registrar.add(MoreMachineRecipeType.LATHING.get(), holder -> box(MoreMachineBlocks.CNC_LATHE, "lathe")
                .input(row(SlotContent.ofItems(holder.value().getInput().getRepresentations())))
                .output(row(SlotContent.ofItems(holder.value().getOutputDefinition())))
                .build(holder));
        registrar.add(MoreMachineRecipeType.ROLLING_MILL.get(), holder -> box(
                        MoreMachineBlocks.CNC_ROLLING_MILL, "rolling_mill")
                .input(row(SlotContent.ofItems(holder.value().getInput().getRepresentations())))
                .output(row(SlotContent.ofItems(holder.value().getOutputDefinition())))
                .build(holder));
    }

    private static LytBlock pressing(RecipeHolder<TripleItemToItemRecipe> holder) {
        TripleItemToItemRecipe recipe = holder.value();
        return box(MoreMachineBlocks.PRESSER, "pressing")
                .input(row(
                        SlotContent.ofItems(recipe.getFirstInput().getRepresentations()),
                        SlotContent.ofItems(recipe.getSecondInput().getRepresentations()),
                        SlotContent.ofItems(recipe.getThirdInput().getRepresentations())))
                .output(row(SlotContent.ofItems(recipe.getOutputDefinition())))
                .build(holder);
    }

    private static LytBlock stamper(RecipeHolder<StamperRecipe> holder) {
        StamperRecipe recipe = holder.value();
        return box(MoreMachineBlocks.CNC_STAMPER, "stamper")
                .input(row(
                        SlotContent.ofItems(recipe.getInput().getRepresentations()),
                        SlotContent.ofItems(recipe.getMold().getRepresentations())))
                .output(row(SlotContent.ofItems(recipe.getOutputDefinition())))
                .build(holder);
    }

    private static LytBlock planting(RecipeHolder<PlantingRecipe> holder) {
        PlantingRecipe recipe = holder.value();
        long multiplier = recipe.perTickUsage() ? PLANTING_TICKS : 1;
        List<SlotContent> outputs = new ArrayList<>();
        outputs.add(SlotContent.ofItems(recipe.getMainOutputDefinition()));
        if (recipe.getSecondaryChance() > 0) {
            outputs.add(SlotContent.ofItems(recipe.getSecondaryOutputDefinition())
                    .withChance((float) recipe.getSecondaryChance()));
        }
        return box(MoreMachineBlocks.PLANTING_STATION, "planting")
                .input(row(
                        SlotContent.ofItems(recipe.getItemInput().getRepresentations()),
                        MekanismChemicals.of(recipe.getChemicalInput(), multiplier)))
                .output(LytIngredientGrid.row(outputs))
                .build(holder);
    }

    private static LytBlock recycler(RecipeHolder<RecyclerRecipe> holder) {
        RecyclerRecipe recipe = holder.value();
        return box(MoreMachineBlocks.RECYCLER, "recycler")
                .input(row(SlotContent.ofItems(recipe.getInput().getRepresentations())))
                .output(row(SlotContent.ofItems(recipe.getChanceOutputDefinition())
                        .withChance((float) recipe.getOutputChance())))
                .build(holder);
    }

    private static LytStandardRecipeBox.Builder box(ItemLike machine, String name) {
        String translated = Translations.resolve("gmrecipes.recipe.mekmm." + name);
        LytStandardRecipeBox.Builder builder = LytStandardRecipeBox.builder()
                .icon(machine)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(machine).getHoverName().getString());
        Component energy = MekanismEnergy.perTick(machine);
        if (energy != null) {
            builder.addBottom(new LytLabel(energy.getString(), RecipeBoxStyle.TEXT));
        }
        return builder;
    }

    private static LytIngredientGrid row(SlotContent... contents) {
        return LytIngredientGrid.row(List.of(contents));
    }
}
