package dev.rylex.gmrecipes.compat.tfmg;

import com.drmangotea.tfmg.recipes.CastingRecipe;
import com.drmangotea.tfmg.recipes.CokingRecipe;
import com.drmangotea.tfmg.recipes.DistillationRecipe;
import com.drmangotea.tfmg.recipes.HotBlastRecipe;
import com.drmangotea.tfmg.recipes.IndustrialBlastingRecipe;
import com.drmangotea.tfmg.recipes.PolarizingRecipe;
import com.drmangotea.tfmg.recipes.VatMachineRecipe;
import com.drmangotea.tfmg.recipes.WindingRecipe;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.drmangotea.tfmg.registry.TFMGItems;
import com.drmangotea.tfmg.registry.TFMGRecipeTypes;
import dev.rylex.gmrecipes.compat.create.CreateProcessing;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.Nullable;

public final class TfmgGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final int SIDE_GAP = 4;
    private static final int GRID_COLUMNS = 3;
    private static final int VAT_COLUMNS = 4;

    private static final Map<String, String> VAT_ITEMS = Map.of(
            "tfmg:steel_vat", "tfmg:steel_chemical_vat",
            "tfmg:cast_iron_vat", "tfmg:cast_iron_chemical_vat",
            "tfmg:firebrick_lined_vat", "tfmg:fireproof_chemical_vat");

    private static final Map<String, String> MACHINE_ITEMS = Map.of(
            "tfmg:mixing", "tfmg:industrial_mixer",
            "tfmg:centrifuge", "tfmg:centrifuge",
            "tfmg:electrode", "tfmg:electrode_holder",
            "tfmg:graphite_electrode", "tfmg:graphite_electrode");

    private TfmgGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(
                TFMGRecipeTypes.CASTING.<RecipeInput, CastingRecipe>getType(),
                holder -> processing(
                        holder, "casting", TFMGBlocks.CASTING_BASIN.get(), List.of(), ticks(holder.value())));
        registrar.add(
                TFMGRecipeTypes.COKING.<RecipeInput, CokingRecipe>getType(),
                holder -> processing(holder, "coking", TFMGBlocks.COKE_OVEN.get(), List.of(), ticks(holder.value())));
        registrar.add(
                TFMGRecipeTypes.DISTILLATION.<RecipeInput, DistillationRecipe>getType(),
                holder -> processing(
                        holder,
                        "distillation",
                        TFMGBlocks.STEEL_DISTILLATION_CONTROLLER.get(),
                        List.of(),
                        ticks(holder.value()),
                        heat(holder.value())));
        registrar.add(
                TFMGRecipeTypes.HOT_BLAST.<RecipeWrapper, HotBlastRecipe>getType(),
                holder -> processing(
                        holder, "hot_blast", TFMGBlocks.BLAST_STOVE.get(), List.of(), ticks(holder.value())));
        registrar.add(
                TFMGRecipeTypes.INDUSTRIAL_BLASTING.<RecipeInput, IndustrialBlastingRecipe>getType(),
                TfmgGuideRecipes::industrialBlasting);
        registrar.add(
                TFMGRecipeTypes.POLARIZING.<RecipeInput, PolarizingRecipe>getType(),
                holder ->
                        processing(holder, "polarizing", TFMGBlocks.POLARIZER.get(), List.of(), ticks(holder.value())));
        registrar.add(TFMGRecipeTypes.WINDING.<RecipeWrapper, WindingRecipe>getType(), TfmgGuideRecipes::winding);
        registrar.add(
                TFMGRecipeTypes.VAT_MACHINE_RECIPE.<RecipeInput, VatMachineRecipe>getType(), TfmgGuideRecipes::vat);
    }

    private static LytBlock industrialBlasting(RecipeHolder<IndustrialBlastingRecipe> holder) {
        IndustrialBlastingRecipe recipe = holder.value();
        List<SlotContent> extra = List.of(SlotContent.of(new ItemStack(TFMGItems.COAL_COKE_DUST.get())));
        return processing(
                holder,
                "industrial_blasting",
                TFMGBlocks.BLAST_FURNACE_OUTPUT.get(),
                extra,
                ticks(recipe),
                recipe.hotAirUsage > 0
                        ? label(Component.translatable(
                                "gmrecipes.tfmg.hot_air_usage", String.valueOf(recipe.hotAirUsage)))
                        : null);
    }

    private static LytBlock winding(RecipeHolder<WindingRecipe> holder) {
        WindingRecipe recipe = holder.value();
        int turns = recipe.getProcessingDuration();
        return processing(
                holder,
                "winding",
                TFMGBlocks.WINDING_MACHINE.get(),
                List.of(),
                turns > 0 ? label(Component.translatable("gmrecipes.tfmg.turns", String.valueOf(turns))) : null);
    }

    private static LytBlock vat(RecipeHolder<VatMachineRecipe> holder) {
        VatMachineRecipe recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>(stacked(recipe.getIngredients()));
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            inputs.add(SlotContent.of(fluid));
        }
        LytStandardRecipeBox.Builder builder = box("vat_machine_recipe", TFMGBlocks.STEEL_CHEMICAL_VAT.get());
        body(builder, inputs, outputs(recipe), VAT_COLUMNS);
        LytLabel time = ticks(recipe);
        if (time != null) {
            builder.addBottom(time);
        }
        if (recipe.heatLevel != 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.tfmg.vat_heat", DECIMAL.format((recipe.heatLevel + 10.0F) / 10.0F))));
        }
        if (recipe.minSize > 0) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.tfmg.vat_min_size", String.valueOf(recipe.minSize))));
        }
        LytBlock vats = stationRow("gmrecipes.tfmg.vats", recipe.allowedVatTypes, VAT_ITEMS);
        if (vats != null) {
            builder.addBottom(vats);
        }
        LytBlock machines = stationRow("gmrecipes.tfmg.machines", recipe.machines, MACHINE_ITEMS);
        if (machines != null) {
            builder.addBottom(machines);
        }
        return builder.build(holder);
    }

    @Nullable
    private static LytBlock stationRow(String labelKey, @Nullable List<String> ids, Map<String, String> items) {
        if (ids == null) {
            return null;
        }
        List<SlotContent> slots = new ArrayList<>();
        Map<String, Boolean> seen = new HashMap<>();
        for (String id : ids) {
            String itemId = items.get(id);
            if (itemId == null || seen.put(itemId, true) != null) {
                continue;
            }
            ResourceLocation location = ResourceLocation.tryParse(itemId);
            Item item = location == null ? Items.AIR : BuiltInRegistries.ITEM.get(location);
            if (item != Items.AIR) {
                slots.add(SlotContent.of(new ItemStack(item)));
            }
        }
        if (slots.isEmpty()) {
            return null;
        }
        LytHBox row = new LytHBox();
        row.setGap(SIDE_GAP);
        row.setAlignItems(AlignItems.CENTER);
        row.append(label(Component.translatable(labelKey)));
        row.append(LytIngredientGrid.row(slots));
        return row;
    }

    private static LytBlock processing(
            RecipeHolder<? extends Recipe<?>> holder,
            String name,
            ItemLike icon,
            List<SlotContent> extraInputs,
            @Nullable LytLabel... lines) {
        Recipe<?> recipe = holder.value();
        List<SlotContent> inputs = new ArrayList<>(stacked(recipe.getIngredients()));
        inputs.addAll(extraInputs);
        for (SizedFluidIngredient fluid : CreateProcessing.fluidInputs(recipe)) {
            inputs.add(SlotContent.of(fluid));
        }
        LytStandardRecipeBox.Builder builder = box(name, icon);
        body(builder, inputs, outputs(recipe), GRID_COLUMNS);
        for (LytLabel line : lines) {
            if (line != null) {
                builder.addBottom(line);
            }
        }
        return builder.build(holder);
    }

    private static List<SlotContent> outputs(Recipe<?> recipe) {
        return CreateProcessing.outputs(recipe);
    }

    private static void body(
            LytStandardRecipeBox.Builder builder,
            List<SlotContent> inputs,
            List<SlotContent> outputs,
            int inputColumns) {
        if (inputs.stream().anyMatch(content -> !content.isEmpty())) {
            builder.input(LytIngredientGrid.wrapped(inputs, inputColumns));
        }
        if (outputs.stream().anyMatch(content -> !content.isEmpty())) {
            builder.output(LytIngredientGrid.wrapped(outputs, GRID_COLUMNS));
        }
    }

    private static List<SlotContent> stacked(List<Ingredient> ingredients) {
        Map<String, SlotContent> contents = new LinkedHashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        for (Ingredient ingredient : ingredients) {
            SlotContent content = SlotContent.of(ingredient);
            contents.putIfAbsent(content.key(), content);
            counts.merge(content.key(), 1, Integer::sum);
        }
        List<SlotContent> stacked = new ArrayList<>();
        contents.forEach((key, content) -> stacked.add(content.withCount(counts.get(key))));
        return stacked;
    }

    @Nullable
    private static LytLabel ticks(Recipe<?> recipe) {
        int ticks = CreateProcessing.duration(recipe);
        if (ticks <= 0) {
            return null;
        }
        return label(Component.translatable(
                "gmrecipes.tfmg.time",
                Component.translatable("gmrecipes.stat.ticks", ticks, DECIMAL.format(ticks / 20.0))));
    }

    @Nullable
    private static LytLabel heat(Recipe<?> recipe) {
        String heat = CreateProcessing.heatName(recipe);
        if (heat == null) {
            return null;
        }
        return label(Component.translatable("create.recipe.heat_requirement." + heat));
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.tfmg." + name);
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
