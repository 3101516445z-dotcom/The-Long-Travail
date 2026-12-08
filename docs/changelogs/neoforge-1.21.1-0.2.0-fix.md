# The Long Travail 0.2.0-fix (NeoForge 1.21.1)

This update adjusts three Diary abilities and follow-up damage, and improves glossary cards, Temple of the Dragon King’s aquatic creature support and configuration saves.

## Diary Ability Changes

- **Every Slight Repaid** grants the target Hatred Fire for 5 seconds. When an affected creature deals damage, its target burns and receives Wither I and Weakness I for 4 seconds. Hatred Fire’s level does not change these effects.
- **Look Not Upon Impropriety** makes equipped headgear consume 10 times its normal durability while Deep Valley Malice is active.
- **To Spare or to Slay** has a 75% chance to clear the wearer’s invulnerability frames when they deal damage.

## Item and Combat Changes

- Follow-up damage and retaliation normally cannot trigger another follow-up or retaliation. Everlasting Flower can still roll for another hit after each successful follow-up.
- Everlasting Flower follow-ups now deal Floral Wind damage, which bypasses armor and shield blocks. Mistletoe also deals Floral Wind damage when it expires naturally.
- Don Quixote’s follow-up and Rose Bush retaliation now use Direct Strike Damage. Updated the death messages for Azrael and Floral Wind.
- Azrael’s execution and self-damage, Direct Strike Damage and fluid erosion can damage the Ender Dragon and avoid Guardian thorns. Fluid erosion can bypass invulnerability when its trigger conditions are met.

## Tooltips, Diary and Shiyi

- Coloring styles cover the entire item title, including prefixes and suffixes added by other mods.
- The Travel Diary and Shiyi have hover definitions for Hatred Fire, Raging Environment, Additional damage and Counterattack damage. Glossary underlines follow the rendered text width.
- The Aquatic Creatures card groups creatures by mod. Long glossary cards scroll their text while keeping the title in view.
- Updated the Mara Transformation icon. Just Enough Effect Descriptions shows descriptions for all nine The Long Travail effects.

## Mod Compatibility

- Temple of the Dragon King recognizes selected aquatic creatures from Cataclysm and Aquamirae. Edit the list in the Abyss configuration.
- Touhou Little Maid: Spell structure presets are applied once at least one target structure is registered for the theme.
- Maids wearing Everlasting Flower keep growing plants and gain movement speed in the relevant biomes. All four Touhou Little Maid: Spell flowers can serve as the main flower when crafting A Corner of Spring.
- Apothic Attributes’ Bursting Vitality can enter the Far Reach and Deep Valley effect pools when the server starts.
- Biome, structure, weighted reward, effect and Golden Age blacklist presets generally run once when their source is detected.

## Configuration

- The 49 switches in `travail_abilities.toml` are numbered in Travel Diary order, with Malice before Witness in each theme.
- If a configuration file cannot be parsed at startup, its original contents are preserved and the preset write is skipped.
