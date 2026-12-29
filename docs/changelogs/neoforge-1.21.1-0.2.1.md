# The Long Travail 0.2.1 (NeoForge 1.21.1)

## Items and Journeys

- **Underground Velvet** can once again grant ores and ingots. Fixed activation failures when Deep Valley Malice grants bonus loot from an abandoned mineshaft or an ancient city.
- Fixed an issue where using an **Essence** consumed it without advancing your journey. Once you have earned a Witness, using the matching Essence now resets that aspect’s journey correctly.

## Loot and Recipes

- Fixed missing rewards in some chests when first loading a world. Loot data pack changes now take effect after a single `/reload`.

## New Structure · Celestial Jade Tree

- Look for the **Celestial Jade Tree** in plains, sunflower plains, forests and other biomes. A fox spawns beside the altar. The barrel at the center of the altar holds **Ancient Offerings**. Each barrel contains at least one pottery sherd and may also hold an armor trim smithing template, a music disc or a sniffer egg.
- Each barrel has a separate 1% chance to contain one **Flourishing Essence**.

## New Structure · Mirage Dojo

- Look for a ring of torii gates around a shrine in any ocean biome. A calico cat spawns on the stone steps beside the bell. Dive beneath the gates and follow the sunken path into the ruins of the **Mirage Dojo**.
- The ritual chamber chest holds **Sunken Offerings**, including a pottery sherd or an armor trim smithing template. It also has a separate 1% chance to contain one **Abyss Essence**. The barrel in the offering hall contains **Buried Treasure**.
- Brush suspicious sand and gravel to uncover **Sunken Relics**. Each site has a 5% chance to yield **Perfect Fluid**.

## Explorer Maps

- Cartographers may offer a **Celestial Jade Tree Explorer Map** at level 3 or a **Mirage Dojo Explorer Map** at level 4. The base prices are 14 and 18 emeralds respectively, plus one compass per map.
- Wandering traders may also sell either map for 8 emeralds and a compass. Follow the X on the map to find the structure.

## Coloring

- **Coloring** now digs like a diamond shovel. Left-click to clear sand and gravel, then hold right-click to brush suspicious blocks. Neither action costs durability.
- Right-click the air or an ordinary block to open **Coloring**. You can brush suspicious blocks while standing or sneaking. Keep holding the button to brush the next block. Release it and right-click again to open the menu.
- Place a brush in the center of the crafting grid, a diamond directly above it, and glowstone dust in the other seven slots.
- Updated the item name colors for all six aspects, including the matching styles in **Coloring**.
- Fixed an issue that prevented **Coloring** from brushing Lootr’s suspicious sand and suspicious gravel faster than a regular brush.

## Essences and journey messages

- Each diary tracks the six themes separately. By default, Essences can complete two records per theme. Explore the remaining destinations to finish the journey. Using an Essence to reroll Witness requirements restores that theme’s uses. Renewal restores uses for all six themes.
- Set `requirements.essenceUseLimit` in `general.toml` to change the limit for new and existing journeys. At `0`, Essences can only turn a Witness back into Malice. Set it to `-1` for unlimited uses.
- Using an Essence shows reversal progress. With a positive limit, the action bar and item tooltip show remaining uses. The catalog entries for Essences and Renewal reflect this setting.
- Action bar messages use bright red for disabled features, restrictions and errors. Failed enchantment transfer checks now show enchantment names in your language.

## Wayguide

- The **Wayguide** now searches for biomes starting at your height and alternating above and below you. The default spacing is 64 blocks on both axes of the horizontal grid and 64 blocks vertically. The maximum horizontal radius defaults to 6,400 blocks. Searches share 3 milliseconds per server tick and time out after 40 seconds by default. Existing settings in `utility_items.toml` still apply.
- When a destination is directly above or below you, the Wayguide hovers and tells you which way to look. Otherwise, it flies horizontally toward the destination. It returns automatically if the search times out or finds no target.

## Mod name

