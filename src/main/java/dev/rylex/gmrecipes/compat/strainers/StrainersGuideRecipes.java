package dev.rylex.gmrecipes.compat.strainers;

import com.benbenlaw.core.recipe.ChanceResult;
import com.benbenlaw.strainers.block.ModBlocks;
import com.benbenlaw.strainers.recipe.MeshChanceResult;
import com.benbenlaw.strainers.recipe.ModRecipes;
import com.benbenlaw.strainers.recipe.StrainerRecipe;
import com.benbenlaw.strainers.util.StrainersIngredientDurations;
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
import guideme.render.GuiAssets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class StrainersGuideRecipes {

    private static final int GAP = 4;
    private static final int OUTPUT_COLUMNS = 6;

    private StrainersGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(ModRecipes.STRAINER_TYPE.get(), StrainersGuideRecipes::strainer);
    }

    private static LytBlock strainer(RecipeHolder<StrainerRecipe> holder) {
        StrainerRecipe recipe = holder.value();
        ItemLike icon = ModBlocks.WOODEN_STRAINER.get();

        LytVBox body = new LytVBox();
        body.setGap(GAP);

        LytHBox header = new LytHBox();
        header.setGap(GAP);
        header.setAlignItems(AlignItems.CENTER);
        header.append(LytIngredientGrid.row(List.of(aboveBlock(recipe.aboveBlock()), SlotContent.of(recipe.input()))));
        int duration = duration(recipe.input());
        if (duration > 0) {
            header.append(label(Component.translatable("gmrecipes.strainers.duration", duration)));
        }
        body.append(header);

        for (MeshChanceResult result : recipe.getRollResults()) {
            if (result == MeshChanceResult.EMPTY) {
                continue;
            }
            ChanceResult chance = result.chanceResult();
            List<SlotContent> outputs = new ArrayList<>();
            outputs.add(SlotContent.of(chance.stack()).withChance(chance.chance()));
            LytHBox row = new LytHBox();
            row.setGap(GAP);
            row.setAlignItems(AlignItems.CENTER);
            Ingredient mesh = result.mesh();
            if (!mesh.isEmpty()) {
                row.append(LytIngredientGrid.row(List.of(SlotContent.of(mesh))));
            }
            row.append(arrow());
            row.append(LytIngredientGrid.wrapped(outputs, OUTPUT_COLUMNS));
            body.append(row);
        }

        String translated = Translations.resolve("gmrecipes.recipe.strainers.strainer");
        return LytStandardRecipeBox.builder()
                .icon(icon)
                .title(
                        translated != null
                                ? translated
                                : new ItemStack(icon).getHoverName().getString())
                .customBody(body)
                .build(holder);
    }

    private static SlotContent aboveBlock(BlockState state) {
        Fluid fluid = state.getFluidState().getType();
        if (fluid != Fluids.EMPTY) {
            return SlotContent.of(new FluidStack(fluid, 1000));
        }
        return SlotContent.of(new ItemStack(state.getBlock()));
    }

    private static int duration(Ingredient input) {
        try {
            ItemStack[] items = input.getItems();
            return items.length == 0 ? 0 : StrainersIngredientDurations.getDuration(items[0]);
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private static LytGuiSprite arrow() {
        return new LytGuiSprite(GuiAssets.ARROW, new LytSize(LytCanvas.ARROW_WIDTH, LytCanvas.ARROW_HEIGHT));
    }

    private static LytLabel label(Component text) {
        return new LytLabel(text.getString(), RecipeBoxStyle.TEXT);
    }
}
