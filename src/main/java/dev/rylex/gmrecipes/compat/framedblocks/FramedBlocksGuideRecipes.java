package dev.rylex.gmrecipes.compat.framedblocks;

import dev.rylex.gmrecipes.guide.LytCanvas;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.block.recipes.LytStandardRecipeBox;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipe;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipeAdditive;
import java.math.BigInteger;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public final class FramedBlocksGuideRecipes {

    private static final int INPUT_X = 19;
    private static final int INPUT_Y = 1;
    private static final int ADDITIVE_Y = 24;
    private static final int ADDITIVE_PITCH = 18;
    private static final int ARROW_X = 56;
    private static final int ARROW_Y = 12;
    private static final int OUTPUT_X = 97;
    private static final int OUTPUT_Y = 13;

    private FramedBlocksGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add(FBContent.RECIPE_TYPE_FRAMING_SAW_RECIPE.get(), FramedBlocksGuideRecipes::frame);
    }

    private static LytStandardRecipeBox frame(RecipeHolder<FramingSawRecipe> holder) {
        FramingSawRecipe recipe = holder.value();
        int material = recipe.getMaterialAmount();
        long lcm = lcm(FramingSawRecipe.CUBE_MATERIAL_VALUE, material);
        ItemStack result = recipe.getResultStack();
        int outputCount = material <= 0 ? result.getCount() : (int) (lcm / material * result.getCount());
        int multiplier = material <= 0 ? 1 : (int) (lcm / material);
        int inputCount = (int) (lcm / FramingSawRecipe.CUBE_MATERIAL_VALUE);

        ItemLike cube = FBContent.BLOCK_FRAMED_CUBE.value();
        LytCanvas canvas = new LytCanvas();
        canvas.slot(INPUT_X, INPUT_Y, SlotContent.of(new ItemStack(cube, Math.max(inputCount, 1))));
        List<FramingSawRecipeAdditive> additives = recipe.getAdditives();
        for (int i = 0; i < additives.size(); i++) {
            FramingSawRecipeAdditive additive = additives.get(i);
            canvas.slot(
                    1 + i * ADDITIVE_PITCH,
                    ADDITIVE_Y,
                    SlotContent.of(additive.ingredient()).withCount(additive.count() * multiplier));
        }
        canvas.arrow(ARROW_X, ARROW_Y);
        canvas.slot(OUTPUT_X, OUTPUT_Y, SlotContent.of(result.copyWithCount(Math.max(outputCount, 1))));

        LytStandardRecipeBox.Builder builder = box("frame", FBContent.BLOCK_FRAMING_SAW.value());
        builder.customBody(canvas);
        if (material > 0) {
            builder.addBottom(label(Component.translatable("gmrecipes.framedblocks.material", material)));
        }
        return builder.build(holder);
    }

    private static long lcm(int a, int b) {
        if (a <= 0 || b <= 0) {
            return Math.max(a, 1);
        }
        BigInteger x = BigInteger.valueOf(a);
        BigInteger y = BigInteger.valueOf(b);
        return x.multiply(y).divide(x.gcd(y)).longValue();
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.framedblocks." + name);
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
