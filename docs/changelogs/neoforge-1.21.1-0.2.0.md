# The Long Travail 0.2.0 (NeoForge 1.21.1)

This update adjusts the diary’s Malice and Witness abilities, adds individual settings for all 49 abilities, and updates several accessories and their descriptions.

## Diary Abilities

- **Ageless Spring:** Gain 1 maximum health for every 3 distinct biomes explored and 10% more healing received for every 5. The extra health is added after other attribute modifiers. The diary shows both bonuses.
- **To Live Toward Death:** Below half health, armor rises to at least 20 and armor toughness to at least 12. Each minimum applies separately after other modifiers, preserving higher values.
- **Three Thousand Li of Weak Water** slows attack charging. **Temple of the Dragon King** gives a 5% chance of extra loot when you kill an aquatic creature. You can configure which creatures qualify and set the reward pool separately from fishing loot.
- **Unclouded Mind:** Below Y=0, you move faster and can pass freely through cobwebs.
- **Look Not Upon Impropriety:** When hit, you have a 40% chance to suffer Visual Deprivation. When you deal damage, the target becomes invisible. **To Spare or to Slay** gives the target absorption equal to 25% of the health it lost from that hit, rounded up.
- **Hold Mercy in Your Heart** caps the damage you deal in one hit at 25% of the target’s maximum health, except for executions. **Go Gently Now** halves the damage reduction from armor while you sprint, fly or glide with elytra.
- **No Self** extends the protection from normal invulnerability frames. **Slay Them All** increases the damage you deal in the End.

## Accessory Changes and Fixes

- **Horizon Theory:** Its independent protection starts as soon as normal invulnerability frames end, even if they end early.
- **Little Prince:** You can still step up when another modifier reduces the step-height multiplier to zero. Its minimum applies after other modifiers and preserves higher step heights. Disabling its block-breaking acquisition method in the config also hides that method in JEI.
- **Holy Fool:** Whisper now uses H by default.
- **Free and Easy Wandering:** If you wake in an unsafe spot and your saved dream coordinates are missing or invalid, the search for a safe landing starts at the current dimension’s spawn point.

## Diary, Catalog and Settings

- All 49 Malice and Witness abilities are enabled by default. Toggle them individually in `travail_abilities.toml`; the diary shows the abilities enabled in your configuration.
- Hover over underlined terms in the diary to see which creatures count as aquatic and how Last Stand absorption builds up, is spent and is removed. Lists in these tooltips now use solid square bullets.
- The Catalog has a glossary entry explaining how damage reduction effects stack. Item summaries and Purification descriptions use the same term. Conditions and glossary links now have consistent highlighting throughout the Catalog.
