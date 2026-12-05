package dev.rylex.gmrecipes.compat.excessive_utilities;

import com.mojang.datafixers.util.Either;
import dev.aaronhowser.mods.excessive_utilities.recipe.base.BlockStateIngredient;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.CrusherRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.EnchanterRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.QedRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.ResonatorRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.WorldInteractionFluidRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.WorldInteractionItemRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.generator_fuel.GeneratorFuelRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.generator_fuel.ItemAndFluidFuelRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.generator_fuel.MagmaticFuelRecipe;
import dev.aaronhowser.mods.excessive_utilities.recipe.machine.generator_fuel.SingleItemFuelRecipe;
import dev.aaronhowser.mods.excessive_utilities.registry.ModBlocks;
import dev.aaronhowser.mods.excessive_utilities.registry.ModItems;
import dev.aaronhowser.mods.excessive_utilities.registry.ModRecipeTypes;
import dev.rylex.gmrecipes.guide.LytCanvas;
import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.LytSize;
import guideme.document.block.AlignItems;
import guideme.document.block.LytBlock;
import guideme.document.block.LytGuiSprite;
import guideme.document.block.LytHBox;
import guideme.document.block.LytVBox;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.internal.util.Platform;
import guideme.render.GuiAssets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public final class ExcessiveUtilitiesGuideRecipes {

    private static final DecimalFormat DECIMAL =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final NumberFormat INTEGER = NumberFormat.getIntegerInstance(Locale.ENGLISH);

    private static final int GAP = 6;

    private ExcessiveUtilitiesGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipeTypes.INSTANCE.getCRUSHER().get(), ExcessiveUtilitiesGuideRecipes::crusher);
        registrar.add(ModRecipeTypes.INSTANCE.getENCHANTER().get(), ExcessiveUtilitiesGuideRecipes::enchanter);
        registrar.add(ModRecipeTypes.INSTANCE.getQED().get(), ExcessiveUtilitiesGuideRecipes::qed);
        registrar.add(ModRecipeTypes.INSTANCE.getRESONATOR().get(), ExcessiveUtilitiesGuideRecipes::resonator);
        registrar.add(
                ModRecipeTypes.INSTANCE.getSINGLE_ITEM_FUEL().get(), ExcessiveUtilitiesGuideRecipes::singleItemFuel);
        registrar.add(
                ModRecipeTypes.INSTANCE.getITEM_AND_FLUID_FUEL().get(),
                ExcessiveUtilitiesGuideRecipes::itemAndFluidFuel);
        registrar.add(
                ModRecipeTypes.INSTANCE.getSINGLE_FLUID_FUEL().get(), ExcessiveUtilitiesGuideRecipes::magmaticFuel);
        registrar.add(
                ModRecipeTypes.INSTANCE.getWORLD_INTERACTION_ITEM().get(), ExcessiveUtilitiesGuideRecipes::worldItem);
        registrar.add(
                ModRecipeTypes.INSTANCE.getWORLD_INTERACTION_FLUID().get(), ExcessiveUtilitiesGuideRecipes::worldFluid);
    }

    private static LytBlock crusher(RecipeHolder<CrusherRecipe> holder) {
        CrusherRecipe recipe = holder.value();
        List<SlotContent> outputs = new ArrayList<>();
        outputs.add(SlotContent.of(recipe.getPrimaryOutput()));
        if (recipe.getSecondaryChance() > 0.0F) {
            outputs.add(SlotContent.of(recipe.getSecondaryOutput()).withChance(recipe.getSecondaryChance() / 100.0F));
        }
        LytStandardRecipeBox.Builder builder =
                box("crusher", ModBlocks.INSTANCE.getCRUSHER().get());
        SlotContent input = SlotContent.of(recipe.getIngredient());
        if (!input.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(input)));
        }
        builder.output(LytIngredientGrid.row(outputs));
        builder.addBottom(stat("gmrecipes.excessive_utilities.fe_per_tick", number(recipe.getFePerTick())));
        builder.addBottom(ticks(recipe.getTicks()));
        return builder.build(holder);
    }

    private static LytBlock enchanter(RecipeHolder<EnchanterRecipe> holder) {
        EnchanterRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder =
                box("enchanter", ModBlocks.INSTANCE.getENCHANTER().get());
        List<SlotContent> inputs = new ArrayList<>();
        inputs.add(SlotContent.of(recipe.getLeftIngredient()));
        inputs.add(SlotContent.of(recipe.getRightIngredient()));
        builder.input(LytIngredientGrid.row(inputs));
        builder.output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getOutput()))));
        LytHBox power = new LytHBox();
        power.setGap(GAP);
        power.setAlignItems(AlignItems.CENTER);
        power.append(
                stat("gmrecipes.excessive_utilities.enchanting_power", DECIMAL.format(recipe.getEnchantingPower())));
        power.append(LytIngredientGrid.row(List.of(SlotContent.of(new ItemStack(Items.BOOKSHELF)))));
        builder.addBottom(power);
        builder.addBottom(stat("gmrecipes.excessive_utilities.fe_per_tick", number(recipe.getFePerTick())));
        builder.addBottom(ticks(recipe.getTicks()));
        return builder.build(holder);
    }

    private static LytBlock qed(RecipeHolder<QedRecipe> holder) {
        QedRecipe recipe = holder.value();
        LytIngredientGrid grid = new LytIngredientGrid(3, 3);
        ShapedRecipePattern pattern = recipe.getPattern();
        List<Ingredient> ingredients = pattern.ingredients();
        int width = pattern.width();
        int height = pattern.height();
        int xOffset = (3 - width) / 2;
        int yOffset = (3 - height) / 2;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;
                if (index >= ingredients.size() || x + xOffset > 2 || y + yOffset > 2) {
                    continue;
                }
                Ingredient ingredient = ingredients.get(index);
                if (!ingredient.isEmpty()) {
                    grid.setIngredient(x + xOffset, y + yOffset, ingredient);
                }
            }
        }
        return box("qed", ModBlocks.INSTANCE.getQED().get())
                .input(grid)
                .output(LytIngredientGrid.row(List.of(SlotContent.of(recipe.getResult()))))
                .addBottom(ticks(recipe.getCrystalTicks()))
                .build(holder);
    }

    private static LytBlock resonator(RecipeHolder<ResonatorRecipe> holder) {
        ResonatorRecipe recipe = holder.value();
        LytStandardRecipeBox.Builder builder =
                box("resonator", ModBlocks.INSTANCE.getRESONATOR().get());
        SlotContent input = firstIngredient(recipe);
        if (!input.isEmpty()) {
            builder.input(LytIngredientGrid.row(List.of(input)));
        }
        SlotContent output = SlotContent.of(resultOf(recipe));
        if (!output.isEmpty()) {
            builder.output(LytIngredientGrid.row(List.of(output)));
        }
        builder.addBottom(stat("gmrecipes.excessive_utilities.gp", DECIMAL.format(recipe.getGpCost())));
        return builder.build(holder);
    }

    private static LytBlock singleItemFuel(RecipeHolder<SingleItemFuelRecipe> holder) {
        SingleItemFuelRecipe recipe = holder.value();
        Block generator = recipe.getGeneratorType().getDeferredBlock().get();
        return fuel(holder, generator, LytIngredientGrid.row(List.of(SlotContent.of(recipe.getIngredient()))), recipe);
    }

    private static LytBlock itemAndFluidFuel(RecipeHolder<ItemAndFluidFuelRecipe> holder) {
        ItemAndFluidFuelRecipe recipe = holder.value();
        Block generator = recipe.getGeneratorType().getDeferredBlock().get();
        List<SlotContent> inputs = new ArrayList<>();
        inputs.add(SlotContent.of(recipe.getItemIngredient()));
        inputs.add(SlotContent.of(recipe.getFluidIngredient()));
        return fuel(holder, generator, LytIngredientGrid.row(inputs), recipe);
    }

    private static LytBlock magmaticFuel(RecipeHolder<MagmaticFuelRecipe> holder) {
        MagmaticFuelRecipe recipe = holder.value();
        return fuel(
                holder,
                ModBlocks.INSTANCE.getMAGMATIC_GENERATOR().get(),
                LytIngredientGrid.row(List.of(SlotContent.of(recipe.getFluidIngredient()))),
                recipe);
    }

    private static LytBlock fuel(
            RecipeHolder<? extends GeneratorFuelRecipe<?>> holder,
            Block generator,
            LytBlock body,
            GeneratorFuelRecipe<?> recipe) {
        return LytStandardRecipeBox.builder()
                .icon(generator)
                .title(new ItemStack(generator).getHoverName().getString())
                .customBody(body)
                .addBottom(stat("gmrecipes.excessive_utilities.fe_per_tick", number(recipe.getFePerTick())))
                .addBottom(ticks(recipe.getDuration()))
                .addBottom(stat(
                        "gmrecipes.excessive_utilities.fe_total",
                        number((long) recipe.getFePerTick() * recipe.getDuration())))
                .build(holder);
    }

    private static LytBlock worldItem(RecipeHolder<WorldInteractionItemRecipe> holder) {
        WorldInteractionItemRecipe recipe = holder.value();
        return world(
                holder,
                recipe.getOptionalRequiredOnBlock().orElse(null),
                recipe.getRequiredAdjacentBlocks(),
                recipe.getOptionalRequiredBlockBehind().orElse(null),
                SlotContent.of(recipe.getOutput()));
    }

    private static LytBlock worldFluid(RecipeHolder<WorldInteractionFluidRecipe> holder) {
        WorldInteractionFluidRecipe recipe = holder.value();
        return world(
                holder,
                recipe.getOptionalRequiredOnBlock().orElse(null),
                recipe.getRequiredAdjacentBlocks(),
                recipe.getOptionalRequiredBlockBehind().orElse(null),
                SlotContent.of(recipe.getOutput()));
    }

    private static LytBlock world(
            RecipeHolder<?> holder,
            @Nullable BlockStateIngredient on,
            List<BlockStateIngredient> adjacent,
            @Nullable BlockStateIngredient behind,
            SlotContent output) {
        LytVBox conditions = new LytVBox();
        conditions.setGap(2);
        if (on != null) {
            conditions.append(slotsBeside("gmrecipes.excessive_utilities.on", List.of(blocks(on))));
        }
        if (!adjacent.isEmpty()) {
            List<SlotContent> slots = new ArrayList<>();
            for (BlockStateIngredient ingredient : adjacent) {
                slots.add(blocks(ingredient));
            }
            conditions.append(slotsBeside("gmrecipes.excessive_utilities.adjacent", slots));
        }
        if (behind != null) {
            conditions.append(slotsBeside("gmrecipes.excessive_utilities.behind", List.of(blocks(behind))));
        }
        LytHBox body = new LytHBox();
        body.setGap(GAP);
        body.setAlignItems(AlignItems.CENTER);
        body.append(conditions);
        body.append(new LytGuiSprite(GuiAssets.ARROW, new LytSize(LytCanvas.ARROW_WIDTH, LytCanvas.ARROW_HEIGHT)));
        body.append(LytIngredientGrid.row(List.of(output)));
        return box(
                        holder.value() instanceof WorldInteractionFluidRecipe
                                ? "world_interaction_fluid"
                                : "world_interaction_item",
                        ModItems.INSTANCE.getWORLD_INTERACTION_UPGRADE().get())
                .customBody(body)
                .build(holder);
    }

    private static SlotContent blocks(BlockStateIngredient ingredient) {
        Either<Block, net.minecraft.tags.TagKey<Block>> either = ingredient.getBlockEither();
        List<ItemStack> stacks = new ArrayList<>();
        if (either.left().isPresent()) {
            addBlock(stacks, either.left().get());
        } else if (either.right().isPresent()) {
            for (Holder<Block> holder :
                    BuiltInRegistries.BLOCK.getTagOrEmpty(either.right().get())) {
                addBlock(stacks, holder.value());
            }
        }
        return stacks.isEmpty() ? SlotContent.empty() : SlotContent.ofItems(stacks);
    }

    private static void addBlock(List<ItemStack> stacks, Block block) {
        Item item = block.asItem();
        if (item == Items.AIR) {
            Fluid fluid = block.defaultBlockState().getFluidState().getType();
            if (fluid == Fluids.EMPTY) {
                return;
            }
            item = fluid.getBucket();
        }
        if (item != Items.AIR) {
            stacks.add(new ItemStack(item));
        }
    }

    private static LytBlock slotsBeside(String key, List<SlotContent> slots) {
        LytHBox row = new LytHBox();
        row.setGap(GAP);
        row.setAlignItems(AlignItems.CENTER);
        row.append(label(Component.translatable(key)));
        row.append(LytIngredientGrid.row(slots));
        return row;
    }

    private static SlotContent firstIngredient(net.minecraft.world.item.crafting.Recipe<?> recipe) {
        List<Ingredient> ingredients = recipe.getIngredients();
        return ingredients.isEmpty() ? SlotContent.empty() : SlotContent.of(ingredients.get(0));
    }

    private static ItemStack resultOf(net.minecraft.world.item.crafting.Recipe<?> recipe) {
        try {
            RegistryAccess access = Platform.getClientRegistryAccess();
            return access == null ? ItemStack.EMPTY : recipe.getResultItem(access);
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    private static String number(long value) {
        return INTEGER.format(value);
    }

    private static LytLabel stat(String key, String value) {
        return label(Component.translatable(key, value));
    }

    private static LytLabel ticks(int ticks) {
        return label(
                Component.translatable("gmrecipes.stat.ticks", INTEGER.format(ticks), DECIMAL.format(ticks / 20.0)));
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.excessive_utilities." + name);
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString());
    }
}
