# The Long Travail 0.2.1 (NeoForge 1.21.1)

For multiplayer, update both the client and server to this release and use matching item registration settings in `item-registration.toml`. The network protocol is now version 28.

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

- **The Prime Mover** uses vanilla bow ammunition and enchantments, has 1,536 durability and can be repaired with gold ingots. As you draw, pale blue light connects the golden segments of its limbs. A sun disk forms at full draw.
- Arrows force targets back when they deal damage. Punch increases the distance. With Far Reach Malice, the farther the target travels, the more Direct Strike damage it takes. With Far Reach Witness, hitting a block deals Direct Strike damage based on the remaining distance.

## New Staff · The Lord's Delay

- The inventory icon shows **The Lord's Delay** in miniature. In first person, gold and blue arms cradle a violet crystal lit by starlight and dawn. The staff has a base attack speed of 1.0 in the main hand.
- In the Overworld, hold right-click with the staff in your main hand. The daylight cycle gradually accelerates, reaching 120 times normal speed after 8 seconds by default. Nearby crops, working blocks, mobs, projectiles and natural spawning also speed up. Local acceleration eases under heavy server load.
- When multiple modes are available, right-click the staff in your inventory to switch without losing upgrades or changing your selected focus. You cannot switch modes while casting.
- With Iron’s Spells ’n Spellbooks, use Scroll mode to cast scrolls. You can apply Upgrade Orbs at the Arcane Anvil in any mode. Scroll mode uses the same stance, casting interruption rules and mana bar settings as the mod’s own staves. It also supports the active spell icon.
- With Goety, switch to Focus mode to cast the spell of your selected focus and see its name, soul cost and other casting details in the staff tooltip.
- Holding right-click to speed up time raises the staff. Focus mode uses Goety’s wand and casting animations, fixing an issue where the staff blocked your view while casting.

## New Items · From the New World, Sea Salt Holiday, Impermanence and Treasure Beneath the Canopy

- **From the New World** stacks to 16. Look for it in select chests or buy it from expert clerics and wandering traders. Throw it to record a mob or eligible block type. Swap a recorded mob type with another mob, or a recorded block type with another eligible block. Individual mob data is lost in the exchange. Craft it with a spawn egg to record the mob directly, or with Mistletoe to begin incubation. An incubating item turns into the spawn egg of a mob it hits if one exists. Craft it with a water bucket to reset it.
- **Sea Salt Holiday** lets you walk on water and sneak to sink. Craft it with potions or Goety’s Witch’s Brew to collect distinct effects that increase damage and movement speed. Sneak-right-click while holding it to browse your collection. Add a water bucket to the recipe to remove matching effects, or craft it with a milk bucket to clear the collection.
- With Abyss Malice, collect enough harmful effects to inflict **Sea Salt Erosion** on nearby enemies. With Abyss Witness, collect enough beneficial effects to trigger **Holiday Carnival** when dealing damage. Each draws a random effect from the corresponding part of your collection.
- Wisps of teal fire sway on either side of **Impermanence**, and violet eyes glow beneath its white brim. Soul Gathering brings drops and experience orbs from your kills to your feet. Sneak-right-click while holding it to toggle. With Underworld Malice, Looting increases damage and the chance of finding treasure on your first hit against each target. With Underworld Witness, dealing damage briefly suppresses healing.
- The Looting bonus and healing suppression have moved from **Sun Chaser** to **Impermanence**. Sun Chaser retains fire and lava immunity, healing in lava, projectile and Raging Environment bonuses, invulnerability frame suppression and extra Direct Strike damage.
- A golden crystal hangs between two layers of drapery on **Treasure Beneath the Canopy**. It spawns mobs nearby, faster in darkness. Right-click with an empty hand to check its status or sneak-right-click to switch categories. Place it directly above a spawner to use that spawner’s mob type. This also works with spawners from Apothic Spawners. Spawner upgrades do not carry over. Redstone power pauses it. A comparator shows how close nearby mobs are to the limit. Break it by hand to recover it with its mode intact.
- Each item appears under its own theme in the Creative tab and has separate registration and acquisition switches. Maids can equip Impermanence and Sea Salt Holiday in their own bauble slots. Tooltips and catalog entries reflect your settings and installed integrations.

