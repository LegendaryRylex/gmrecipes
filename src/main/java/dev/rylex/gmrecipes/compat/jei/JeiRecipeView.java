package dev.rylex.gmrecipes.compat.jei;

import dev.rylex.gmrecipes.GmRecipes;
import dev.rylex.gmrecipes.config.GmRecipesConfig;
import dev.rylex.gmrecipes.guide.RecipeTagScope;
import dev.rylex.gmrecipes.guide.UnregisteredRecipeTypes;
import guideme.compiler.tags.RecipeTypeMappingSupplier.RecipeTypeMappings;
import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.TreeMap;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

public final class JeiRecipeView {

    @Nullable
    private static volatile IJeiRuntime runtime;

    private static final Map<ResourceLocation, JeiInsets> PADDING = Map.ofEntries(
            Map.entry(ResourceLocation.parse("create:pressing"), JeiInsets.top(24)),
            Map.entry(ResourceLocation.parse("excessive_utilities:enchanter"), new JeiInsets(0, 0, 12, 0)));

    private static final Map<ResourceLocation, Float> SCALE = Map.of();

    @Nullable
    private static Index index;

    private JeiRecipeView() {}

    static boolean isCurrent(IJeiRuntime built) {
        return runtime == built;
    }

    static synchronized void setRuntime(@Nullable IJeiRuntime value) {
        runtime = value;
        index = null;
    }

    public static void collect(RecipeTypeMappings mappings) {
        for (RecipeType<?> type : BuiltInRegistries.RECIPE_TYPE) {
            add(mappings, type);
        }
    }

    private static <T extends Recipe<C>, C extends RecipeInput> void add(
            RecipeTypeMappings mappings, RecipeType<?> type) {
        @SuppressWarnings("unchecked")
        RecipeType<T> typed = (RecipeType<T>) type;
        mappings.add(typed, JeiRecipeView::render);
    }

    @Nullable
    public static <R extends Recipe<?>> LytBlock render(RecipeHolder<R> holder) {
        IJeiRuntime current = runtime;
        if (current == null || !GmRecipesConfig.jeiDrawings() || RecipeTagScope.ownDrawingsOnly()) {
            return null;
        }
        Entry<?> entry = index(current).find(holder);
        if (entry == null) {
            GmRecipes.LOGGER.debug("no JEI drawing for {}", holder.id());
            return null;
        }
        try {
            return box(current, entry, holder);
        } catch (RuntimeException | LinkageError e) {
            GmRecipes.LOGGER.debug("JEI drawing failed for {}", holder.id(), e);
            return null;
        }
    }

    @Nullable
    private static <T, R extends Recipe<?>> LytBlock box(IJeiRuntime runtime, Entry<T> entry, RecipeHolder<R> holder) {
        IFocusGroup focuses = runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup();
        IRecipeManager manager = runtime.getRecipeManager();
        return manager.createRecipeLayoutDrawable(entry.category(), entry.recipe(), focuses)
                .<LytBlock>map(layout -> {
                    ResourceLocation categoryId =
                            entry.category().getRecipeType().getUid();
                    LytStandardRecipeBox.Builder builder = LytStandardRecipeBox.builder()
                            .title(entry.category().getTitle().getString())
                            .customBody(new LytJeiRecipe(
                                    runtime,
                                    layout,
                                    PADDING.getOrDefault(categoryId, JeiInsets.NONE),
                                    scaleFor(categoryId)));
                    ItemStack catalyst = manager.createRecipeCatalystLookup(
                                    entry.category().getRecipeType())
                            .getItemStack()
                            .findFirst()
                            .orElse(ItemStack.EMPTY);
                    if (!catalyst.isEmpty()) {
                        builder.icon(catalyst);
                    }
                    return builder.build(holder);
                })
                .orElse(null);
    }

    private static float scaleFor(ResourceLocation categoryId) {
        Float tagScale = RecipeTagScope.scale();
        if (tagScale != null) {
            return tagScale;
        }
        return SCALE.getOrDefault(categoryId, GmRecipesConfig.jeiScale());
    }

    private static synchronized Index index(IJeiRuntime runtime) {
        if (index == null) {
            Index built = new Index(new HashMap<>(), new IdentityHashMap<>());
            IRecipeManager manager = runtime.getRecipeManager();
            RecipeUnwrapper unwrapper = new RecipeUnwrapper();
            try {
                manager.createRecipeCategoryLookup()
                        .get()
                        .forEach(category -> addCategory(manager, category, built, unwrapper));
                linkDerived(built);
                logCoverage(built);
            } catch (RuntimeException | LinkageError e) {
                GmRecipes.LOGGER.error("JEI recipe index failed, recipes it missed use this mod's own drawings", e);
            }
            index = built;
        }
        return index;
    }

