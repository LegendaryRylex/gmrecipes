package dev.rylex.gmrecipes.client;

import dev.rylex.gmrecipes.GmRecipes;
import dev.rylex.gmrecipes.compat.mekanism.MekanismChemicals;
import dev.rylex.gmrecipes.guide.ContentProbes;
import guideme.Guide;
import guideme.compiler.TagCompiler;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class GmRecipesClient {

    private GmRecipesClient() {}

    public static void init(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class, (mod, parent) -> new ConfigurationScreen(mod, parent));
        registerExamplesGuide();
        registerContentProbes();
    }

    /**
     * Must run before the first guide page is compiled, since the scan caches what it found on a
     * recipe class and would cache a chemical as unreadable.
     */
    private static void registerContentProbes() {
        if (ModList.get().isLoaded(MekanismChemicals.MOD_ID)) {
            ContentProbes.register(new MekanismChemicals());
        }
    }

    /**
     * Must run once, during mod construction, since GuideMe reads the static guide registry on the first resource reload.
     */
    private static void registerExamplesGuide() {
        Guide.builder(GmRecipes.id("examples"))
                .disableOpenHotkey()
                .extension(TagCompiler.EXTENSION_POINT, new RecipeExamplesTag())
                .build();
    }
}
