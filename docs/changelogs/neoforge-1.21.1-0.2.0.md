# The Long Travail 0.2.0 (NeoForge 1.21.1)

## Diary and accessories

- Biome exploration now grants 1 maximum health per 3 distinct biomes and 10% more healing received per 5. The diary shows both bonuses. Below half health, the Far Reach Witness grants a minimum of 20 armor and 12 armor toughness, calculated separately.
- The Abyss Malice slows attack charging. The Abyss Witness grants a 5% chance of a reward for killing an aquatic creature. Its creature list and reward pool can be configured separately from fishing.
- The Deep Valley Witness grants movement speed and passage through cobwebs below Y=0. With the Deep Valley Malice, the chance of visual deprivation on hit is now 40%; damaging a target grants it invisibility and absorption equal to 25% of the health it lost, rounded up.
- The Boundless Malice caps each hit at 25% of the target’s maximum health, except executions. Sprinting, flying or gliding halves armor damage reduction. The Boundless Witness extends the effective hurt cooldown and grants a damage bonus in the End.
- Horizon Theory’s independent invulnerability now starts when the normal hurt protection ends, including when it ends early.
- Hover over underlined terms in the travel diary for definitions, the configured aquatic creature list, and the rules for Last Stand absorption. Glossary lists now use square bullets.
- Little Prince maintains its minimum step height while active. Its block-breaking acquisition can be disabled, and JEI follows that setting. Whisper now defaults to H.
- Ageless Spring adds maximum health after normal attribute modifiers. To Live Toward Death then applies separate minimums to armor and armor toughness, and Little Prince applies a minimum to step height. Higher values are preserved. Little Prince can still step up when an ordinary modifier reduces the step-height multiplier to zero.

- Each of the diary’s 49 Malice and Witness abilities can be toggled independently in `travail_abilities.toml`. All are enabled by default. The diary shows the descriptions that match the enabled abilities.
- The Catalog now explains how multiple sources of damage reduction stack. Item summaries and Purification descriptions use the same term, and Catalog entries consistently highlight conditions and glossary links.
