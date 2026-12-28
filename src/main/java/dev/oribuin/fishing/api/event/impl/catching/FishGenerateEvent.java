package dev.oribuin.fishing.api.event.impl.catching;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.FishingEvent;
import dev.oribuin.fishing.model.fish.Fish;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * This event is fired whenever the plugin has finished generating a fish. This is used to override the output and fish quantity
 */
public class FishGenerateEvent extends FishingEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private @NotNull Fish generated;
    private int amount;
    private boolean cancelled;

    /**
     * Create a new FishGenerateEvent to be called when the plugin has finished generating a fish
     * <p>
     * The base chance is a random number between 0 and 100. Use {@link java.util.concurrent.ThreadLocalRandom#nextDouble(double)} to generate new numbers.
     *
     * @param who     The {@link Player} who is catching the fish
     * @param wrapper The {@link FishEventWrapper} wrapper for the event
     */
    public FishGenerateEvent(@NotNull Player who, @NotNull FishEventWrapper wrapper, @NotNull Fish generated, int amount) {
        super(who, !Bukkit.isPrimaryThread(), wrapper);
        this.generated = generated;
        this.amount = amount;
    }

    public @NotNull Fish getGenerated() {
        return generated;
    }

    public void setGenerated(@NotNull Fish generated) {
        this.generated = generated;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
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