    private static <T> void addCategory(
            IRecipeManager manager, IRecipeCategory<T> category, Index built, RecipeUnwrapper unwrapper) {
        ResourceLocation categoryId = category.getRecipeType().getUid();
        int[] unmatched = {0};
        manager.createRecipeLookup(category.getRecipeType()).get().forEach(recipe -> {
            try {
                if (!addRecipe(category, recipe, categoryId, built, unwrapper)) {
                    unmatched[0]++;
                }
            } catch (RuntimeException e) {
                unmatched[0]++;
                GmRecipes.LOGGER.debug("JEI category {}: recipe skipped", categoryId, e);
            }
        });
        GmRecipes.LOGGER.debug("JEI category listed {}: {} unmatched", categoryId, unmatched[0]);
        if (unmatched[0] > 0) {
            GmRecipes.LOGGER.debug("JEI category {}: {} recipes are not game recipes", categoryId, unmatched[0]);
        }
    }

    private static <T> boolean addRecipe(
            IRecipeCategory<T> category,
            T recipe,
            ResourceLocation categoryId,
            Index built,
            RecipeUnwrapper unwrapper) {
        ResourceLocation id = idOf(category, recipe);
        Object game = id != null || recipe instanceof Recipe<?> ? recipe : unwrapper.unwrap(recipe);
        if (id == null && game instanceof RecipeHolder<?> holder) {
            id = holder.id();
        }
        ResourceLocation gameType = typeOf(game);
        boolean ownType = categoryId.equals(gameType);
        if (!ownType
                && gameType != null
                && !gameType.getNamespace().equals("minecraft")
                && categoryId.getNamespace().equals("create")
                && categoryId.getPath().startsWith("automatic_")) {
            return false;
        }
        Entry<T> entry = new Entry<>(category, recipe, ownType);
        if (id != null) {
            built.byId().merge(id, entry, Index::preferOwnType);
            return true;
        }
        if (game instanceof Recipe<?> value) {
            built.byValue().merge(value, entry, Index::preferOwnType);
            return true;
        }
        return false;
    }

    private static <T> ResourceLocation idOf(IRecipeCategory<T> category, T recipe) {
        try {
            ResourceLocation id = category.getRegistryName(recipe);
            if (id != null) {
                return id;
            }
        } catch (RuntimeException e) {
            return null;
        }
        return recipe instanceof RecipeHolder<?> holder ? holder.id() : null;
    }

    @Nullable
    private static void linkDerived(Index built) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        RecipeManager recipes = minecraft.level.getRecipeManager();
        TreeMap<String, Entry<?>> derived = new TreeMap<>();
        built.byId().forEach((id, entry) -> {
            if (recipes.byKey(id).isEmpty()) {
                derived.put(id.toString(), entry);
            }
        });
        if (derived.isEmpty()) {
            return;
        }
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            ResourceLocation typeId =
                    UnregisteredRecipeTypes.idOf(holder.value().getType());
            if (typeId == null || built.find(holder) != null) {
                continue;
            }
            String prefix = holder.id() + "_";
            Map.Entry<String, Entry<?>> first = derived.ceilingEntry(prefix);
            if (first != null
                    && first.getKey().startsWith(prefix)
                    && first.getValue()
                            .category()
                            .getRecipeType()
                            .getUid()
                            .getNamespace()
                            .equals(typeId.getNamespace())) {
                built.byId().put(holder.id(), first.getValue());
            }
        }
    }

    private static void logCoverage(Index built) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !GmRecipes.LOGGER.isDebugEnabled()) {
            return;
        }
        Map<ResourceLocation, int[]> counts = new TreeMap<>();
        for (RecipeHolder<?> holder : minecraft.level.getRecipeManager().getRecipes()) {
            ResourceLocation typeId =
                    UnregisteredRecipeTypes.idOf(holder.value().getType());
            if (typeId != null) {
                int[] count = counts.computeIfAbsent(typeId, ignored -> new int[2]);
                count[1]++;
                if (built.find(holder) != null) {
                    count[0]++;
                }
            }
        }
        counts.forEach((typeId, count) -> GmRecipes.LOGGER.debug("JEI coverage {}: {}/{}", typeId, count[0], count[1]));
    }

    @Nullable
    private static ResourceLocation typeOf(@Nullable Object recipe) {
        Object value = recipe instanceof RecipeHolder<?> holder ? holder.value() : recipe;
        return value instanceof Recipe<?> bare ? UnregisteredRecipeTypes.idOf(bare.getType()) : null;
    }

    private record Entry<T>(IRecipeCategory<T> category, T recipe, boolean ownType) {}

    private record Index(Map<ResourceLocation, Entry<?>> byId, Map<Recipe<?>, Entry<?>> byValue) {

        @Nullable
        Entry<?> find(RecipeHolder<?> holder) {
            Entry<?> entry = byId.get(holder.id());
            return entry != null ? entry : byValue.get(holder.value());
        }

        static Entry<?> preferOwnType(Entry<?> kept, Entry<?> next) {
            return !kept.ownType() && next.ownType() ? next : kept;
        }
    }
}
