# Fishing by Ori

my fishing plugin with custom augments, totems, mods and blah blah blah

## Please support PyroTempus

First note is **please support and purchase** [PyroFishing by PyroTempus](https://www.spigotmc.org/resources/pyrofishingpro-1-14-x-1-21-x-1-fishing-plugin-new-tournament-rework.60729/), He deserves credit and praise for the initial project concept and many of the initial ideas presented.

## Why?

While working at CraftYourTown in Dec. 2025, I found myself frustrated with the way that PyroFishingPro worked on the server.
Since that day, I decided to create my own version of the plugin, that aimed to be free of the barriers that I felt within the plugin.

This is one of my biggest projects to date, and I was very excited to create something to this scale along with any challenges that were presented.
****

## Plugin Requirements

This plugin will always be compiled against the latest Paper API Versions (as of writing, its 26.3) with no goal in supporting anything lower than latest. this is because I want to be stubborn and defiant, and because their api changes go hard.

Folia is also supported too :)

## Resource Pack

This plugin has a resource pack available within the `/resources/` folder within the plugin. This resource pack does not apply by default.

**Artists**

- [MythicSloth](https://pixelsloth.net/) - Created the icons used for totem upgrades

## Future Features/Ideas

a bunch of stuff I do want to add :3

### Augments

Augments can be applied to fishing rods to grant them unique buffs to aid the user in catching additional fish, These augments will take up slot capacities on the fishing rod depending on how far the augment has been upgraded.

If an augment is applied to a rod and causes the slot capacity to be exceeded, It will not be allowed on the rod (If a player manages to apply an augment that exceeds the capacity, The augment cannot be used)

Augments could be assigned a category (entropy boost, catch rate, catch frequency, experience boost) and have a defined limit of augments via category. This would create a more limited and clearly defined meta and less "build" variety, at the cost of being more easily balanceable (Not stacking tons of one boost at once)

#### Augment Ideas

- Biome Blend (Chance to ignore biome restrictions)
- Enlightened (Increases the fisher experience gained while catching fish)
- Failure (Meme Augment; Strikes the player with lightning when they miss their augment)
- Fine Slicing (Increases the entropy gained from gutting a fish)
- Genius (Increases the minecraft experience gained from catching fish)
- Frenzy (While the weather is sunny, allows the user to catch multiple fish at once)
- Indulge (Chance to increase the player's saturation level)
- Make It Rain (Chance to rain multiple fish on the player at once)
- Rain Dance (While the weather is raining, allows the user to catch multiple fish at once)
- Thunder (Chance to strike water causing all fish to be electrified, increasing sell value for a period of time)

****
**Seasonal Augment Ideas**

Certain augments could be limited to seasonal events, This will need more dedicated, community oriented, events that are both intuitive and widely customisable to allow servers to dictate duration and balance.

Seasonal based events can be quite restrictive and grant players "fomo", or be quite punishing to servers that by necessity reset frequently (Skyblock/Factions servers primarily). 

- Spring Bloom (Consecutive low rarity fish catches grant you higher rarity fish luck)
- April Showers (Increase entropy earned from fish caught in rain)
- Four-Leaf Clover (Small chance to quadruple entropy from catch)
- Pollination (Catching High Rarity fish grants nearby players a temporary luck boost)
- Lotus Blossom (Occasionally spawns floating lotus that grants temporary fish luck boost)
- After the rain (Grants fish catch luck for 5 minutes after rainfall)

#### Thank you Atari for the ideas and names

### Totem

Totems are entities placed by players to provide a buff to nearby users while activated. Totems have a limited range, duration and cooldown along with several upgrades which are obtained by levelling up the totem and spending entropy.

#### Upgrade Ideas

- Gravity Well (Pulls nearby items towards the totem)
- Torrent (Increased By Speed by adding fake rain)

### Skills

passive upgrades for the players

### Boss Ideas

- a very strong frog........... plague+poison
- the literal kraken USE SCALE MODIFIER!!!!!!!!
- turtle boss

### Custom Fishing Rods

Fishing rods have a designated amount of slots in their capacity, allowing them to have mod modification slots on them. Rods could be levelled up by catching fish potentially or crafted upgrades

### Fishing Tribes

Tribes could work similar to fishing parties, could either be server defined or player created

- Tribes fishing in proximity gain additional buffs, similar to fishing parties (Entropy, Experience, Catch Rate & Luck Rate, etc)
- Tribes could have to challenge each other for buffs / stuff
- Fishing near enemy tribes could either debuff people, or, more interestingly; Spawn a boss that each tribe has to fight over to gain the rewards for
    - Triggering boss events requires at least 3 players per tribe
- Tribes could select their unique path for the server, whether they want more entropy, better luck, better boss spawn rates, etc
- Standing within each tribe, the more you contribute to the tribe, the more buffs you get, encouraging players to commit to one tribe
- Joining a tribe has a (server defined) level requirement
- (If tribes are player created) Limit to users per tribe starts at ~5, As tribe level increases, new member slots are unlocked
- Totem buffs are limited to the owner's tribe members

**Tribe Boost Seasons**

The tribe that fishes the most/reaches a certain goal in that season gains a boost (like +20% experience).

- Players cannot switch their tribe mid-season
- Duration of each season should be server defined along with cooldown

#### Thank you Ernestyn for the initial idea

### Fishing Pets

A floating buff that follows the player that can be upgraded, showcased, customised and provides unique buffs to the fisher of various different types.

- Pets must be fed to maintain their active buff, "fuel" should be reduced while the pet is being used
- Pets should be a rare drop from custom mobs (kraken maybe...?)
- Pets could have a happiness level that decreases when a caught pet is underutilised
- Pets could have meal preferences for certain fish quality. (Fish cost should be relative to the buff)

**Potential Buffs**

- Reduces the time between each catch
- Increases the rarity of the caught fish
- Increases drop rate of custom mob loot (not including bosses because that would be busted)

#### Thank you Ernestyn for the initial idea

****

### What are your frustrations with PyroFishingPro?

- It's a closed source, heavily obfuscated plugin with little to no API Available (A whole 3 events).
    - `TournamentStartEvent` - Provides you with the name of the tournament in the form of a string; No enum or additional information provided such as duration
    - `TournamentEndEvent` - Provides you with the name of the tournament (see above), and tells you the "winners" and their score in the form of a `Map<String, Number> scores` map. Winners must be calculated by your plugin independently
    - `PyroFishCatchEvent` - Provides you with the Player, Fish Tier, The Fish **Number**, Whether "hotspot" was used and the itemstack given. No additional information such as augments, active totems, whether it was party fishing.
    - Things missing from the API: Anything about totems, augments, skills, statistics, **entropy**, bag content, current bait statistics, deliveries. Basic events such as Fish Gutting, Selling and actually anything.
- Several features that are not finished would be pushed into production builds
    - If your plugin is on several large servers/networks, You should be utilising branches and not publishing unfinished content onto official releases with no warning. Git has branches for a reason... use them
- Certain augments are not available outside seasonal events which makes refunding lost/broken fishing rods difficult (This is due to the developer not wishing for servers to sell them outside Crabmas)
    - Buyers of the plugin would sell "Crabmas" Augments outside the event. A decision was made to where this is no longer possible, Allegedly due to Pyro personally disliking people doing that.
    - If it's true, I don't agree with policing how features of your plugin is utilised where it doesn't concern or impact you.
    - The infamous, anticipated and despised event "Crabmas" is being changed to fit the new festivals system, Which is fine however server owners cannot opt out of this change if they wanted future fixes.
    - Personally, I imagine the new festivals will be released without any server-side configuration or balance options
    - **Admin Note** - Run the command below, apply the firework star to a basic rod & then strip augments. You should now have a regular snow globe augment that you should probably keep in supply somewhere in case you need it.
    - `/minecraft:give @p firework_star[custom_data={PublicBukkitValues:{"pyrofishingpro:augment":"SNOW_GLOBE"}}]`
    - `/minecraft:give @p player_head[custom_data={PublicBukkitValues:{"pyrofishingpro:frostshell-charm-activated":1,"pyrolib:item-blocker-all":0}}]`
- Some balance and features is at the developer's mercy; granting little agency to the server owners/developers over what happens on their server
    - What If I want new augments, skills, totem upgrades?
    - What if I want a community totem for use?
    - What if I want new rarities for each fish and more conditions?
    - What if I wanted to make the process of catching fish into a minigame?
    - What if I wanted to add additional loot and mobs within the plugin?
    - What if I wanted to add more seasonal events aside from Crabmas?
    - What if I wanted to change the duration or balance of a seasonal event?
    - What if I wanted to add a new mob caught via fishing, similar to crabs?
    - What if I want to do complete overhaul of \<insert feature here>?
- Crabmas event orbs have not been updated to accurately represent the functionality of the event
- Changes made to the plugin presently and beyond are AI Generated/Vibe Coded
- `"This purchase is for one server or network and cannot be used on multiple servers."` is cringe lol

**On a more direct note: Pyro, You've got a wonderful plugin here, but for whatever reason, you do not grant space for your project to grow beyond your own ability and ideas. I understand having your own vision for something you've dedicated a lot of time into, but you have to place trust in your community to be able to help your vision or their own.**

****
