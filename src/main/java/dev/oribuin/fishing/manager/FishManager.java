package dev.oribuin.fishing.manager;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishGenerateEvent;
import dev.oribuin.fishing.api.event.impl.catching.InitialFishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.PreFishGenerateEvent;
import dev.oribuin.fishing.api.modifiers.CatchModifier;
import dev.oribuin.fishing.config.impl.PluginMessages;
import dev.oribuin.fishing.config.impl.Settings;
import dev.oribuin.fishing.model.condition.ConditionRegistry;
import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.fish.Tier;
import dev.oribuin.fishing.model.fisher.Fisher;
import dev.oribuin.fishing.model.loot.LootRegistry;
import dev.oribuin.fishing.scheduler.PluginScheduler;
import dev.oribuin.fishing.storage.util.KeyRegistry;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static dev.oribuin.fishing.storage.util.KeyRegistry.STAT_ROD_CAUGHT;

/**
 * This class is responsible for loading all the tiers from the plugin's data folder and storing them in a map for easy access
 */
public class FishManager implements Manager {

    private final FishingPlugin plugin;
    private final Map<String, Tier> tiers;

    public FishManager(FishingPlugin plugin) {
        this.plugin = plugin;
        this.tiers = new HashMap<>();
    }

    /**
     * The task that runs when the plugin is loaded/reloaded
     *
     * @param plugin The plugin reloading
     */
    @Override
    public void reload(@NotNull FishingPlugin plugin) {
        File tierFolder = new File(this.plugin.getDataFolder(), "tiers");

        // Load all the tiers from the config files in the folder
        File[] content = tierFolder.listFiles();
        if (content == null) {
            FishUtils.createFile(this.plugin, "tiers", "bronze.yml");
            FishUtils.createFile(this.plugin, "tiers", "silver.yml");
            FishUtils.createFile(this.plugin, "tiers", "gold.yml");
            FishUtils.createFile(this.plugin, "tiers", "diamond.yml");
            FishUtils.createFile(this.plugin, "tiers", "platinum.yml");
            FishUtils.createFile(this.plugin, "tiers", "mythic.yml");
            content = tierFolder.listFiles();
        }

        if (content == null) return;

        for (File file : content) {
            if (file.isDirectory()) return; // we're not subdirectories
            if (!file.getName().endsWith(".yml")) return; // it's not a yml file

            Tier tier = new Tier(file).getConfigHandler().getConfig();

            if (tier.getFish() == null || tier.getFish().isEmpty()) {
                this.plugin.getLogger().warning("Tier file[" + file.getName() + "] does not have any fish located, This will be skipped");
                return;
            }

            // update the "tier" on all the fish & set tier name
            Map<String, Fish> current = new HashMap<>(tier.getFish());
            for (Map.Entry<String, Fish> entry : current.entrySet()) {
                entry.getValue().setName(entry.getKey().toLowerCase());
                entry.getValue().setTier(tier.getName().toLowerCase());
            }

            tier.setFish(current);
            this.tiers.put(tier.getName().toLowerCase(), tier);
        }

        // Register all the fish into the plugin
        this.getAllFish().forEach(fish -> {
            Tier tier = fish.getTierInstance();
            Placeholders.Builder placeholders = Placeholders.builder();
            placeholders.addAll(fish.getPlaceholders());
            placeholders.addAll(fish.getTierInstance().getPlaceholders());

            LootRegistry.register(
                    "fish_" + fish.getName().toLowerCase(),
                    () -> tier.getItem().merge(fish.getConstruct()),
                    placeholders::build,
                    stack -> stack.editMeta(itemMeta -> {
                        List<String> lore = new ArrayList<>(fish.getDescription());
                        lore.addAll(tier.getItem().getLore());

                        itemMeta.lore(
                                lore.stream()
                                        .map(s -> FishUtils.kyorify(s, placeholders.build()))
                                        .toList()
                        );

                        // Register the fish type
                        PersistentDataContainer container = itemMeta.getPersistentDataContainer();
                        container.set(KeyRegistry.FISH_NAME, fish.getName());
                        container.set(KeyRegistry.FISH_TYPE, fish.getTier());

                    }));
        });
        this.plugin.getLogger().info("Loaded a total of [" + this.tiers.size() + "] tiers with [" + this.getAllFish().size() + "] fish");
    }

    /**
     * The task that runs when the plugin is disabled, usually takes priority over {@link Manager#reload(FishingPlugin)}
     *
     * @param plugin The plugin being disabled
     */
    @Override
    public void disable(@NotNull FishingPlugin plugin) {
        for (Tier tier : new HashMap<>(this.tiers).values()) {
            tier.getConfigHandler().unload();
        }

        this.tiers.clear();
    }


