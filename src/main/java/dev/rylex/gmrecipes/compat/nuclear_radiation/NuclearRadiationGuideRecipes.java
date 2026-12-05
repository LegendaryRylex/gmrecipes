package dev.rylex.gmrecipes.compat.nuclear_radiation;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import igentuman.nr.NuclearRadiation;
import igentuman.nr.integration.jei.JeiFormat;
import igentuman.nr.recipe.BlockIrradiationRecipe;
import igentuman.nr.recipe.MutationRecipe;
import igentuman.nr.recipe.NRRecipes;
import igentuman.nr.util.TextUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class NuclearRadiationGuideRecipes {

    private static final int OUTPUT_COLUMNS = 5;

    private NuclearRadiationGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(NRRecipes.BLOCK_IRRADIATION_TYPE.get(), NuclearRadiationGuideRecipes::blockIrradiation);
        registrar.add(NRRecipes.MUTATION_TYPE.get(), NuclearRadiationGuideRecipes::mutation);
    }

    private static LytBlock blockIrradiation(RecipeHolder<BlockIrradiationRecipe> holder) {
        BlockIrradiationRecipe recipe = holder.value();

        List<ItemStack> inputs = new ArrayList<>();
        for (Block block : recipe.resolvedInputBlocks()) {
            ItemStack stack = new ItemStack(block);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        int total = 0;
        for (BlockIrradiationRecipe.BlockOutput output : recipe.outputs()) {
            total += Math.max(0, output.weight());
        }
        List<SlotContent> outputs = new ArrayList<>();
        for (BlockIrradiationRecipe.BlockOutput output : recipe.outputs()) {
            ItemStack stack = new ItemStack(output.block());
            if (stack.isEmpty()) {
                continue;
            }
            SlotContent content = SlotContent.of(stack);
            if (total > 0 && recipe.outputs().size() > 1) {
                content = content.withChance((float) Math.max(0, output.weight()) / total);
            }
            outputs.add(content);
        }

        LytStandardRecipeBox.Builder builder =
                box("block_irradiation", NuclearRadiation.CREATIVE_RAD_SOURCE_ITEM.get());
        if (!inputs.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(SlotContent.ofItems(inputs))));
        }
        if (outputs.stream().anyMatch(content -> !content.isEmpty())) {
            builder.output(LytIngredientGrid.wrapped(outputs, OUTPUT_COLUMNS));
        }
        builder.addBottom(label(Component.translatable(
                "gmrecipes.nuclear_radiation.min_activity", JeiFormat.activity(recipe.minBq()))));
        builder.addBottom(label(
                Component.translatable("gmrecipes.nuclear_radiation.chance", JeiFormat.percent(recipe.chance()))));
        return builder.build(holder);
    }

    private static LytBlock mutation(RecipeHolder<MutationRecipe> holder) {
        MutationRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("mutation", Items.CREEPER_SPAWN_EGG);
        SlotContent input = egg(recipe.input().type());
        SlotContent output = egg(recipe.result().type());
        if (!input.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(input)));
        }
        if (!output.isEmpty()) {
            builder.output(LytIngredientGrid.row(List.of(output)));
        }
        builder.addBottom(label(Component.translatable(
                "gmrecipes.nuclear_radiation.total_dose", TextUtils.formatSv(recipe.totalDoseSv()))));
        builder.addBottom(label(Component.translatable(
                "gmrecipes.nuclear_radiation.min_rate", TextUtils.formatSvPerHour(recipe.minSvPerHour()))));
        if (recipe.maxSvPerHour() < Double.MAX_VALUE) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclear_radiation.max_rate", TextUtils.formatSvPerHour(recipe.maxSvPerHour()))));
        }
        builder.addBottom(label(
                Component.translatable("gmrecipes.nuclear_radiation.chance", JeiFormat.percent(recipe.chance()))));
        return builder.build(holder);
    }

    private static SlotContent egg(EntityType<?> type) {
        return SpawnEggItem.byId(type)
                .map(egg -> SlotContent.of(new ItemStack(egg)))
                .orElseGet(SlotContent::empty);
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.nuclear_radiation." + name);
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
