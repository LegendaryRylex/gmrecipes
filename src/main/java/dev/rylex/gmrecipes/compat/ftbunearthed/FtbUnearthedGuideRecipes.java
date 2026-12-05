package dev.rylex.gmrecipes.compat.ftbunearthed;

import com.mojang.datafixers.util.Either;
import dev.ftb.mods.ftbunearthed.crafting.ItemWithChance;
import dev.ftb.mods.ftbunearthed.crafting.recipe.UneartherRecipe;
import dev.ftb.mods.ftbunearthed.item.WorkerToken;
import dev.ftb.mods.ftbunearthed.registry.ModBlocks;
import dev.ftb.mods.ftbunearthed.registry.ModDataComponents;
import dev.ftb.mods.ftbunearthed.registry.ModItems;
import dev.ftb.mods.ftbunearthed.registry.ModRecipes;
import dev.rylex.gmrecipes.guide.LytCanvas;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

public final class FtbUnearthedGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final int WORKER_X = 0;
    private static final int WORKER_Y = 0;
    private static final int TOOL_Y = 22;
    private static final int INPUT_X = 24;
    private static final int INPUT_Y = 11;
    private static final int ARROW_X = 46;
    private static final int ARROW_Y = 11;
    private static final int OUTPUT_X = 76;
    private static final int OUTPUT_PITCH = 18;
    private static final int OUTPUT_COLUMNS = 4;
    private static final int FLUID_AMOUNT = 1000;

    private FtbUnearthedGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipes.UNEARTHER_TYPE.get(), FtbUnearthedGuideRecipes::unearther);
    }

    private static LytBlock unearther(RecipeHolder<UneartherRecipe> holder) {
        UneartherRecipe recipe = holder.value();
        WorkerToken.WorkerData worker = recipe.getWorkerData();

        ItemStack token = new ItemStack(ModItems.WORKER_TOKEN.get());
        token.set(ModDataComponents.WORKER_DATA.get(), worker.hideTooltip(true));

        List<ItemStack> inputItems = new ArrayList<>();
        List<FluidStack> inputFluids = new ArrayList<>();
        for (Either<ItemStack, net.minecraft.world.level.material.Fluid> input : recipe.getInputsForDisplay()) {
            input.ifLeft(inputItems::add).ifRight(fluid -> inputFluids.add(new FluidStack(fluid, FLUID_AMOUNT)));
        }

        LytCanvas canvas = new LytCanvas();
        canvas.slot(WORKER_X, WORKER_Y, SlotContent.of(token));
        canvas.slot(WORKER_X, TOOL_Y, SlotContent.of(recipe.getToolItem()));
        canvas.slot(INPUT_X, INPUT_Y, inputItems.isEmpty() ? SlotContent.empty() : SlotContent.ofItems(inputItems));
        canvas.slot(
                INPUT_X,
                INPUT_Y,
                inputItems.isEmpty() && !inputFluids.isEmpty()
                        ? SlotContent.ofFluids(inputFluids)
                        : SlotContent.empty());
        canvas.arrow(ARROW_X, ARROW_Y);

        List<ItemWithChance> outputs = recipe.getOutputs();
        for (int i = 0; i < outputs.size(); i++) {
            ItemWithChance output = outputs.get(i);
            canvas.slot(
                    OUTPUT_X + (i % OUTPUT_COLUMNS) * OUTPUT_PITCH,
                    (i / OUTPUT_COLUMNS) * OUTPUT_PITCH,
                    SlotContent.of(output.item()).withChance((float) output.chance()));
        }

        LytStandardRecipeBox.Builder builder =
                box("unearther", ModBlocks.CORE.get()).customBody(canvas);
        builder.addBottom(label(Component.translatable(
                "gmrecipes.ftbunearthed.worker", worker.getProfessionName().getString(), worker.getVillagerLevel())));
        if (recipe.getProcessingTime() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.ftbunearthed.time",
                    Component.translatable(
                            "gmrecipes.stat.ticks",
                            recipe.getProcessingTime(),
                            DECIMAL.format(recipe.getProcessingTime() / 20.0)))));
        }
        if (recipe.getDamageChance() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.ftbunearthed.damage_chance", DECIMAL.format(100.0 * recipe.getDamageChance()))));
        }
        return builder.build(holder);
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.ftbunearthed." + name);
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString());
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }
}