    /**
     * Catch a new type of fish
     *
     * @param event The catching event
     */
    public void catchNewFish(@NotNull PlayerFishEvent event, @NotNull FishEventWrapper wrapper) {
        // If caught no fish, do nothing
        List<Fish> caught = new ArrayList<>();
        InitialFishCatchEvent catchEvent = new InitialFishCatchEvent(event.getPlayer(), wrapper);

        // Run the augments onInitialCatch method
        catchEvent.callEvent();
        wrapper.handleEvent(catchEvent);

        // Cancel the event if it is cancelled
        if (catchEvent.isCancelled()) return;

        for (int i = 0; i < catchEvent.getCatchAttempts(); i++) {
            Fish generated = this.generateFish(wrapper);
            if (generated == null) continue;

            // Call the event to modify the amount of fish being caught, maybe merge into FishManager#generateFish

            FishGenerateEvent generateEvent = new FishGenerateEvent(event.getPlayer(), wrapper, generated, 1);
            generateEvent.callEvent();
            wrapper.handleEvent(generateEvent);

            if (generateEvent.isCancelled()) continue;
            for (int count = 0; count < generateEvent.getAmount(); count++) caught.add(generated);
        }

        // Add the fish into the player inventory
        float naturalExp = event.getExpToDrop();
        int newFishExp = 0;
        int newEntropy = 0;

        for (Fish fish : caught) {
            if (fish == null) continue;

            FishCatchEvent fishCatchEvent = new FishCatchEvent(event.getPlayer(), wrapper, fish);
            fishCatchEvent.setNaturalExp(naturalExp); // Set the base experience gained
            fishCatchEvent.callEvent(); // call through bukkit

            // Run the augments onInitialCatch method
            wrapper.handleEvent(fishCatchEvent);
            if (fishCatchEvent.isCancelled()) continue; // If the event is cancelled, do nothing

            // Use the event values because they could have been modified
            naturalExp += fishCatchEvent.getNaturalExp();
            newFishExp += fishCatchEvent.getCatchExp();
            newEntropy += fishCatchEvent.getCatchEntropy();

            // Tell the player they caught a fish
            this.givePlayerFish(fish, event.getPlayer(), wrapper.getHook().getLocation());
        }

        Fisher fisher = this.plugin.getDataManager().get(event.getPlayer().getUniqueId());
        if (fisher == null) return;

        // Append the new exp and entropy to the player
        event.setExpToDrop((int) naturalExp);
        fisher.setExperience(fisher.getExperience() + newFishExp);
        fisher.setEntropy(fisher.getEntropy() + newEntropy);
        // TODO: increase fisher's total statistics

        // Increase fishing rod statistics
        if (Settings.get().isRodStatistics() && wrapper.getRod() != null) {
            this.plugin.getRodManager().incrementStatistic(
                    wrapper.getRod(),
                    STAT_ROD_CAUGHT,
                    caught.size()
            );
        }

        // Level up the player if they have enough experience
        if (fisher.canLevelUp()) {
            fisher.levelUp(); // Level up the player

            this.plugin.getDataManager().saveUser(fisher); // Save the player data on levelup
            PluginMessages.get().getLevelUp().send(fisher, "level", fisher.getLevel()); // Tell the player they leveled up
        }
    }

    /**
     * Attempt to generate a new fish for the player
     *
     * @param wrapper The event wrapper
     */
    public @Nullable Fish generateFish(@NotNull FishEventWrapper wrapper) {
        PreFishGenerateEvent generateEvent = new PreFishGenerateEvent(wrapper.getPlayer(), wrapper);
        generateEvent.callEvent();
        wrapper.handleEvent(generateEvent);
        if (generateEvent.isCancelled()) return null;

        double random = ThreadLocalRandom.current().nextDouble(0, 1);

        // region Modify the tier chances with event modifiers
        Map<Tier, Double> tierChances = new HashMap<>();
        for (Tier tier : this.tiers.values()) {
            double modifier = 0.0;

            // TODO: Allow modifiers to stack multiplicative or diminishingly: x2 + + x1.0 + x0.5 = x3.5 vs x2 + x2 + x1 + x0.5 = x2.75
            for (CatchModifier<Tier> catchModifier : generateEvent.getModifiers()) {
                if (!generateEvent.isModifierAccepted(tier)) continue;
                modifier += catchModifier.getIncrease(); // todo: sort modifiers by highest increase, config option whether it should be multiplicative or diminishing
            }

            // TODO: Make ModifyTargets.CATCH_LUCK actually increase this instead of doing it manually
            double tierChance = tier.getChance() / 100; // e.g. 60.0% -> 0.6%
            double chance = Math.min(1.0, tierChance + tierChance * modifier);
            tierChances.put(tier, chance);
        }
        // endregion
        // region Check whether the player has caught within that tier rarity and select a random fish
        List<Map.Entry<Tier, Double>> rarestTiers = tierChances.entrySet()
                .stream()
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .toList();

        for (Map.Entry<Tier, Double> entry : rarestTiers) {
            if (random > entry.getValue()) continue; // no fish for you

            List<Fish> available = new ArrayList<>(entry.getKey().getFish().values());
            available.removeIf(x -> !ConditionRegistry.check(x, wrapper));
            if (available.isEmpty()) continue;

            // TODO: Specific fish catch modifiers (split chance = size / 100)
            return available.get(FishUtils.RANDOM.nextInt(available.size()));
        }
        // endregion
        return null;
    }