## Recipes and trades

- Place an Archer Pottery Sherd, a Bow and a Far Reach Stone in the smithing table, in that order, to make **The Prime Mover**. It keeps the bow’s custom name, enchantments and durability damage.
- For **The Lord's Delay**, place a Nether Star between two Gold Ingots in the top row and a Clock between two Echo Shards in the middle row. Put a Boundless Stone in the bottom center.
- To craft **Sea Salt Holiday**, place a Nautilus Shell above an Abyss Stone and Prismarine Crystals on each side of the stone. Place a Brewing Stand between two Glass Bottles in the bottom row.
- For **Impermanence**, place a Leather Cap between two Netherite Scraps in the top row. Put Black Dye, a Soul Lantern and White Dye across the middle row, with an Underworld Stone below the lantern.
- Craft four pieces of **Mistletoe** at a time. Place a Golden Apple in the center, Cobwebs above and below, Vines on either side and a flower in each corner. You can mix flower types.
- Master farmers may sell **Mistletoe** for a base price of 16 emeralds and a lead each, with four available per restock. Existing fixed offers convert to the new trade and retain their use counts.
- Journeyman fishermen may sell **Sea Pickles** for a base price of 2 emeralds each, with eight available per restock.
- **Sea in a Bottle** uses a vanilla smithing recipe visible in JEI. Place a Glass Bottle, a Heart of the Sea and a Boundless Essence in the template, base and addition slots, respectively.
- If you disable registration or built-in acquisition for an ingredient, **Everlasting Flower** substitutes Flowering Azalea for A Corner of Spring. **High Frequency Tremor** substitutes a Recovery Compass for Azrael and a Flourishing Stone for Immortal Bud. Recipe IDs stay the same.
- If you disable registration or built-in acquisition for Underground Velvet, use three Sculk blocks in the top row for **Treasure Beneath the Canopy**. If you disable either setting for Mistletoe, craft a blank **From the New World** with a Golden Apple to begin incubation.
- Fletchers accept Elytra in place of Icarus for **Sun Chaser** while Icarus is unavailable. Existing offers switch back when you enable Icarus and retain their use counts.
- Recipe advancements for Ancient Strange Tales, Immortal Bud, Liquefied Abundance and High Frequency Tremor follow the built-in acquisition switch for each result.

## Shiyi Catalogue and item artwork

- Status effect cards now show the effect icon beside the title. Glossary entries use tighter spacing. **The Lord's Delay** groups blocks and mobs with Acceleration Immunity by their source mod.
- **The Prime Mover** has separate entries for Forced Knockback and Remaining Knockback Distance. **From the New World** distinguishes Recording Immunity from Swap Immunity. **Icarus** and **Midnight Lafite** explain Clear Weather and Sky Access.
- See **Sea Salt Holiday** in the catalogue for the conditions, durations and cooldowns of its random effects. The cards for Sea Salt Erosion and Holiday Carnival describe what each status effect does.
- **Living Flesh** blinks and looks from side to side. Light travels outwards along the violet crystal edges of **Voice of the Stars**. **Free and Easy Wandering** has a new icon, and **The Little Prince** has a starlit paper plane icon and new flavor text.
- The blue-violet petals of **Everlasting Flower** unfurl in sequence. As light ripples across them, their tips turn the same jade green as the center.

## Combat balance and status effects

