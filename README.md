# GuideMe Recipes

GuideMe Recipes is a library mod that teaches **GuideMe** how to draw recipes that come from other mods.

GuideMe builds wiki-style guide books inside the game, and a guide page can place a recipe directly into the text. On its own it only understands vanilla Minecraft recipes, so a page that expects a modded recipe gets a "couldn't find a handler" notice where the recipe display should be. This mod supplies those missing recipe handlers without every author writing a renderer of their own.

Install it alongside GuideMe and the recipes start drawing. On 26.1.2 it is also needed server-side, since the server only sends recipes to a client that asks for them.

## JEI

JEI is optional. With it installed, any recipe JEI can show is drawn on the guide page with JEI's own layout and tooltips, at three quarters of JEI's size. That covers mods missing from the list below too, but they might have elements that go outside the render. Without JEI, the mods below are drawn with this mod's own compact boxes.

Both can be changed in the client config: `jei_drawings` turns JEI drawings off, and `jei_scale` sets their size.

## Supported Mods

| Mod                            | 1.21.1 | 26.1.2 | Mod                            | 1.21.1 | 26.1.2 | 
| ------------------------------ | ------ | ------ | ------------------------------ | ------ | ------ |
| Actually Additions             | ✅      | ❌      | Advanced AE                    | ✅      | ✅      |
| Apotheosis                     | ✅      | ✅      | Apothic Enchanting             | ✅      | ✅      |
| Ars Nouveau                    | ✅      | ❌      | Astral Sorcery                 | ✅      | ❌      |
| Chipped                        | ✅      | ❌      | Cognition                      | ✅      | ❌      |
| Cooking for Blockheads         | ✅      | ✅      | Create                         | ✅      | ❌      |
| Create Big Cannons             | ✅      | ❌      | Create Crafts &amp; Additions  | ✅      | ❌      |
| Create: The Factory Must Grow  | ✅      | ❌      | Draconic Evolution             | ✅      | ❌      |
| Ender IO                       | ✅      | ✅      | Eternal Starlight              | ✅      | ❌      |
| Excessive Utilities            | ✅      | ❌      | Extended Industrialization     | ✅      | ❌      |
| ExtendedAE                     | ✅      | ✅      | Farmer's Delight               | ✅      | ❌      |
| Forbidden Arcanus              | ✅      | ❌      | Fossils and Archaeology Legacy | ✅      | ❌      |
| FramedBlocks                   | ✅      | ✅      | FTB Unearthed                  | ✅      | ❌      |
| Genetics: Resequenced          | ✅      | ❌      | Hephaestus Forge               | ✅      | ✅      |
| Hexerei                        | ✅      | ❌      | Horse Powered                  | ✅      | ✅      |
| Immersive Engineering          | ✅      | ❌      | Industrial Foregoing           | ✅      | ❌      |
| Integrated Dynamics            | ✅      | ✅      | Iron's Spells 'n Spellbooks    | ✅      | ❌      |
| Irregular Implements           | ✅      | ❌      | Just Dire Things               | ✅      | ✅      |
| Malum                          | ✅      | ❌      | Mekanism                       | ✅      | ❌      |
| Mekanism: MoreMachine          | ✅      | ❌      | Mob Grinding Utils             | ✅      | ❌      |
| Modern Industrialization       | ✅      | ❌      | More Red                       | ✅      | ✅      |
| Mystical Agriculture           | ✅      | ✅      | Mystical Automation            | ✅      | ✅      |
| NauTec                         | ✅      | ❌      | Neo Vitae                      | ✅      | ✅      |
| Nuclear Radiation              | ✅      | ✅      | NuclearCraft: Neoteric         | ✅      | ✅      |
| Occultism                      | ✅      | ✅      | Oritech                        | ✅      | ✅      |
| Pagan's Blessing               | ✅      | ❌      | PneumaticCraft: Repressurized  | ✅      | ❌      |
| Powah                          | ✅      | ✅      | Productive Bees                | ✅      | ✅      |
| Productive Trees               | ✅      | ❌      | Pylons                         | ✅      | ✅      |
| Reliquary Reincarnations       | ✅      | ✅      | Replication                    | ✅      | ✅      |
| RFTools Utility                | ✅      | ❌      | Roots Classic                  | ✅      | ✅      |
| Strainers                      | ✅      | ✅      | Super Factory Manager          | ✅      | ✅      |
| Tree Tap                       | ✅      | ❌      | XyCraft Machines               | ✅      | ✅      |

NauTec in this list is the original NauTec. Nautec 2 draws its own recipes in GuideMe, so it needs nothing from this mod.

Recipe types are looked up by name while the game loads, so a mod that is not installed is simply skipped. This mod never requires any of the mods it supports.

## For Guide Authors

Recipes are placed the same way GuideMe already does it, with no extra tags to learn. `<Recipe id="..." />` draws one named recipe, and `<RecipeFor id="..." />` finds a recipe that makes a given item. Any recipe type this mod handles becomes available to both.

When JEI is installed, a recipe JEI shows is drawn with JEI's own layout, at three quarters of JEI's size by default. Both tags take two extra attributes: `scale="0.5"` sets the size of that one drawing, and `viewer="gmrecipes"` draws it with this mod's compact box instead. Players who prefer the compact boxes everywhere can turn off `jei_drawings` in the client config.

To see what a mod's recipes actually look like before writing a page against them, run `/guideme open @p gmrecipes:examples gmrecipes:<mod_id>.md` in game: it opens a hidden book that draws one loaded example of every recipe type that mod registers, so an uncovered type shows up as a handler error with its name on it.