    /**
     * Provides the player with a physical fish and gives them entropy, fishing experience.
     *
     * @param target  The target to receive the reward for the fish
     * @param wrapper Additional information with augments
     * @param fish    The fish to be rewarded to the player
     */
    public void rewardPlayer(@NotNull Player target, @NotNull FishEventWrapper wrapper, @NotNull Fish fish) {
        Fisher fisher = this.plugin.getDataManager().get(target.getUniqueId());
        if (fisher == null) return;

        this.givePlayerFish(fish, target, wrapper.getHook() != null ? wrapper.getHook().getLocation() : target.getLocation());
    }

    /**
     * Give the player a fish item, mimicking the catch animation if enabled. If no hook location is provided
     * all fish will be dropped directly in the player's inventory (dropped if full)
     * <p>
     * This will not provide the player with entropy or fishing experience.
     *
     * @param fish   The fish to give the player
     * @param target The target receiver of the fish
     * @param hook   The position the fish should fly from (if enabled)
     *
     * @see #rewardPlayer(Player, FishEventWrapper, Fish) To give the player the fish and catch rewards
     */
    public void givePlayerFish(@NotNull Fish fish, @NotNull Player target, @Nullable Location hook) {
        ItemStack resultItem = fish.buildItem();
        PluginMessages.get().getCaughtFish().send(target, "item", resultItem.displayName());

        // Give the fish to the player
        PluginScheduler.get().runTaskAtLocation(target.getLocation(), () -> {
            if (Settings.get().isInstantLootPickup() || hook == null) {
                target.give(List.of(resultItem), true);
            } else {
                Item item = target.getWorld().dropItem(hook, resultItem);
                Location playerLoc = target.getLocation().toCenterLocation();
                double x = playerLoc.getX() - item.getLocation().getX();
                double y = playerLoc.getY() - item.getLocation().getY();
                double z = playerLoc.getZ() - item.getLocation().getZ();
                Vector motion = new Vector(x * 0.1, y * 0.1 + Math.sqrt(Math.sqrt(x * x + y * y + z * z)) * 0.08, z * 0.1);
                item.setPickupDelay(10); // totems might want to intercept this :)
                item.setVelocity(motion);
            }
        });
    }

    /**
     * Selects a tier based on the chance number provided by the player, this will return the tier
     * <p>
     * This will prioritise the rarest tier first, up to the most common tier. This way it won't almost always return the lowest rarity
     *
     * @param chance The chance of obtaining the fish
     *
     * @return The quality of fish that can be provided, or null if no tier was selected
     *
     * @see FishGenerateEvent to see how this is used in the plugin
     */
    @Nullable
    public Tier selectTier(double chance) {
        List<Tier> tiers = new ArrayList<>(this.tiers.values());
        tiers.sort(Comparator.comparingDouble(Tier::getChance)); // sort by chance
        Collections.reverse(tiers); // Put highest rarity first

        // Select the new fish :3
        return tiers.stream()
                .filter(x -> chance <= x.getChance())
                .findFirst()
                .orElse(null);
    }

    /**
     * Pull a reference to a cached tier based on the unique key provided
     * <p>
     * Used to get the tier from a fish or other classes
     *
     * @param key The identifier of the tier
     *
     * @return The {@link Tier} from the key
     */
    public Tier getTier(String key) {
        return this.tiers.get(key);
    }

    /**
     * Get a fish from all tiers based on the fish identifier provided
     *
     * @param key The identifier of the fish
     *
     * @return The fish instance, which are cached in the tier object
     *
     * @see Tier#getFish() for all the fish caches
     */
    public @Nullable Fish getFish(String key) {
        return this.tiers.values().stream()
                .map(x -> x.getFish().get(key))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    /**
     * Check whether an itemstack is a fish
     *
     * @param stack The stack to check
     *
     * @return Whether the item is a fish
     */
    public boolean isFish(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        PersistentDataContainerView container = stack.getPersistentDataContainer();
        return container.has(KeyRegistry.FISH_NAME.key());
    }

    /**
     * Get a fish from an itemstack
     *
     * @param stack The stack
     *
     * @return The resulting fish if available
     */
    @Nullable
    public Fish getFish(@NotNull ItemStack stack) {
        if (!stack.hasItemMeta()) return null;

        PersistentDataContainer container = stack.getItemMeta().getPersistentDataContainer();
        String name = container.get(KeyRegistry.FISH_NAME);
        String tierName = container.get(KeyRegistry.FISH_TYPE);
        if (name == null || tierName == null) return null;

        Tier tier = this.getTier(tierName);
        if (tier == null) return null;

        return tier.getFish().get(name);
    }

    /**
     * Get every single fish in the entire plugin from all the tiers
     *
     * @return All the fish from all the tiers
     */
    public List<Fish> getAllFish() {
        List<Fish> fish = new ArrayList<>();
        this.tiers.values().forEach(x -> fish.addAll(x.getFish().values()));
        return fish;
    }

    /**
     * @return All the stored tiers in the plugin
     */
    public Map<String, Tier> getTiers() {
        return this.tiers;
    }


}