- The mod list now shows **The Long Travail** in every language.

## New Bow · The Prime Mover

- Find **The Prime Mover** in The Long Travail’s Creative tab. It has 384 durability and uses the same arrows and enchantments as a vanilla bow. As you draw, pale blue light connects the golden segments of its limbs. A sun disk forms at full draw.

## New Staff · The Lord's Delay

- Find **The Lord's Delay** in The Long Travail’s Creative tab. Its inventory icon shows the staff in miniature. In first person, gold and blue arms cradle a violet crystal lit by starlight and dawn. The staff has a base attack speed of 1.0 in the main hand.

## New Items · From the New World, Sea Salt Holiday, Impermanence and Treasure Beneath the Canopy

- **From the New World**, **Sea Salt Holiday**, **Impermanence** and **Treasure Beneath the Canopy** appear in that order after **The Lord's Delay** in The Long Travail’s Creative tab. Each occupies its own slot.
- On the **Impermanence** icon, wisps of teal fire sway on either side of a white crown. Violet eyes glow and fade beneath the brim.
- Place **Treasure Beneath the Canopy** to see a golden crystal suspended between two layers of drapery. In Survival, you can break it by hand and pick it back up.

## Recipes and trades

- **Sea in a Bottle** uses a vanilla smithing recipe visible in JEI. Place a Glass Bottle, a Heart of the Sea and a Boundless Essence in the template, base and addition slots, respectively.
- If you disable registration or built-in acquisition for an ingredient, **Everlasting Flower** substitutes Flowering Azalea for A Corner of Spring. **High Frequency Tremor** substitutes a Recovery Compass for Azrael and a Flourishing Stone for Immortal Bud. Recipe IDs stay the same.
- Fletchers accept Elytra in place of Icarus for **Sun Chaser** while Icarus is unavailable. Existing offers switch back when you enable Icarus and retain their use counts.
- Recipe advancements for Ancient Strange Tales, Immortal Bud, Liquefied Abundance and High Frequency Tremor follow the built-in acquisition switch for each result.

## Exploration rewards and configuration

- Extra loot from the Abyss Witness now flies from the hook toward you like a regular catch.
- List harmful effect IDs in `cleanseBlacklist` in `aspects/far_reach.toml` to keep them. **Heaven’s Seamless Robe** skips those effects without counting them toward the removal limit. The list is empty by default.

- The default Flourishing structure pool includes the Celestial Jade Tree. The default Abyss pool includes the Mirage Dojo.
- Built-in random reward pools now use a total weight of 10,000 with unchanged drop rates. Offset an item's weight change against the empty entry to keep other chances intact.

- Desert pyramid and desert well archaeology give a 10% chance of Underworld Essence and Far Reach Essence respectively. Both common and rare trail ruins tables give a 10% chance of Deep Valley Essence.
- A Corner of Spring no longer appears in exploration loot. Jungle temples no longer offer Flourishing Essence or Holy Fool. Farmers no longer give Flourishing Essence to village heroes. End city and desert pyramid chests no longer contain Holy Fool. Nether fortress chests no longer contain Golden Age.
- Fishing treasure no longer includes Eki, The Fifty-three Stations of the Tokaido or Perfect Fluid. Shipwrecks no longer contain Perfect Fluid. Buried treasure and ocean ruin archaeology no longer yield Abyss Essence. You can still brush for Perfect Fluid in ocean ruins and the Mirage Dojo.
- Use [data packs](../structures.md) to change chest, block and single-roll rewards. Convert custom loot settings from the old `general.toml` to data packs.
- Exploration lists, Witness rewards, beneficial effects and their preset records move automatically to `pools/`. Trigger chances and item settings remain under `aspects/`. A Corner of Spring comes last in the Flourishing item section.

## Absorption

- Fixed an issue where **To Live Toward Death** could leave extra absorption hearts behind if applying a status effect failed.
- Fixed an issue where a failed status effect application could reduce the absorption cap twice.
