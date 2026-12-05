package dev.rylex.gmrecipes.compat.hephaestus;

import com.titammods.recipe.AlloyRecipe;
import com.titammods.setup.ModBlocks;
import com.titammods.setup.ModFluids;
import com.titammods.setup.ModRecipes;
import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.AlignItems;
import guideme.document.block.LytBlock;
import guideme.document.block.LytHBox;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public final class HephaestusGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final int FUEL_AMOUNT = 1000;
    private static final int MELTER_MAX_FUEL_TEMPERATURE = 1000;

    private HephaestusGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipes.MELTING_TYPE.get(), HephaestusGuideRecipes::melting);
        registrar.add(ModRecipes.ENTITY_MELTING_TYPE.get(), HephaestusGuideRecipes::entityMelting);
        registrar.add(ModRecipes.ALLOY_TYPE.get(), HephaestusGuideRecipes::alloying);
        registrar.add(ModRecipes.CASTING_TABLE_TYPE.get(), HephaestusGuideRecipes::castingTable);
        registrar.add(ModRecipes.CASTING_BASIN_TYPE.get(), HephaestusGuideRecipes::castingBasin);
    }

    private static LytBlock melting(RecipeHolder<ModRecipes.MeltingRecipe> holder) {
        ModRecipes.MeltingRecipe recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>();
        inputs.add(SlotContent.of(recipe.input()));
        LytStandardRecipeBox.Builder builder = box("melting", ModBlocks.SEARED_MELTER.get());
        builder.input(LytIngredientGrid.row(inputs));
        builder.output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.output()))));
        builder.addBottom(fuelRow(fuels(recipe.temperature())));
        builder.addBottom(temperature(recipe.temperature()));
        builder.addBottom(time(recipe.time()));
        return builder.build(holder);
    }

    private static LytBlock entityMelting(RecipeHolder<ModRecipes.EntityMeltingRecipe> holder) {
        ModRecipes.EntityMeltingRecipe recipe = holder.value();
        EntityType<?> type = recipe.entityType();
        LytStandardRecipeBox.Builder builder = box("entity_melting", ModBlocks.SMELTERY_CONTROLLER.get());
        if (type != null) {
            builder.addTop(label(type.getDescription()));
        }
        SlotContent egg = egg(type);
        SlotContent output = SlotContent.of(recipe.output());
        if (!egg.isEmpty() && !output.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(egg)));
            builder.output(LytIngredientGrid.row(List.of(output)));
        } else if (!output.isEmpty()) {
            builder.customBody(LytIngredientGrid.row(List.of(output)));
        } else if (!egg.isEmpty()) {
            builder.customBody(LytIngredientGrid.row(List.of(egg)));
        }
        builder.addBottom(fuelRow(fuels(0)));
        builder.addBottom(
                label(Component.translatable("gmrecipes.hephaestus.per_heart", DECIMAL.format(recipe.damage() / 2.0))));
        return builder.build(holder);
    }

    private static LytBlock alloying(RecipeHolder<AlloyRecipe> holder) {
        AlloyRecipe recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>();
        for (FluidStack input : recipe.inputs()) {
            inputs.add(SlotContent.of(input));
        }
        LytStandardRecipeBox.Builder builder = box("alloying", ModBlocks.SMELTERY_CONTROLLER.get());
        builder.input(LytIngredientGrid.row(inputs));
        builder.output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.output()))));
        builder.addBottom(fuelRow(fuels(recipe.temperature())));
        builder.addBottom(temperature(recipe.temperature()));
        return builder.build(holder);
    }

    private static LytBlock castingTable(RecipeHolder<ModRecipes.CastingTableRecipe> holder) {
        ModRecipes.CastingTableRecipe recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>();
        inputs.add(SlotContent.of(recipe.fluid()));
        Ingredient cast = recipe.cast();
        boolean hasCast = cast != null && !cast.isEmpty();
        if (hasCast) {
            inputs.add(SlotContent.of(cast));
        }
        LytStandardRecipeBox.Builder builder = box("casting_table", ModBlocks.SEARED_TABLE.get());
        builder.input(LytIngredientGrid.row(inputs));
        builder.output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.result()))));
        builder.addBottom(time(Math.max(1, recipe.coolingTime())));
        if (hasCast) {
            builder.addBottom(label(Component.translatable(
                    recipe.castConsumed()
                            ? "gmrecipes.hephaestus.cast_consumed"
                            : "gmrecipes.hephaestus.cast_reusable")));
        }
        return builder.build(holder);
    }

    private static LytBlock castingBasin(RecipeHolder<ModRecipes.CastingBasinRecipe> holder) {
        ModRecipes.CastingBasinRecipe recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>();
        inputs.add(SlotContent.of(recipe.input()));
        boolean hasCast = recipe.hasCast();
        if (hasCast) {
            inputs.add(SlotContent.of(recipe.cast()));
        }
        LytStandardRecipeBox.Builder builder = box("casting_basin", ModBlocks.SEARED_BASIN.get());
        builder.input(LytIngredientGrid.row(inputs));
        builder.output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.output()))));
        builder.addBottom(time(Math.max(1, recipe.time())));
        if (hasCast) {
            builder.addBottom(label(Component.translatable("gmrecipes.hephaestus.cast_consumed")));
        }
        return builder.build(holder);
    }

    private static SlotContent fuels(int temperature) {
        List<FluidStack> fuels = new ArrayList<>();
        if (temperature <= MELTER_MAX_FUEL_TEMPERATURE) {
            fuels.add(new FluidStack(Fluids.LAVA, FUEL_AMOUNT));
        }
        fuels.add(new FluidStack(ModFluids.MOLTEN_BLAZE.source.get(), FUEL_AMOUNT));
        return SlotContent.ofFluids(fuels);
    }

    private static LytBlock fuelRow(SlotContent fuels) {
        LytHBox row = new LytHBox();
        row.setGap(6);
        row.setAlignItems(AlignItems.CENTER);
        row.append(label(Component.translatable("gmrecipes.hephaestus.fuel")));
        row.append(LytIngredientGrid.row(List.of(fuels)));
        return row;
    }

    private static SlotContent egg(@Nullable EntityType<?> type) {
        if (type == null) {
            return SlotContent.empty();
        }
        SpawnEggItem egg = SpawnEggItem.byId(type);
        return egg == null ? SlotContent.empty() : SlotContent.of(new ItemStack(egg));
    }

    private static LytLabel temperature(int temperature) {
        return label(Component.translatable("gmrecipes.hephaestus.temperature", temperature));
    }

    private static LytLabel time(int ticks) {
        return label(Component.translatable(
                "gmrecipes.hephaestus.time",
                Component.translatable("gmrecipes.stat.ticks", ticks, DECIMAL.format(ticks / 20.0))));
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.hephaestus." + name);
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
