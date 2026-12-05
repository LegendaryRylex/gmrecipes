package dev.rylex.gmrecipes.compat.replication;

import com.buuz135.replication.api.IMatterType;
import com.buuz135.replication.calculation.MatterValue;
import com.buuz135.replication.recipe.MatterValueRecipe;
import dev.rylex.gmrecipes.guide.LytCanvas;
import dev.rylex.gmrecipes.guide.LytIngredientGrid;
import dev.rylex.gmrecipes.guide.LytLabel;
import dev.rylex.gmrecipes.guide.LytSpriteSlot;
import dev.rylex.gmrecipes.guide.MappingRegistrar;
import dev.rylex.gmrecipes.guide.RecipeBoxStyle;
import dev.rylex.gmrecipes.guide.SlotContent;
import dev.rylex.gmrecipes.guide.SpriteContent;
import dev.rylex.gmrecipes.guide.Translations;
import guideme.document.LytSize;
import guideme.document.block.AlignItems;
import guideme.document.block.LytBlock;
import guideme.document.block.LytGuiSprite;
import guideme.document.block.LytHBox;
import guideme.document.block.LytVBox;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.render.GuiAssets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

public final class ReplicationGuideRecipes {

    private static final ResourceLocation MATTER_SPRITE =
            ResourceLocation.fromNamespaceAndPath("replication", "block/matter");
    private static final DecimalFormat DECIMAL =
            new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final int GAP = 3;
    private static final int WHITE = 0xFFFFFF;

    private ReplicationGuideRecipes() {}

    public static void collect(MappingRegistrar registrar) {
        registrar.add("replication:matter_value", ReplicationGuideRecipes::matterValue);
    }

    private static LytBlock matterValue(RecipeHolder<MatterValueRecipe> holder) {
        MatterValueRecipe recipe = holder.value();
        LytVBox column = new LytVBox();
        column.setGap(GAP);
        if (recipe.matter != null) {
            for (MatterValue value : recipe.matter) {
                if (value == null || value.getMatter() == null) {
                    continue;
                }
                column.append(row(value));
            }
        }
        LytHBox body = new LytHBox();
        body.setGap(GAP);
        body.setAlignItems(AlignItems.CENTER);
        body.append(LytIngredientGrid.row(List.of(SlotContent.of(recipe.input))));
        body.append(new LytGuiSprite(GuiAssets.ARROW, new LytSize(LytCanvas.ARROW_WIDTH, LytCanvas.ARROW_HEIGHT)));
        body.append(column);
        return box("matter_value", icon("identification_chamber"))
                .customBody(body)
                .build(holder);
    }

    private static LytBlock row(MatterValue value) {
        IMatterType type = value.getMatter();
        String name = type.getName() == null ? "" : type.getName().toLowerCase(Locale.ROOT);
        Component typeName = Component.translatable("replication.matter_type." + name);
        LytHBox row = new LytHBox();
        row.setGap(GAP);
        row.setAlignItems(AlignItems.CENTER);
        row.append(new LytSpriteSlot(List.of(new SpriteContent(MATTER_SPRITE, tint(type), 0, List.of(typeName)))));
        row.append(label(
                Component.translatable("gmrecipes.replication.matter", typeName, DECIMAL.format(value.getAmount()))));
        return row;
    }

    private static int tint(IMatterType type) {
        try {
            float[] color = type.getColor().get();
            if (color == null || color.length < 3) {
                return WHITE;
            }
            return (channel(color[0]) << 16) | (channel(color[1]) << 8) | channel(color[2]);
        } catch (RuntimeException e) {
            return WHITE;
        }
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0F)));
    }

    private static ItemLike icon(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("replication", path));
    }

    private static LytStandardRecipeBox.Builder box(String name, ItemLike icon) {
        String translated = Translations.resolve("gmrecipes.recipe.replication." + name);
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
