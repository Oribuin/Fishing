package dev.oribuin.fishing.model.fish;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record ProcessedFish(
        @NotNull Fish fish,
        @NotNull Tier tier,
        int amount,
        @NotNull ItemStack stack
) {

}