package dev.rylex.gmrecipes.compat.strainers;

import com.benbenlaw.core.recipe.ChanceResult;
import com.benbenlaw.strainers.block.StrainersBlocks;
import com.benbenlaw.strainers.config.StrainersConfig;
import com.benbenlaw.strainers.recipe.StrainerRecipe;
import com.benbenlaw.strainers.recipe.StrainersRecipes;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public final class StrainersGuideRecipes {

    private static final int MAX_TIER = 12;

    private StrainersGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(StrainersRecipes.STRAINER_TYPE.get(), StrainersGuideRecipes::strainer);
    }

    private static LytBlock strainer(RecipeHolder<StrainerRecipe> holder) {
        StrainerRecipe recipe = holder.value();
        ItemLike icon = StrainersBlocks.STRAINER.get();

        List<SlotContent> inputs = new ArrayList<>();
        SizedIngredient input = recipe.input();
        if (recipe.fluid().isPresent()) {
            inputs.add(SlotContent.of(recipe.fluid().get()));
        }
        inputs.add(SlotContent.of(input));
        inputs.add(mesh(recipe.minMeshTier()));

        ChanceResult result = recipe.result();
        SlotContent output = SlotContent.of(result.template());
        if (result.chance() < 1f) {
            output = output.withChance(result.chance());
        }

        LytStandardRecipeBox.Builder builder = LytStandardRecipeBox.builder()
                .icon(icon)
                .title(title(icon))
                .input(LytIngredientGrid.row(inputs))
                .output(LytIngredientGrid.row(List.of(output)));
        builder.addBottom(label(Component.translatable("gmrecipes.strainers.min_mesh_tier", recipe.minMeshTier())));
        int extra = Math.round(recipe.additionalChancePerTier() * 100f);
        if (extra > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.strainers.per_tier", extra)));
        }
        if (recipe.fluid().isPresent()) {
            builder.addBottom(label(fluidLine(recipe.fluid().get())));
        }
        return builder.build(holder);
    }

    private static Component fluidLine(SizedFluidIngredient fluid) {
        boolean consumed;
        try {
            consumed = StrainersConfig.STRAINERS_CONSUME_FLUID.get();
        } catch (RuntimeException e) {
            consumed = true;
        }
        return Component.translatable(
                consumed ? "gmrecipes.strainers.fluid_consumed" : "gmrecipes.strainers.fluid_kept", fluid.amount());
    }

    private static SlotContent mesh(int tier) {
        int clamped = Math.max(1, Math.min(MAX_TIER, tier));
        TagKey<Item> tag = TagKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath("strainers", "tier_" + clamped + "_meshes"));
        List<ItemStack> meshes = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(item -> meshes.add(new ItemStack(item.value())));
        return meshes.isEmpty() ? SlotContent.empty() : SlotContent.ofItems(meshes);
    }

    private static String title(ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.strainers.strainer");
        return translated != null
                ? translated
                : new ItemStack(icon).getHoverName().getString();
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }
}
