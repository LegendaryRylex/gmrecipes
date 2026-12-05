package dev.rylex.gmrecipes.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.rylex.gmrecipes.GmRecipes;
import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.document.interaction.ItemTooltip;
import guideme.document.interaction.TextTooltip;
import guideme.layout.LayoutContext;
import guideme.render.RenderContext;
import guideme.siteexport.ResourceExporter;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class LytJeiRecipe extends LytBlock implements InteractiveElement {

    private static final long TICK_MILLIS = 50;

    private final IJeiRuntime runtime;

    private final IRecipeLayoutDrawable<?> layout;

    private final JeiInsets padding;

    private final float scale;

    private long lastTick;

    LytJeiRecipe(IJeiRuntime runtime, IRecipeLayoutDrawable<?> layout, JeiInsets padding, float scale) {
        this.runtime = runtime;
        this.layout = layout;
        this.padding = padding;
        this.scale = scale;
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
        Rect2i border = layout.getRectWithBorder();
        int width = padding.left() + border.getWidth() + padding.right();
        int height = padding.top() + border.getHeight() + padding.bottom();
        return new LytRect(x, y, (int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
    }

    @Override
    protected void onLayoutMoved(int deltaX, int deltaY) {}

    @Override
    public void renderBatch(RenderContext context, MultiBufferSource buffers) {}

    @Override
    public void render(RenderContext context) {
        if (!JeiRecipeView.isCurrent(runtime)) {
            return;
        }
        Rect2i inner = layout.getRect();
        Rect2i border = layout.getRectWithBorder();
        layout.setPosition(padding.left() + inner.getX() - border.getX(), padding.top() + inner.getY() - border.getY());
        long now = System.currentTimeMillis() / TICK_MILLIS;
        if (now != lastTick) {
            lastTick = now;
            layout.tick();
        }
        PoseStack pose = context.guiGraphics().pose();
        pose.pushPose();
        pose.translate(getBounds().x(), getBounds().y(), 0);
        pose.scale(scale, scale, 1);
        try {
            layout.drawRecipe(context.guiGraphics(), -1, -1);
        } catch (RuntimeException | LinkageError e) {
            GmRecipes.LOGGER.debug("JEI drawing failed", e);
        } finally {
            pose.popPose();
        }
    }

    @Override
    public Optional<GuideTooltip> getTooltip(float x, float y) {
        if (!JeiRecipeView.isCurrent(runtime)) {
            return Optional.empty();
        }
        try {
            return layout.getRecipeSlotUnderMouse(
                            (x - getBounds().x()) / scale, (y - getBounds().y()) / scale)
                    .map(LytJeiRecipe::tooltipOf);
        } catch (RuntimeException | LinkageError e) {
            return Optional.empty();
        }
    }

    private static GuideTooltip tooltipOf(IRecipeSlotDrawable slot) {
        ItemStack icon =
                slot.getDisplayedItemStack().filter(stack -> !stack.isEmpty()).orElse(ItemStack.EMPTY);
        List<Component> lines = slot.getTooltip();
        if (lines.isEmpty()) {
            return icon.isEmpty() ? new TextTooltip(List.of()) : new ItemTooltip(icon);
        }
        TextTooltip text = new TextTooltip(lines);
        return new GuideTooltip() {
            @Override
            public ItemStack getIcon() {
                return icon;
            }

            @Override
            public List<ClientTooltipComponent> getLines() {
                return text.getLines();
            }

            @Override
            public void exportResources(ResourceExporter exporter) {
                text.exportResources(exporter);
            }
        };
    }
}
