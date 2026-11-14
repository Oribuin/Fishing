package dev.oribuin.fishing.model.condition.impl;

import dev.oribuin.fishing.model.condition.CatchCondition;
import dev.oribuin.fishing.model.fish.Fish;
import org.bukkit.Statistic;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.meta.Comment;

public class StatisticCondition extends CatchCondition {

    @Comment("The statistic the player that needs to be met")
    private Statistic statistic = null;

    @Comment("The required number of times that statistic has been incremeneted.")
    private int amount = 1;

    /**
     * Check if the player meets the condition to catch the fish or not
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
        return player.getStatistic(statistic) >= this.amount;
    }

}