- Updated the defaults for Malice, Witness and items across the six aspects. Existing settings are preserved. The figures below apply to new configurations.
- **Solar Flame Erosion** now multiplies Fire Weakness by 2.5 at level I. At level II and above, the multiplier remains 10 times the effect level. **Sun Chaser** still clears the target’s invulnerability frames. Its Witness bonus deals 1% of the target’s maximum health as Direct Strike damage, at most once per second for each attacker and target pair.
- **The Prime Mover** now pushes targets up to 12 blocks. With Witness, a collision with a block deals extra Direct Strike damage equal to 0.6% of the target’s maximum health per block of unused knockback.
- With Deep Valley Witness, each **Azrael** roll has a 0.05% chance to execute the target and a 0.002% chance to execute the wearer. Each distinct effect collected by **Sea Salt Holiday** grants 1% damage and 0.5% movement speed. Sea Salt Erosion slows movement by 15% per level.
- Use `effects.toml` to set effect strength, damage reduction caps and visual settings. Existing settings for Mistletoe, Sea Salt Erosion, Visual Deprivation and Among All Things migrate automatically. Values already in the new file take priority. Backups are saved in a directory starting with `before-effect-split-`.
- Application conditions and durations stay under `aspects/`. Far Reach and Deep Valley still draw random beneficial effects from `pools/effects.toml`. The catalog shows the server’s effect settings.

## Exploration rewards and configuration

- Extra loot from the Abyss Witness now flies from the hook toward you like a regular catch.
- List harmful effect IDs in `cleanseBlacklist` in `aspects/far_reach.toml` to keep them. **Heaven’s Seamless Robe** skips those effects without counting them toward the removal limit. The list is empty by default.

- The default Flourishing structure pool includes the Celestial Jade Tree. The default Abyss pool includes the Mirage Dojo. When splitting legacy theme files, the upgrade updates only structure lists that exactly match their previous defaults. Custom lists and existing journeys stay unchanged.
- Sun Chaser’s damage bonus per Looting level transfers automatically to Impermanence. Any existing setting for Impermanence takes priority.
- Built-in random reward pools now use a total weight of 10,000 with unchanged drop rates. Offset an item's weight change against the empty entry to keep other chances intact.

- Desert pyramid and desert well archaeology give a 10% chance of Underworld Essence and Far Reach Essence respectively. Both common and rare trail ruins tables give a 10% chance of Deep Valley Essence.
- A Corner of Spring no longer appears in exploration loot. Jungle temples no longer offer Flourishing Essence or Holy Fool. Farmers no longer give Flourishing Essence to village heroes. End city and desert pyramid chests no longer contain Holy Fool. Nether fortress chests no longer contain Golden Age.
- Fishing treasure no longer includes Eki, The Fifty-three Stations of the Tokaido or Perfect Fluid. Shipwrecks no longer contain Perfect Fluid. Buried treasure and ocean ruin archaeology no longer yield Abyss Essence. You can still brush for Perfect Fluid in ocean ruins and the Mirage Dojo.
- Use [data packs](../structures.md) to change chest, block and single-roll rewards. Convert custom loot settings from the old `general.toml` to data packs.
- Exploration lists, Witness reward pools, random beneficial effect lists and their preset records move automatically to `pools/`. Trigger chances and item settings remain under `aspects/`. A Corner of Spring comes last in the Flourishing item section.

## Absorption

- Fixed an issue where **To Live Toward Death** could leave extra absorption hearts behind if applying a status effect failed.
- Fixed an issue where a failed status effect application could reduce the absorption cap twice.

## Mod integrations

- The [compatibility list](../compatibility.md) shows optional integrations by platform. The configuration guide lists preset sources and candidate counts.
- Scroll casting with **The Lord's Delay** and summon ownership checks support Iron’s Spells ’n Spellbooks 3.16.4, 3.16.5 and 4.0.0.
- Fixed a loss of health when releasing a stored maid before her accessories restored her maximum health. The default **Perfect Fluid** blacklist now includes the Monster Battle Device from Touhou Little Maid Personality.
- Updated the Youkai’s Homecoming effect presets and the L2 Complements enchantment blacklist. Golden Age no longer adds the Astral Fruit from Enigmatic Legacy Plus automatically. Existing entries are preserved.
