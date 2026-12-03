# The Long Travail 1.0.8

This update revises Sun Chaser and Kagotsurube, changes how several accessories are carried or equipped, and brings High Frequency Tremor’s block drops and experience orbs to your feet.

## Gameplay Changes

- **Sun Chaser**: Now grants a default projectile damage bonus of 2.5% per effective Looting level, down from 5%, in the shared damage bonus pool. Under Far Reach Witness, damaging a burning target can trigger a follow-up Direct Strike. Its configurable cooldown defaults to one second per carrier and target.
- **Kagotsurube**: Swaps its Underworld Malice and Witness effects. Malice converts damage attributed to the wearer into Direct Strike damage. Witness adds a configurable physical-type damage bonus of 10% by default. Its default Insight bonus drops from 15 to 12, and its Overlord bonus remains 0.1.
- **Icarus**: Grants immunity to magic-class damage under Far Reach Witness. The existing configuration accepts additional damage types or damage type tags.
- **Wayguide**: While the Wayguide is airborne, right-click it with an empty hand or hit it with a projectile such as an arrow or snowball to bring it down early. Doing so during a search ends the search.
- **High Frequency Tremor**: Block drops from normal and special mining now appear at your feet, where backpack magnets can collect them. Experience orbs also appear at your feet.

## Carrying and Equipping

- **The Little Prince and Phosphophyllite**: Now work when carried while The Long Travail is equipped. The Little Prince retains its flight and step-height effects. Phosphophyllite retains its Deep Valley effects for malice and witness. Extra copies do not stack.
- **Free and Easy Wandering**: Requires The Long Travail to be equipped. Losing it during a dream wakes the player early and uses the usual landing rules.
- **Accessory slots**: A Corner of Spring, Affection, and The Fifty-three Stations of the Tokaido now declare fixed head, body, and feet slots respectively. Upgrading removes their old slot settings.
- **Duplicate accessories**: Accessories share slot and duplicate-equipment checks, including accessories that grant attributes.

## Mod Compatibility

- **Touhou Little Maid: Spell**: A Corner of Spring accepts the Crimson Blossom, Moon Lily of the Valley, Nether Orchid, and Starlight Flower Cluster from Touhou Little Maid: Spell as primary or secondary flowers.

## Fixes and Optimizations

- **Overlord**: Fixed repeated hurt animations and sounds when Overlord fully blocks damage, including while standing on a wither rose.
- **Movement and flight**: Movement speed bonuses add together before the high-altitude and Revival penalties apply in succession. Both penalties also affect flight and elytra gliding. Stiff stops movement even while gliding or being knocked back.
- **Mining speed**: The Abyss mining speed penalty and the tremor tool’s double mining speed now use the same calculation and multiply together.
- **Healing modifiers**: From Flourishing, Sea in a Bottle, and Spring Corner add together before applying to the incoming heal.
- **Status effects**: Effects from flowers such as Lily of the Valley and Wither Rose in A Corner of Spring can now take hold on targets that reject the first application. Existing effects follow vanilla merging rules and stay in place if the target rejects an update. Wither from Mara Transformation and Resistance from Everlasting Flower can outlast a stronger effect and resume for their remaining duration. Kagotsurube still extends existing Wither at its current level.
- **Configuration migration**: When upgrading from 1.0.7-fix, Sun Chaser and Kagotsurube adopt the new defaults. Values that differ from the old defaults are preserved.

## Descriptions and Text

- **Diary and catalog**: The Travel Diary and catalog now explain the flight speed limits from Boundless Malice and Revival. The Last Affairs catalog entry consistently uses “Gain Revival for …”.
- **Wayguide**: The Wayguide catalog entry explains the search radius, when the search targets biomes or structures, what happens after a search, and how to bring the Wayguide down early. The radius and its unit are highlighted together in teal, as is the empty-hand right-click instruction.
- **Free and Easy Wandering**: The Free and Easy Wandering catalog entry lists how to enter a dream, wake early, and determine the landing position. Hover over the safe-landing term to see the standing-space, five-block support, and hazard checks.
- **Diary requirements**: When The Long Travail is missing, the text distinguishes restrictions on equipping, receiving a carried effect, and using an item. Homecoming, Renewal, Wayguide, and all six Essences list their use requirement first.
- **Conditional effects**: Lorentz Fantasy, Myriad Souls Banner, and other items with both a general effect and a diary-dependent branch show the requirement in the branch heading. The duplicate red warning has been removed.
- **Carrying and slot tooltips**: Carried items with a non-stacking notice now display it at the end of the effect description. Accessory tooltips use the Curios translation for the slot prefix, including resource-pack overrides. These text changes cover all five languages.
- **Catalog terminology**: The catalog entries for Sun Chaser, Kagotsurube, Icarus, and Sea in a Bottle use the glossary terms for damage bonuses and damage types. The Simplified Chinese entries for Lorentz Fantasy, Myriad Souls Banner, and Everlasting Flower omit repeated subjects in effect lists.
