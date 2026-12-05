package dev.rylex.gmrecipes.compat.nuclearcraft;

import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.recipes.LytStandardRecipeBox;
import igentuman.nc.api.particle.ParticleDefinition;
import igentuman.nc.api.particle.ParticleIngredient;
import igentuman.nc.api.particle.ParticleStack;
import igentuman.nc.recipe.FluidOutput;
import igentuman.nc.recipe.ItemOutput;
import igentuman.nc.recipe.OreVeinRecipe;
import igentuman.nc.recipe.UniversalProcessorRecipe;
import igentuman.nc.recipe.bomb.NcBlastRecipes;
import igentuman.nc.recipe.bomb.NuclearBlastRecipe;
import igentuman.nc.recipe.fission.BoilingRecipe;
import igentuman.nc.recipe.fission.FissionFuelRecipe;
import igentuman.nc.recipe.fission.FissionRecipes;
import igentuman.nc.recipe.fusion.FusionCoolantRecipe;
import igentuman.nc.recipe.fusion.FusionRecipe;
import igentuman.nc.recipe.fusion.FusionRecipes;
import igentuman.nc.recipe.heat_exchanger.HeatExchangerRecipe;
import igentuman.nc.recipe.heat_exchanger.HeatExchangerRecipes;
import igentuman.nc.recipe.kugelblitz.KugelblitzRecipe;
import igentuman.nc.recipe.kugelblitz.KugelblitzRecipes;
import igentuman.nc.recipe.particle.AcceleratorCoolantRecipe;
import igentuman.nc.recipe.particle.CollisionChamberRecipe;
import igentuman.nc.recipe.particle.DecayChamberRecipe;
import igentuman.nc.recipe.particle.ParticleRecipes;
import igentuman.nc.recipe.particle.TargetChamberRecipe;
import igentuman.nc.recipe.turbine.TurbineRecipe;
import igentuman.nc.recipe.turbine.TurbineRecipes;
import igentuman.nc.registration.ModEntry;
import igentuman.nc.setup.ModEntries;
import igentuman.nc.setup.Registers;
import igentuman.nc.util.TextUtils;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

