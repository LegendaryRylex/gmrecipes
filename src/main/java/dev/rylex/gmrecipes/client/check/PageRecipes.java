package dev.rylex.gmrecipes.client.check;

import dev.rylex.gmrecipes.client.RecipeExamplesTag;
import dev.rylex.gmrecipes.client.check.RecipeCoverage.Kind;
import dev.rylex.gmrecipes.guide.UnregisteredRecipeTypes;
import guideme.compiler.IdUtils;
import guideme.compiler.ParsedGuidePage;
import guideme.internal.util.Platform;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.libs.mdast.model.MdAstNode;
import guideme.libs.mdast.model.MdAstParent;
import guideme.libs.unist.UnistPosition;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import org.jetbrains.annotations.Nullable;

final class PageRecipes {

    record Problem(int line, Kind kind, String id, @Nullable Identifier type, String detail) {}

    private final RecipeMap recipes;
    private final Map<Item, Boolean> itemsWithRecipe = new HashMap<>();

    PageRecipes(RecipeMap recipes) {
        this.recipes = recipes;
    }

    List<Problem> find(ParsedGuidePage page, RecipeCoverage<Identifier> coverage) {
        List<Problem> problems = new ArrayList<>();
        walk(page.getAstRoot(), page.getId().getNamespace(), coverage, problems);
        return problems;
    }

    private void walk(MdAstNode node, String namespace, RecipeCoverage<Identifier> coverage, List<Problem> problems) {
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
            RecipeCoverage<Identifier> coverage,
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
            RecipeCoverage<Identifier> coverage,
            List<Problem> problems) {
        String text = element.getAttributeString("id", "").trim();
        if (text.isEmpty()) {
            return;
        }
        Identifier id = resolve(text, namespace);
        if (id == null) {
            problems.add(new Problem(line, Kind.MISSING_RECIPE, text, null, "malformed id"));
            return;
        }
        Optional<RecipeHolder<?>> holder =
                Optional.ofNullable(recipes.byKey(ResourceKey.create(Registries.RECIPE, id)));
        Identifier type = holder.map(PageRecipes::typeOf).orElse(null);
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
        Identifier id = resolve(text, namespace);
        Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) {
            problems.add(
                    new Problem(line, Kind.NO_RECIPE_FOR_ITEM, id == null ? text : id.toString(), null, "not an item"));
        } else if (!itemsWithRecipe.computeIfAbsent(item, this::hasRecipe)) {
            problems.add(new Problem(line, Kind.NO_RECIPE_FOR_ITEM, id.toString(), null, ""));
        }
    }

    private void checkExamples(
            MdxJsxElementFields element, int line, RecipeCoverage<Identifier> coverage, List<Problem> problems) {
        String modId = element.getAttributeString("mod", "").trim();
        if (modId.isEmpty()) {
            return;
        }
        Set<Identifier> listed = RecipeExamplesTag.listedTypes(element.getAttributeString("types", ""));
        List<Identifier> shown = RecipeExamplesTag.shownTypes(modId, listed);
        for (Identifier type : listed) {
            if (!shown.contains(type)) {
                problems.add(new Problem(line, Kind.MISSING_RECIPE, type.toString(), null, "no such recipe type"));
            }
        }
        for (Identifier type : shown) {
            Kind kind = coverage.classifyType(type);
            if (kind != null) {
                problems.add(new Problem(line, kind, type.toString(), type, ""));
            }
        }
    }

    private boolean hasRecipe(Item item) {
        for (RecipeHolder<?> holder : recipes.values()) {
            try {
                if (Platform.recipeHasResult(holder.value(), item)) {
                    return true;
                }
            } catch (RuntimeException e) {
                continue;
            }
        }
        return false;
    }

    private static Identifier typeOf(RecipeHolder<?> holder) {
        Identifier type = UnregisteredRecipeTypes.idOf(holder.value().getType());
        return type != null
                ? type
                : UnregisteredRecipeTypes.nameFor(holder.value().getType());
    }

    @Nullable
    private static Identifier resolve(String text, String namespace) {
        try {
            return IdUtils.resolveId(text, namespace);
        } catch (IdentifierException e) {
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
