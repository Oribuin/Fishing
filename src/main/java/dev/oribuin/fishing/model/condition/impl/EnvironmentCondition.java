package dev.oribuin.fishing.model.condition.impl;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.impl.catching.ConditionCheckEvent;
import dev.oribuin.fishing.model.condition.CatchCondition;
import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.util.Placeholders;
import org.bukkit.World.Environment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.ArrayList;
import java.util.List;

/**
 * A condition that is checked when a player is trying to catch a fish
 * <p>
 * First, {@link CatchCondition#shouldRun(Fish)} is called to check if the fish has the condition type
 * If the fish has the condition type, {@link CatchCondition#check(Fish, Player, ItemStack, FishHook)} is called to check if the player meets the condition to catch the fish
 *
 * @see dev.oribuin.fishing.model.condition.ConditionRegistry#check(Fish, FishEventWrapper)  to see how this is used
 */
@ConfigSerializable
public class EnvironmentCondition extends CatchCondition {

    @Comment("The required environments for a fish to be caught (Normal, Nether, The_End)")
    private List<Environment> environments = new ArrayList<>();

    /**
     * Decides whether the condition should be checked in the first place,
     * <p>
     * This is to prevent unnecessary checks on fish that don't have the condition type.
     *
     * @param fish The fish to check for
     *
     * @return true if the fish has the condition applied. @see {@link CatchCondition#check(Fish, Player, ItemStack, FishHook)} for the actual condition check
     */
    @Override
    public boolean shouldRun(@NotNull Fish fish) {
        return this.enabled && !this.environments.isEmpty();
    }

    /**
     * Check if the player meets the condition to catch the fish or not, Requires {@link CatchCondition#shouldRun(Fish)} to return true before running
     * <p>
     * To see how this is used, check {@link dev.oribuin.fishing.model.condition.ConditionRegistry#check(Fish, FishEventWrapper)}
     * <p>
     * All conditions are passed through {@link ConditionCheckEvent} to overwrite the result if needed
     *
     * @param fish   The fish the player is trying to catch
     * @param player The player to check
     * @param rod    The fishing rod the player is using
     * @param hook   The fishhook the player is using
     *
     * @return Results in true if the player can catch the fish
     */
    @Override
    public boolean check(@NotNull Fish fish, @NotNull Player player, @NotNull ItemStack rod, @NotNull FishHook hook) {
        return this.environments.contains(hook.getLocation().getWorld().getEnvironment());
    }

    /**
     * All the placeholders that can be used in the configuration file for this configurable class
     *
     * @return The placeholders
     */
    @Override
    public Placeholders getPlaceholders() {
        List<String> environments = this.environments.stream()
                .map(x -> x.name().toLowerCase().replace("_", " "))
                .toList();

        return Placeholders.of(
                "environments",
                this.environments.isEmpty() ? "All" : String.join(", ", environments)
        );
    }

}
