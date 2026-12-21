package dev.rylex.gmrecipes.client.check;

import dev.rylex.gmrecipes.client.RecipeExamplesTag;
import dev.rylex.gmrecipes.client.check.RecipeCoverage.Kind;
import dev.rylex.gmrecipes.guide.UnregisteredRecipeTypes;
import guideme.compiler.IdUtils;
import guideme.compiler.ParsedGuidePage;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.model.MdAstNode;
import guideme.libs.mdast.model.MdAstParent;
import guideme.libs.unist.UnistPosition;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

final class PageRecipes {

    record Problem(int line, Kind kind, String id, @Nullable ResourceLocation type, String detail) {}

    private final RecipeManager recipes;
    private final Set<Item> itemsWithRecipe = new HashSet<>();

    PageRecipes(RecipeManager recipes, RegistryAccess registryAccess) {
        this.recipes = recipes;
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            try {
                ItemStack result = holder.value().getResultItem(registryAccess);
                if (result != null && !result.isEmpty()) {
                    itemsWithRecipe.add(result.getItem());
                }
            } catch (RuntimeException e) {
                continue;
            }
        }
    }

    List<Problem> find(ParsedGuidePage page, RecipeCoverage<ResourceLocation> coverage) {
        List<Problem> problems = new ArrayList<>();
        walk(page.getAstRoot(), page.getId().getNamespace(), coverage, problems);
        return problems;
    }

    private void walk(
            MdAstNode node, String namespace, RecipeCoverage<ResourceLocation> coverage, List<Problem> problems) {
        if (node instanceof MdxJsxElementFields element) {
            check(element, line(node), namespace, coverage, problems);
        }
        if (node instanceof MdAstParent<?> parent) {
            for (Object child : parent.children()) {
                if (child instanceof MdAstNode childNode) {
                    walk(childNode, namespace, coverage, problems);
                }
            }
        }
    }

    private void check(
            MdxJsxElementFields element,
            int line,
            String namespace,
            RecipeCoverage<ResourceLocation> coverage,
            List<Problem> problems) {
        String name = element.name();
        if (name == null) {
            return;
        }
        switch (name) {
            case "Recipe" -> checkRecipe(element, line, namespace, coverage, problems);
            case "RecipeFor", "RecipesFor" -> checkRecipeFor(element, line, namespace, problems);
            case RecipeExamplesTag.TAG -> checkExamples(element, line, coverage, problems);
            default -> {}
        }
    }

    private void checkRecipe(
            MdxJsxElementFields element,
            int line,
            String namespace,
            RecipeCoverage<ResourceLocation> coverage,
            List<Problem> problems) {
        String text = element.getAttributeString("id", "").trim();
        if (text.isEmpty()) {
            return;
        }
        ResourceLocation id = resolve(text, namespace);
        if (id == null) {
            problems.add(new Problem(line, Kind.MISSING_RECIPE, text, null, "malformed id"));
            return;
        }
        Optional<RecipeHolder<?>> holder = recipes.byKey(id);
        ResourceLocation type = holder.map(PageRecipes::typeOf).orElse(null);
        Kind kind = coverage.classifyRecipe(id, ignored -> holder.map(PageRecipes::typeOf));
        if (kind != null) {
            problems.add(new Problem(line, kind, id.toString(), type, ""));
        }
    }

    private void checkRecipeFor(MdxJsxElementFields element, int line, String namespace, List<Problem> problems) {
        String text = element.getAttributeString("id", "").trim();
        if (text.isEmpty()) {
            return;
        }
        ResourceLocation id = resolve(text, namespace);
        Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) {
            problems.add(
                    new Problem(line, Kind.NO_RECIPE_FOR_ITEM, id == null ? text : id.toString(), null, "not an item"));
        } else if (!itemsWithRecipe.contains(item)) {
            problems.add(new Problem(line, Kind.NO_RECIPE_FOR_ITEM, id.toString(), null, ""));
        }
    }

    private void checkExamples(
            MdxJsxElementFields element, int line, RecipeCoverage<ResourceLocation> coverage, List<Problem> problems) {
        String modId = element.getAttributeString("mod", "").trim();
        if (modId.isEmpty()) {
            return;
        }
        Set<ResourceLocation> listed = RecipeExamplesTag.listedTypes(element.getAttributeString("types", ""));
        List<ResourceLocation> shown = RecipeExamplesTag.shownTypes(modId, listed);
        for (ResourceLocation type : listed) {
            if (!shown.contains(type)) {
                problems.add(new Problem(line, Kind.MISSING_RECIPE, type.toString(), null, "no such recipe type"));
            }
        }
        for (ResourceLocation type : shown) {
            Kind kind = coverage.classifyType(type);
            if (kind != null) {
                problems.add(new Problem(line, kind, type.toString(), type, ""));
            }
        }
    }

    private static ResourceLocation typeOf(RecipeHolder<?> holder) {
        ResourceLocation type = UnregisteredRecipeTypes.idOf(holder.value().getType());
        return type != null
                ? type
                : UnregisteredRecipeTypes.nameFor(holder.value().getType());
    }

    @Nullable
    private static ResourceLocation resolve(String text, String namespace) {
        try {
            return IdUtils.resolveId(text, namespace);
        } catch (ResourceLocationException e) {
            return null;
        }
    }

    private static int line(MdAstNode node) {
        UnistPosition position = node.position();
        return position == null || position.start() == null
                ? 0
                : position.start().line();
    }
}
