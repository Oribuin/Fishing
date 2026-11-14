package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.ConditionCheckEvent;
import dev.oribuin.fishing.api.event.impl.FishCatchEvent;
import dev.oribuin.fishing.api.event.impl.FishGenerateEvent;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.condition.impl.BiomeCondition;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

/**
 * When a player catches a fish, there is a chance to ignore the biome restrictions.
 *
 * @see dev.oribuin.fishing.model.condition.impl.BiomeCondition Where the condition is checked
 */

@ConfigSerializable
public class AugmentBiomeBlend extends Augment {

    @Comment("The required formula for the augment to trigger")
    private String formula = "<level> * 0.15";

    /**
     * Create a new type of augment with a name and description.
     * <p>
     * Augment names must be unique and should be in snake_case, this will be used to identify the augment in the plugin, once implemented it should not be changed.
     */
    public AugmentBiomeBlend() {
        super("biome_blend", "<gray>When a player catches a fish, there is", "<gray>a chance to ignore the biome restrictions.");

        this.setMaxLevel(3);
        this.registerListener(ConditionCheckEvent.class, this::onConditionCheck);
    }

    /**
     * The functionality provided when the plugin checks if a player could catch a fish. Use this to modify the outcome of the check
     * <p>
     * Use {@link ConditionCheckEvent#result(boolean)} change the result of the condition check
     * Use {@link FishGenerateEvent#addIncrease(double)} to change the chances of catching a fish
     *
     * @param event The event that was called when the fish was gutted
     */
    @Override
    public void onConditionCheck(@NotNull ConditionCheckEvent event) {
        if (!(event.getCondition() instanceof BiomeCondition)) return;

        if (this.random.nextDouble(100) <= this.getChance()) return;

        event.result(true);
    }

    /**
     * The functionality provided when a player has finished catching a fish, Use this to modify the rewards given to the player once caught
     * <p>
     * Use {@link FishCatchEvent#setCatchEntropy(int)} to change the entropy received
     * <p>
     * Use {@link FishCatchEvent#setNaturalExp(float)} to change the minecraft experience received
     * <p>
     * Use {@link FishCatchEvent#setCatchExp(int)} to change the fishing experience received
     *
     * @param event The event that was called when the fish was caught
     */
    @Override
    public void onFishCatch(@NonNull FishCatchEvent event) {
        super.onFishCatch(event);

    }

    /**
     * Get the chance of the biome being increase
     *
     * @return The existing
     */
    private double getChance() {
        Placeholders placeholders = Placeholders.of("level", level);
        return FishUtils.evaluate(placeholders.applyString(this.formula));
    }

    /**
     * All the placeholders that can be used when displaying information about the augment
     *
     * @return The {@link Placeholders} for the augment
     */
    @Override
    public @NotNull Placeholders getPlaceholders() {
        return Placeholders.builder(super.getPlaceholders())
                .add("chance", this.getChance())
                .build();
    }

}
