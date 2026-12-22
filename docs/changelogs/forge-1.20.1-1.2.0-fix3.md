# The Long Travail 1.2.0-fix3 (Forge 1.20.1)

**Free and Easy Wandering** now allows more places to wake up. This update also fixes missing attribute bonuses and minimum values. Modpack authors can now customize how players obtain each of the 36 themed items.

## Attribute Fixes

- Fixed an issue where **Ageless Spring** from **Flourishing Witness** could fail to add the maximum health earned by exploring biomes.
- Fixed cases where armor, armor toughness and step height could fall below their guaranteed minimums.

## Free and Easy Wandering

- Waking up now uses the vanilla suffocation check at standing eye level. You can wake up with your feet clipping into a slab, partly inside a wall, in water or in fire.
- By default, you can wake up in midair less than 16 blocks above ground or water. You can still take fall damage. Positions below the world's minimum height or in contact with lava are blocked by default.
- If there is no suitable spot near the start of the dream, the search continues near the current dimension's spawn point and retries if necessary.
- Under `[items.boundless.dream]` in `aspects/boundless.toml`, you can disable the minimum height, suffocation and lava checks individually. Adjust `maxAirborneDistance` to change the distance limit or set it to `0` to remove the limit. Landing spots must always be inside the world border and in loaded chunks.

## Abyss Stone

- Any item tagged `#forge:tools/tridents` can now replace the trident in the middle-left slot of the crafting recipe.

## Themed Item Acquisition

- The new `config/the_long_travail/item-acquisition.toml` lets you toggle built-in acquisition methods for each of the 36 items across all six themes. All switches are enabled by default. Restart after editing.
- Set an item to `false` to disable its built-in sources. The item stays registered, existing copies remain usable, and modpacks can still provide it through quest rewards or custom recipes.

## Shiyi and item tooltips

- In Shiyi, potion effect names and their levels appear in gold each time they occur.
- In Shiyi and item tooltips, corner brackets (「 」) match the color of the highlighted term inside.
