package dev.oribuin.fishing.api.event.impl.catching;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.FishingEvent;
import dev.oribuin.fishing.api.modifiers.CatchModifier;
import dev.oribuin.fishing.model.fish.Fish;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * This event is fired whenever the plugin attempts to generate a fish for a player.
 */
public class PreFishGenerateEvent extends FishingEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final List<Predicate<Fish>> conditions;
    private final List<CatchModifier<Double>> modifiers;
    private boolean cancelled;

    /**
     * Create a new FishGenerateEvent to be called when the plugin attempts to generate a fish for a player
     * <p>
     * The base chance is a random number between 0 and 100. Use {@link java.util.concurrent.ThreadLocalRandom#nextDouble(double)} to generate new numbers.
     *
     * @param who     The {@link Player} who is catching the fish
     * @param wrapper The {@link FishEventWrapper} wrapper for the event
     */
    public PreFishGenerateEvent(@NotNull Player who, @NotNull FishEventWrapper wrapper) {
        super(who, !Bukkit.isPrimaryThread(), wrapper);
        this.modifiers = new ArrayList<>();
        this.conditions = new ArrayList<>();
    }

    public List<CatchModifier<Double>> getModifiers() {
        return modifiers;
    }

    /**
     * Get the handlers for this event class
     *
     * @return The handlers for this event class
     */
    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Get the handlers for this event class
     *
     * @return The handlers for this event class
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Check if the event is cancelled
     *
     * @return If the event is cancelled
     */
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    /**
     * Set the event to be cancelled
     *
     * @param b If the event should be cancelled
     */
    @Override
    public void setCancelled(boolean b) {
        this.cancelled = b;
    }
}
