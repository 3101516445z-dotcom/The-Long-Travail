# The Long Travail 1.2.0-fix3 (Forge 1.20.1)

This update expands where you can wake up with Free and Easy Wandering, revises the Abyss Stone recipe, improves highlighting in Shiyi and item tooltips, and fixes missing attribute bonuses. Modpack authors can now toggle the built-in ways to obtain each of the 36 themed items.

## Free and Easy Wandering

- **Free and Easy Wandering** now uses the vanilla suffocation check at standing eye level. You can wake up in place with your feet inside a slab or your body partly inside a wall if standing there would not cause suffocation and the spot meets the other landing conditions.
- You can now wake up in water, in fire or in midair. By default, your feet must be less than 16 blocks above the ground or water surface. You can still take fall damage.
- If there is no suitable spot near where the dream began, the search continues near the current dimension’s spawn point and retries if necessary.

## Items and Crafting

- Any item tagged `#forge:tools/tridents` can replace the trident in the middle-left slot of the **Abyss Stone** recipe.

## Shiyi and Item Tooltips

- The **Safe landing spot** glossary card for **Free and Easy Wandering** now shows the active restrictions and height limit from the current configuration.
- **Shiyi** now highlights potion effect names and their levels in gold every time they appear.
- In Shiyi and item tooltips, corner brackets (「 」) now match the color of the highlighted term inside.

## Attribute Fixes

- Fixed an issue where **Ageless Spring** from **Flourishing Witness** could miss maximum health bonuses earned by exploring biomes.
- Fixed cases where armor, armor toughness and step height could fall below their guaranteed minimums.

## Configuration

- The new `config/the_long_travail/item-acquisition.toml` lets you toggle built-in acquisition methods for each of the 36 items across all six themes. All switches are enabled by default. Restart after editing.
- Set an item to `false` to disable its built-in sources. The item stays registered, existing copies remain usable, and modpacks can still provide it through quest rewards or custom recipes.
- By default, **Free and Easy Wandering** prevents waking up below the minimum build height, where standing would cause suffocation, or in contact with lava. You can disable each check separately under `[items.boundless.dream]` in `aspects/boundless.toml`.
- Adjust `maxAirborneDistance` to change the height limit or set it to `0` to remove the limit. Wake-up locations must always be inside the world border and in loaded chunks.
