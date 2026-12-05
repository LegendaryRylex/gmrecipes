package dev.rylex.gmrecipes.compat.jei;

import dev.rylex.gmrecipes.GmRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class GmRecipesJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return GmRecipes.id("guide_views");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        JeiRecipeView.setRuntime(runtime);
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiRecipeView.setRuntime(null);
    }
}