public final class NuclearCraftGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final int GRID_COLUMNS = 3;

    private NuclearCraftGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        processors(registrar);
        registrar.add(FissionRecipes.FUEL_TYPE.get(), NuclearCraftGuideRecipes::fissionFuel);
        registrar.add(FissionRecipes.BOILING_TYPE.get(), NuclearCraftGuideRecipes::boiling);
        registrar.add(HeatExchangerRecipes.HX_TYPE.get(), NuclearCraftGuideRecipes::heatExchanger);
        registrar.add(NcBlastRecipes.TYPE.get(), NuclearCraftGuideRecipes::nuclearBlast);
        registrar.add(FusionRecipes.FUSION_TYPE.get(), NuclearCraftGuideRecipes::fusion);
        registrar.add(FusionRecipes.COOLANT_TYPE.get(), NuclearCraftGuideRecipes::fusionCoolant);
        registrar.add(TurbineRecipes.TURBINE_TYPE.get(), NuclearCraftGuideRecipes::turbine);
        registrar.add(KugelblitzRecipes.KUGELBLITZ_TYPE.get(), NuclearCraftGuideRecipes::kugelblitz);
        registrar.add(ParticleRecipes.ACCELERATOR_COOLANT_TYPE.get(), NuclearCraftGuideRecipes::acceleratorCoolant);
        registrar.add(ParticleRecipes.TARGET_CHAMBER_TYPE.get(), NuclearCraftGuideRecipes::targetChamber);
        registrar.add(ParticleRecipes.DECAY_CHAMBER_TYPE.get(), NuclearCraftGuideRecipes::decayChamber);
        registrar.add(ParticleRecipes.COLLISION_CHAMBER_TYPE.get(), NuclearCraftGuideRecipes::collisionChamber);
        oreVeins(registrar);
    }

    @SuppressWarnings("unchecked")
    private static void processors(MappingRegistrar registrar) {
        for (ModEntry entry : new ArrayList<>(ModEntries.ENTRIES.values())) {
            try {
                if (!entry.hasRecipes()
                        || !entry.isEnabled()
                        || !(entry.recipeSerializer().get()
                                instanceof igentuman.nc.recipe.UniversalProcessorRecipeSerializer)) {
                    continue;
                }
                RecipeType<UniversalProcessorRecipe> type = (RecipeType<UniversalProcessorRecipe>)
                        entry.recipeType().get();
                String name = entry.name();
                ItemLike icon = iconOf(name);
                registrar.add(type, holder -> processor(holder, name, icon));
            } catch (RuntimeException e) {
                continue;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void oreVeins(MappingRegistrar registrar) {
        try {
            ModEntry entry = ModEntries.get("nc_ore_veins");
            if (entry != null && entry.hasRecipes()) {
                registrar.add((RecipeType<OreVeinRecipe>) entry.recipeType().get(), NuclearCraftGuideRecipes::oreVein);
            }
        } catch (RuntimeException e) {
            return;
        }
    }

    private static LytBlockHolder processorBody(UniversalProcessorRecipe recipe) {
        List<SlotContent> inputs = new ArrayList<>();
        for (SizedIngredient input : recipe.getItemInputs()) {
            inputs.add(SlotContent.of(input));
        }
        for (SizedFluidIngredient input : recipe.getFluidInputs()) {
            inputs.add(SlotContent.of(input));
        }
        List<SlotContent> outputs = new ArrayList<>();
        for (ItemOutput output : recipe.getItemOutputs()) {
            outputs.add(SlotContent.ofItems(output.members()));
        }
        for (FluidOutput output : recipe.getFluidOutputs()) {
            outputs.add(SlotContent.ofFluids(output.members()));
        }
        return new LytBlockHolder(inputs, outputs);
    }

    private static guideme.document.block.LytBlock processor(
            RecipeHolder<UniversalProcessorRecipe> holder, String name, ItemLike icon) {
        UniversalProcessorRecipe recipe = holder.value();
        LytBlockHolder body = processorBody(recipe);
        LytStandardRecipeBox.Builder builder = box(name, icon);
        applyBody(builder, body.inputs(), body.outputs());
        int time = processTime(recipe);
        if (time > 0) {
            builder.addBottom(timeLine(time));
        }
        int energy = energyPerTick(recipe);
        if (energy > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.energy", energy)));
        }
        return builder.build(holder);
    }

    private static int processTime(UniversalProcessorRecipe recipe) {
        try {
            return recipe.getProcessTime();
        } catch (RuntimeException e) {
            return recipe.getBaseProcessTime();
        }
    }

    private static int energyPerTick(UniversalProcessorRecipe recipe) {
        try {
            return recipe.getEnergyPerTick();
        } catch (RuntimeException e) {
            return recipe.getBaseEnergyPerTick();
        }
    }

    private static guideme.document.block.LytBlock fissionFuel(RecipeHolder<FissionFuelRecipe> holder) {
        FissionFuelRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("fission_reactor", iconOf("fission_reactor_controller"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofItems(recipe.output().members())));
        if (recipe.power() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.fuel_power", recipe.power())));
        }
        if (recipe.heat() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.fuel_heat", recipe.heat())));
        }
        if (recipe.processTime() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclearcraft.depletion",
                    Component.translatable(
                            "gmrecipes.stat.ticks",
                            recipe.processTime(),
                            DECIMAL.format(recipe.processTime() / 20.0)))));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock boiling(RecipeHolder<BoilingRecipe> holder) {
        BoilingRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("fission_boiling", iconOf("fission_reactor_controller"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofFluids(recipe.output().members())));
        if (recipe.heatRequired() > 0) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.nuclearcraft.heat_required", recipe.heatRequired())));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock heatExchanger(RecipeHolder<HeatExchangerRecipe> holder) {
        HeatExchangerRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("heat_exchanger", iconOf("heat_exchanger_controller"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofFluids(recipe.output().members())));
        if (recipe.heat() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.heat_add", recipe.heat())));
        } else if (recipe.heat() < 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.heat_remove", -recipe.heat())));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock nuclearBlast(RecipeHolder<NuclearBlastRecipe> holder) {
        NuclearBlastRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("nuclear_blast", blastIcon());
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofItems(recipe.output().members()).withChance((float) recipe.chance())));
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock fusion(RecipeHolder<FusionRecipe> holder) {
        FusionRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("fusion_reactor", iconOf("fusion_reactor_core"));
        List<SlotContent> outputs = new ArrayList<>();
        for (FluidOutput output : recipe.outputs()) {
            outputs.add(SlotContent.ofFluids(output.members()));
        }
        applyBody(builder, List.of(SlotContent.of(recipe.inputA()), SlotContent.of(recipe.inputB())), outputs);
        if (recipe.energy() > 0) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.nuclearcraft.fusion_energy", scaled(recipe.energy()))));
        }
        if (recipe.optimalTemperature() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclearcraft.fusion_temperature", scaled(recipe.optimalTemperature()))));
        }
        if (recipe.processTime() > 0) {
            builder.addBottom(timeLine(recipe.processTime()));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock fusionCoolant(RecipeHolder<FusionCoolantRecipe> holder) {
        FusionCoolantRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("fusion_coolant", iconOf("fusion_reactor_core"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofFluids(recipe.output().members())));
        if (recipe.coolingRate() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.cooling", recipe.coolingRate())));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock turbine(RecipeHolder<TurbineRecipe> holder) {
        TurbineRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("turbine", iconOf("turbine_controller"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofFluids(recipe.output().members())));
        builder.addBottom(label(Component.translatable(
                "gmrecipes.nuclearcraft.power_modifier", Math.round(recipe.powerModifier() * 100.0))));
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock kugelblitz(RecipeHolder<KugelblitzRecipe> holder) {
        KugelblitzRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("kugelblitz_chamber", iconOf("chamber_terminal"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofItems(recipe.output().members())));
        if (recipe.getBaseTime() > 0) {
            builder.addBottom(timeLine(recipe.getBaseTime()));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock acceleratorCoolant(RecipeHolder<AcceleratorCoolantRecipe> holder) {
        AcceleratorCoolantRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("accelerator_coolant", iconOf("ring_accelerator_controller"));
        applyBody(
                builder,
                List.of(SlotContent.of(recipe.input())),
                List.of(SlotContent.ofFluids(recipe.output().members())));
        if (recipe.heatPerMb() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.heat_per_mb", recipe.heatPerMb())));
        }
        Long minimum = recipe.minimumTemperatureK();
        if (minimum != null && minimum > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.minimum_temperature", minimum)));
        }
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock targetChamber(RecipeHolder<TargetChamberRecipe> holder) {
        TargetChamberRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("target_chamber", iconOf("target_chamber_controller"));
        List<SlotContent> inputs = new ArrayList<>();
        for (SizedIngredient input : recipe.itemInputs()) {
            inputs.add(SlotContent.of(input));
        }
        for (SizedFluidIngredient input : recipe.fluidInputs()) {
            inputs.add(SlotContent.of(input));
        }
        List<SlotContent> outputs = new ArrayList<>();
        for (ItemOutput output : recipe.itemOutputs()) {
            outputs.add(SlotContent.ofItems(output.members()));
        }
        for (FluidOutput output : recipe.fluidOutputs()) {
            outputs.add(SlotContent.ofFluids(output.members()));
        }
        applyBody(builder, inputs, outputs);
        particleInputLines(builder, recipe.particleInput());
        particleOutputLine(builder, recipe.particleOutputs());
        particleStats(builder, recipe.crossSection(), recipe.releasedEnergyKeV());
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock decayChamber(RecipeHolder<DecayChamberRecipe> holder) {
        DecayChamberRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("decay_chamber", iconOf("decay_chamber_controller"));
        particleInputLines(builder, recipe.particleInput());
        particleOutputLine(builder, recipe.particleOutputs());
        particleStats(builder, recipe.crossSection(), recipe.releasedEnergyKeV());
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock collisionChamber(RecipeHolder<CollisionChamberRecipe> holder) {
        CollisionChamberRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("collision_chamber", iconOf("collision_chamber_controller"));
        for (ParticleIngredient input : recipe.particleInputs()) {
            particleInputLines(builder, input);
        }
        particleOutputLine(builder, recipe.particleOutputs());
        particleStats(builder, recipe.crossSection(), recipe.releasedEnergyKeV());
        return builder.build(holder);
    }

    private static guideme.document.block.LytBlock oreVein(RecipeHolder<OreVeinRecipe> holder) {
        OreVeinRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("nc_ore_veins", new ItemStack(Items.DIAMOND_PICKAXE).getItem());
        int total = 0;
        for (OreVeinRecipe.OreEntry ore : recipe.getOres()) {
            total += Math.max(0, ore.weight());
        }
        List<SlotContent> ores = new ArrayList<>();
        for (OreVeinRecipe.OreEntry ore : recipe.getOres()) {
            SlotContent content = SlotContent.of(ore.ingredient());
            if (total > 0 && recipe.getOres().size() > 1) {
                content = content.withChance((float) ore.weight() / total);
            }
            ores.add(content);
        }
        if (ores.stream().anyMatch(content -> !content.isEmpty())) {
            builder.customBody(LytIngredientGrid.wrapped(ores, 4));
        }
        builder.addTop(label(veinName(recipe)));
        if (recipe.getRarityModifier() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclearcraft.rarity", DECIMAL.format(recipe.getRarityModifier()))));
        }
        return builder.build(holder);
    }

    private static Component veinName(OreVeinRecipe recipe) {
        ResourceLocation id = recipe.getId();
        String path = id == null ? "" : id.getPath();
        String translated = Translations.resolve("nc.ore_vein." + path);
        return Component.literal(translated != null ? translated : path);
    }

    private static void particleInputLines(LytStandardRecipeBox.Builder builder, ParticleIngredient input) {
        builder.addBottom(label(Component.translatable("gmrecipes.nuclearcraft.particle_in", names(input.species()))));
        if (input.amount() > 1) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.nuclearcraft.particle_amount", scaled(input.amount()))));
        }
        builder.addBottom(label(energyRange(input)));
        if (input.minimumFocus() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclearcraft.particle_focus", TextUtils.numberFormat(input.minimumFocus()))));
        }
    }

    private static Component energyRange(ParticleIngredient input) {
        long min = input.minimumEnergyKeV();
        long max = input.maximumEnergyKeV();
        boolean unbounded = max >= Long.MAX_VALUE;
        if (unbounded && min <= 0) {
            return Component.translatable("gmrecipes.nuclearcraft.energy_any");
        }
        if (unbounded) {
            return Component.translatable("gmrecipes.nuclearcraft.energy_minimum", energy(min));
        }
        if (min == max) {
            return Component.translatable("gmrecipes.nuclearcraft.energy_exact", energy(min));
        }
        return Component.translatable("gmrecipes.nuclearcraft.energy_range", energy(min), energy(max));
    }

    private static String energy(long keV) {
        try {
            return TextUtils.formatParticleEnergy(keV);
        } catch (RuntimeException e) {
            return Long.toString(keV) + " keV";
        }
    }

    private static void particleOutputLine(LytStandardRecipeBox.Builder builder, List<ParticleStack> outputs) {
        List<String> parts = new ArrayList<>();
        for (ParticleStack stack : outputs) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String name = particleName(stack.particleId());
            parts.add(stack.amount() > 1 ? name + " x" + stack.amount() : name);
        }
        if (!parts.isEmpty()) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.nuclearcraft.particle_out", String.join(", ", parts))));
        }
    }

    private static void particleStats(LytStandardRecipeBox.Builder builder, double crossSection, long releasedKeV) {
        if (crossSection > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.nuclearcraft.cross_section", String.format(Locale.ROOT, "%.1f", crossSection * 100.0))));
        }
        if (releasedKeV > 0) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.nuclearcraft.released_energy", energy(releasedKeV))));
        }
    }

    private static String names(Set<ResourceLocation> species) {
        List<String> parts = new ArrayList<>();
        for (ResourceLocation id : species) {
            parts.add(particleName(id));
        }
        return String.join(" / ", parts);
    }

    private static String particleName(ResourceLocation id) {
        try {
            ParticleDefinition definition = Registers.PARTICLE_DEFINITION_REGISTRY.get(id);
            if (definition != null) {
                return Component.translatable(definition.translationKey()).getString();
            }
        } catch (RuntimeException e) {
            return id.getPath();
        }
        return id.getPath();
    }

    private static String scaled(double value) {
        try {
            return TextUtils.scaledFormat(value);
        } catch (RuntimeException e) {
            return DECIMAL.format(value);
        }
    }

    private static void applyBody(
            LytStandardRecipeBox.Builder builder, List<SlotContent> inputs, List<SlotContent> outputs) {
        boolean hasInputs = inputs.stream().anyMatch(content -> !content.isEmpty());
        boolean hasOutputs = outputs.stream().anyMatch(content -> !content.isEmpty());
        if (hasInputs && hasOutputs) {
            builder.input(LytIngredientGrid.wrapped(inputs, GRID_COLUMNS))
                    .output(LytIngredientGrid.wrapped(outputs, GRID_COLUMNS));
        } else if (hasInputs) {
            builder.customBody(LytIngredientGrid.wrapped(inputs, GRID_COLUMNS));
        } else if (hasOutputs) {
            builder.customBody(LytIngredientGrid.wrapped(outputs, GRID_COLUMNS));
        }
    }

    private static ItemLike blastIcon() {
        try {
            ModEntry entry = ModEntries.get("pu_239_bomb");
            if (entry != null && entry.hasBlock()) {
                return entry.block().get();
            }
        } catch (RuntimeException e) {
            return Items.TNT;
        }
        return Items.TNT;
    }

    private static ItemLike iconOf(String entryName) {
        try {
            ModEntry entry = ModEntries.get(entryName);
            if (entry != null && entry.hasItem()) {
                return entry.item().get();
            }
        } catch (RuntimeException e) {
            return Items.IRON_INGOT;
        }
        return Items.IRON_INGOT;
    }

    private static LytLabel timeLine(int ticks) {
        return label(Component.translatable(
                "gmrecipes.nuclearcraft.time",
                Component.translatable("gmrecipes.stat.ticks", ticks, DECIMAL.format(ticks / 20.0))));
    }

    private static LytStandardRecipeBox.Builder box(String name, @Nullable ItemLike icon) {
        ItemLike shown = icon == null ? Items.IRON_INGOT : icon;
        String translated = Translations.resolve("gmrecipes.recipe.nuclearcraft." + name);
        return LytStandardRecipeBox.builder()
                .icon(shown)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(shown).getHoverName().getString());
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }

    private record LytBlockHolder(List<SlotContent> inputs, List<SlotContent> outputs) {}
}
