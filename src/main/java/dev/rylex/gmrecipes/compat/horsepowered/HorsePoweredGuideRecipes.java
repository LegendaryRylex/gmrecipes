package dev.rylex.gmrecipes.compat.horsepowered;

import com.breakinblocks.horsepowered.blocks.ModBlocks;
import com.breakinblocks.horsepowered.config.HorsePowerConfig;
import com.breakinblocks.horsepowered.recipes.BottlingRecipe;
import com.breakinblocks.horsepowered.recipes.ChoppingRecipe;
import com.breakinblocks.horsepowered.recipes.CrushingRecipe;
import com.breakinblocks.horsepowered.recipes.DryingRackRecipe;
import com.breakinblocks.horsepowered.recipes.GrindstoneRecipe;
import com.breakinblocks.horsepowered.recipes.HPRecipes;
import com.breakinblocks.horsepowered.recipes.PressRecipe;
import com.breakinblocks.horsepowered.recipes.RecipeTier;
import com.breakinblocks.horsepowered.recipes.TrappingRecipe;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public final class HorsePoweredGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private HorsePoweredGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(HPRecipes.GRINDING_TYPE.get(), HorsePoweredGuideRecipes::grinding);
        registrar.add(HPRecipes.CHOPPING_TYPE.get(), HorsePoweredGuideRecipes::chopping);
        registrar.add(HPRecipes.PRESSING_TYPE.get(), HorsePoweredGuideRecipes::pressing);
        registrar.add(HPRecipes.BOTTLING_TYPE.get(), HorsePoweredGuideRecipes::bottling);
        registrar.add(HPRecipes.DRYING_TYPE.get(), HorsePoweredGuideRecipes::drying);
        registrar.add(HPRecipes.CRUSHING_TYPE.get(), HorsePoweredGuideRecipes::crushing);
        registrar.add(HPRecipes.TRAPPING_TYPE.get(), HorsePoweredGuideRecipes::trapping);
    }

    private static LytBlock grinding(RecipeHolder<GrindstoneRecipe> holder) {
        GrindstoneRecipe recipe = holder.value();
        RecipeTier tier = recipe.getTier();
        ItemLike icon = tier == RecipeTier.HAND_ONLY ? ModBlocks.HAND_GRINDSTONE.get() : ModBlocks.GRINDSTONE.get();
        List<SlotContent> outputs = new ArrayList<>();
        outputs.add(SlotContent.of(recipe.createResult()));
        ItemStack secondaryStack = recipe.createSecondary();
        if (!secondaryStack.isEmpty()) {
            SlotContent secondary = SlotContent.of(secondaryStack);
            int chance = recipe.getSecondaryChance();
            outputs.add(chance > 0 && chance < 100 ? secondary.withChance(chance / 100f) : secondary);
        }
        LytStandardRecipeBox.Builder builder = box("grinding", icon)
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getIngredient()))))
                .output(LytIngredientGrid.row(outputs));
        if (tier.allowsHorse() && recipe.getTime() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.horsepowered.time", recipe.getTime())));
        }
        if (tier.allowsHand()) {
            Integer turns = turns(recipe.getTime());
            if (turns != null) {
                builder.addBottom(label(Component.translatable("gmrecipes.horsepowered.turns", turns)));
            }
            hunger(builder, recipe.getHungerCost());
        }
        return builder.build(holder);
    }

    private static LytBlock chopping(RecipeHolder<ChoppingRecipe> holder) {
        ChoppingRecipe recipe = holder.value();
        RecipeTier tier = recipe.getTier();
        ItemLike icon = tier == RecipeTier.HAND_ONLY ? ModBlocks.CHOPPING_BLOCK.get() : ModBlocks.CHOPPER.get();
        LytStandardRecipeBox.Builder builder = box("chopping", icon)
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getIngredient()))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.createResult()))));
        if (tier.allowsHand()) {
            tool(builder, "gmrecipes.horsepowered.tool_axe", ItemTags.AXES);
        }
        if (tier.allowsHorse() && recipe.getTime() > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.horsepowered.chops", recipe.getTime())));
        }
        if (tier.allowsHand()) {
            Integer multiplier = multiplier(true);
            if (multiplier != null && recipe.getTime() > 0) {
                builder.addBottom(label(
                        Component.translatable("gmrecipes.horsepowered.manual_chops", recipe.getTime() * multiplier)));
            }
            hunger(builder, recipe.getHungerCost());
        }
        return builder.build(holder);
    }

    private static LytBlock pressing(RecipeHolder<PressRecipe> holder) {
        PressRecipe recipe = holder.value();
        SlotContent output = recipe.hasFluidOutput()
                ? SlotContent.of(recipe.getFluidResult())
                : SlotContent.of(recipe.createResult());
        return box("pressing", ModBlocks.PRESS.get())
                .input(LytIngredientGrid.row(
                        List.of(SlotContent.of(recipe.getIngredient()).withCount(recipe.getInputCount()))))
                .output(LytIngredientGrid.row(List.of(output)))
                .build(holder);
    }

    private static LytBlock bottling(RecipeHolder<BottlingRecipe> holder) {
        BottlingRecipe recipe = holder.value();
        return box("bottling", ModBlocks.PRESS.get())
                .input(LytIngredientGrid.row(
                        List.of(SlotContent.of(recipe.getContainer()), SlotContent.of(recipe.getFluid()))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.createResult()))))
                .build(holder);
    }

    private static LytBlock drying(RecipeHolder<DryingRackRecipe> holder) {
        DryingRackRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("drying", ModBlocks.DRYING_RACK.get())
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getIngredient()))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.createResult()))));
        if (recipe.getTime() > 0) {
            builder.addBottom(label(Component.translatable(
                    "gmrecipes.horsepowered.drying_time",
                    Component.translatable(
                            "gmrecipes.stat.ticks", recipe.getTime(), DECIMAL.format(recipe.getTime() / 20.0)))));
        }
        return builder.build(holder);
    }

    private static LytBlock crushing(RecipeHolder<CrushingRecipe> holder) {
        CrushingRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("crushing", ModBlocks.GRANITE_ANVIL.get())
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getIngredient()))))
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.createResult()))));
        tool(builder, "gmrecipes.horsepowered.tool_pickaxe", ItemTags.PICKAXES);
        Integer multiplier = multiplier(false);
        if (multiplier != null && recipe.getTime() > 0) {
            builder.addBottom(
                    label(Component.translatable("gmrecipes.horsepowered.strikes", recipe.getTime() * multiplier)));
        }
        hunger(builder, recipe.getHungerCost());
        return builder.build(holder);
    }

    private static LytBlock trapping(RecipeHolder<TrappingRecipe> holder) {
        TrappingRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder = box("trapping", ModBlocks.ANIMAL_TRAP.get())
                .input(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getBait()))));
        ItemStack display = displayIcon(recipe);
        if (!display.isEmpty()) {
            builder.output(LytIngredientGrid.row(List.of(SlotContent.of(display))));
        }
        Component name = displayName(recipe);
        if (name != null) {
            builder.addTop(label(name));
        }
        LytHBox trap = new LytHBox();
        trap.setGap(4);
        trap.setAlignItems(AlignItems.CENTER);
        trap.append(label(Component.translatable("gmrecipes.horsepowered.trap_block")));
        trap.append(LytIngredientGrid.row(List.of(SlotContent.of(new ItemStack(ModBlocks.ANIMAL_TRAP.get())))));
        builder.addBottom(trap);
        builder.addBottom(
                label(Component.translatable("gmrecipes.horsepowered.trap_time", Math.max(1, recipe.getTime() / 20))));
        builder.addBottom(label(Component.translatable("gmrecipes.horsepowered.trap_chance")));
        builder.addBottom(label(
                recipe.isBaitConsumed()
                        ? Component.translatable(
                                "gmrecipes.horsepowered.bait_consumed_chance",
                                DECIMAL.format(recipe.getBaitConsumeChance()))
                        : Component.translatable("gmrecipes.horsepowered.bait_consumed_none")));
        recipe.getBiome()
                .ifPresent(biome -> builder.addBottom(label(Component.translatable(
                        "gmrecipes.horsepowered.biome", name("biome", biome.location(), true)))));
        if (!recipe.getDimensions().isEmpty()) {
            List<String> names = new ArrayList<>();
            recipe.getDimensions().forEach(key -> names.add(name("dimension", key.identifier(), false)));
            builder.addBottom(
                    label(Component.translatable("gmrecipes.horsepowered.dimensions", String.join(", ", names))));
        }
        if (recipe.isWaterlogged()) {
            builder.addBottom(label(Component.translatable("gmrecipes.horsepowered.waterlogged")));
        }
        return builder.build(holder);
    }

    private static void tool(LytStandardRecipeBox.Builder builder, String key, TagKey<Item> tag) {
        Ingredient ingredient =
                BuiltInRegistries.ITEM.get(tag).map(Ingredient::of).orElse(null);
        if (ingredient == null) {
            return;
        }
        SlotContent slot = SlotContent.of(ingredient);
        if (slot.isEmpty()) {
            return;
        }
        LytHBox row = new LytHBox();
        row.setGap(4);
        row.setAlignItems(AlignItems.CENTER);
        row.append(label(Component.translatable(key)));
        row.append(LytIngredientGrid.row(List.of(slot)));
        builder.addBottom(row);
    }

    private static ItemStack displayIcon(TrappingRecipe recipe) {
        try {
            return recipe.getDisplayIcon();
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    @Nullable
    private static Component displayName(TrappingRecipe recipe) {
        try {
            return recipe.getDisplayName();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String name(String prefix, Identifier id, boolean trimIs) {
        String resolved = Translations.resolve(prefix + "." + id.getNamespace() + "." + id.getPath());
        if (resolved != null) {
            return resolved;
        }
        String path = id.getPath();
        if (trimIs && path.startsWith("is_")) {
            path = path.substring(3);
        }
        path = path.replace('_', ' ');
        return path.isEmpty() ? path : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    private static void hunger(LytStandardRecipeBox.Builder builder, float cost) {
        if (cost > 0) {
            builder.addBottom(label(
                    Component.translatable("gmrecipes.horsepowered.hunger", String.format(Locale.ROOT, "%.2f", cost))));
        }
    }

    @Nullable
    private static Integer turns(int time) {
        try {
            int perTurn = HorsePowerConfig.pointsPerRotation.get();
            return perTurn <= 0 ? null : Math.max(1, (time + perTurn - 1) / perTurn);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    private static Integer multiplier(boolean chopping) {
        try {
            return chopping ? HorsePowerConfig.choppingMultiplier.get() : HorsePowerConfig.crushingMultiplier.get();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.horsepowered." + name);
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
