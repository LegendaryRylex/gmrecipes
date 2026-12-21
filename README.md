# GuideMe Recipes

GuideMe Recipes teaches GuideMe, the in-game guide book mod, how to draw recipes from other mods. On its own GuideMe only understands vanilla recipes, so a modded recipe shows a notice that no handler was found. Install this alongside GuideMe and those recipes start drawing, with no tags to learn.

## Recipes

- **Supported mods.** Draws the recipe types of more than 50 mods, so a guide author doesn't write a renderer for each.
- **Tech and automation.** Covers mods such as Mekanism, Immersive Engineering, Industrial Foregoing and Create.
- **Magic and progression.** Covers mods such as Ars Nouveau, Malum, Mystical Agriculture and Draconic Evolution.
- **Food and storage.** Covers mods such as Farmer's Delight, Cooking for Blockheads and ExtendedAE.
- **Optional mods.** A mod that isn't installed is skipped, and this mod never requires any of them.

## JEI

- **JEI drawings.** Draws any recipe JEI can show with JEI's own layout and tooltips, including mods this one doesn't list.
- **Compact boxes.** Without JEI, supported recipes use this mod's own compact boxes.

## For guide authors

- **Recipe and RecipeFor.** Both GuideMe tags work with every recipe type this mod handles.
- **Scale and viewer.** Two extra attributes set the size of one drawing or pick the viewer.
- **Examples book.** A hidden book draws one example of every recipe type a mod registers, so a type without a handler shows up by name.
- **Recipe check.** `/gmrecipes check` lists every guide page with a missing recipe, an item with no recipe, or a recipe type this mod has no renderer for.

## Documentation

Which mods are supported on which Minecraft version, the tag attributes and the settings are on the wiki at https://legendaryrylex.github.io/guideme-recipe-compat/. The full table is on the [supported mods](https://legendaryrylex.github.io/guideme-recipe-compat/supported-mods/) page. On 26.1.2 the mod is also needed on the server.
