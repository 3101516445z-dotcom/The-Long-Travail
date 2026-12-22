# The Long Travail 1.2.0-fix2 (Forge 1.20.1)

This update adds Solar Flame Erosion and the Fire Weakness Multiplier, revises Raging Environment checks, dream landing rules and the Abyss Stone recipe, and lets modpacks control how each theme item is obtained.

## Ability and Combat Changes

- **Icarus** now inflicts Solar Flame Erosion I instead of igniting targets when dealing damage. The effect lasts 4 seconds by default. Further hits refresh the duration without raising the level.
- **Solar Flame Erosion** multiplies the Fire Weakness Multiplier by 10 at level I, 20 at level II, and so on. This attribute scales incoming fire damage and defaults to 1.
- **A Corner of Spring** now lets Torchflower ignite targets for 6 seconds by default instead of reducing incoming fire damage.
- Creatures affected by Solar Flame Erosion now count as being in a **Raging Environment**. **Sun Chaser** and **Demon King of the Sixth Heaven** effects that previously required burning targets now use the same Raging Environment check as Ring of Raging Flame from **Underworld Malice**.
- Fixed early returns from attribute queries skipping the **Ageless Spring** maximum health bonus or the minimum values for armor, armor toughness and step height.

## Free and Easy Wandering

- You can wake up in water or fire. Clipping into a slab or brushing against a wall is allowed if standing there would not suffocate you.
- By default, the ground or water must be less than 16 blocks below your feet. You cannot wake below the world or in contact with lava. You can still take fall damage.
- If no suitable spot is found near the dream’s starting point, the search continues near the current dimension’s spawn point and retries if necessary.

## Crafting and Trading

- **Abyss Stone** now requires a Conduit instead of a Heart of the Sea in the center slot and any Froglight instead of a Nautilus Shell in the middle-right slot. The middle-left slot accepts any item tagged `#forge:tools/tridents`.
- **Fishermen** may offer a Sponge at Expert level (8 emeralds each, up to 4 per restock) and a Nautilus Shell at Master level (5 emeralds each, up to 8 per restock). Prices vary with demand and discounts. Previously unlocked offers stay unchanged.

## Shiyi and Mod Integration

- **Shiyi** adds a glossary card for Solar Flame Erosion.
- Fixed missing or partially clipped text on Shiyi glossary cards at some GUI scales.
- **JEED** now shows revised descriptions for all 10 effects.

## Configuration

- Use `item-acquisition.toml` to disable built-in sources for any of the 36 theme items. All sources are enabled by default. Restart after editing. Existing items remain usable, and quests and custom recipes can still grant them.
- Under `[items.boundless.dream]` in `aspects/boundless.toml`, you can disable the minimum height, suffocation and lava checks independently. Set `maxAirborneDistance` to 0 to remove the distance limit. Landing spots must always be inside the world border and in loaded chunks.
- Creative and Spectator settings for Icarus and damage bonuses for Sun Chaser and Demon King of the Sixth Heaven carry over automatically. The old Icarus ignition duration and Torchflower damage reduction do not carry over to the new effect durations.
- Torchflower ignition now uses whole seconds (0–3600). Existing fractional values round down. Set the duration to 0 to disable ignition.
