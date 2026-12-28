package dev.oribuin.fishing.api.event.type;

import dev.oribuin.fishing.api.event.impl.catching.ConditionCheckEvent;
import dev.oribuin.fishing.api.event.impl.catching.FailCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishBiteEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishGenerateEvent;
import dev.oribuin.fishing.api.event.impl.catching.InitialFishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.PreFishGenerateEvent;
import dev.oribuin.fishing.api.event.impl.catching.RodCastEvent;
import dev.oribuin.fishing.api.event.impl.modifying.FishGutEvent;
import org.jetbrains.annotations.NotNull;

/**
 * A global list of methods that can be used to modify all the relevant events in the plugin
 * <p>
 * This is to be used as a template reference for all augments, skills and other classes that need to modify the fish events
 */
@SuppressWarnings("unused")
public interface FishingEvents {

    /**
     * The functionality provided when a player is first starting to catch a fish.
     * <p>
     * This is used to start the fishing process and determines the potential outcome.
     *
     * @param event The event that was called when the fish was caught
     */
    default void onInitialCatch(@NotNull InitialFishCatchEvent event) {
    }

    /**
     * The functionality provided when the plugin is generating a fish. Use this to modify catch rates for the fish
     *
     * @param event The event that was called when the fish is being modified
     */
    default void onPreFishGenerate(@NotNull PreFishGenerateEvent event) {
    }

    /**
     * The functionality provided when a fish has been generated. Use this to modify the output fish
     *
     * @param event The event that was called when the fish was generated
     */
    default void onFishGenerate(@NotNull FishGenerateEvent event) {
    }

    /**
     * The functionality provided when a player has caught a fish and is given the fish, entropy and other rewards.
     * <p>
     * This event can fire multiple times per fish the player caught
     *
     * @param event The event that was called when the fish was caught
     */
    default void onFishCatch(@NotNull FishCatchEvent event) {
    }

    /**
     * The functionality provided when a player has gutted a fish for rewards
     *
     * @param event The event that was called when the fish was gutted
     */
    default void onFishGut(@NotNull FishGutEvent event) {
    }

    /**
     * The functionality provided when the plugin checks if a player could catch a fish. Use this to modify the outcome of the check
     * <p>
     * Use {@link ConditionCheckEvent#setResult(boolean)} change the result of the condition check
     * Use {@link FishGenerateEvent#addIncrease(double)} to change the chances of catching a fish
     *
     * @param event The event that was called when the fish was gutted
     */
    default void onConditionCheck(@NotNull ConditionCheckEvent event) {
    }

    /**
     * The functionality provided when a fish bites the rod before it is caught
     *
     * @param event The fishing event
     */
    default void onFishBite(@NotNull FishBiteEvent event) {
    }

    /**
     * The functionality provided when a fish bites the rod before it is caught
     *
     * @param event The fishing event
     */
    default void onCastRod(@NotNull RodCastEvent event) {
    }

    /**
     * The functionality provided when a player misses a fishing rod
     *
     * @param event The fishing event
     */
    default void onFailCatch(@NotNull FailCatchEvent event) {
    }


}
