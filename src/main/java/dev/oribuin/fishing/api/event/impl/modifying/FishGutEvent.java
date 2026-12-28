package dev.oribuin.fishing.api.event.impl.modifying;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.FishingEvent;
import dev.oribuin.fishing.model.fish.ProcessedFish;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Create a new event for when a player guts a fish for the entropy
 */
public class FishGutEvent extends FishingEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull List<ProcessedFish> gutted;
    private final int baseEntropy;
    private int entropy;
    private boolean cancelled;

    /**
     * Creates a fish gutting event that listens for when a player has gutted a collection of fish
     *
     * @param who     The {@link Player} who gutted the fish
     * @param wrapper The {@link FishEventWrapper} which stores all potentially relevant fishing data
     * @param gutted  The list of {@link ProcessedFish} fish which are being gutted
     */
    public FishGutEvent(@NotNull Player who, @NotNull FishEventWrapper wrapper, @NotNull List<ProcessedFish> gutted) {
        super(who, false, wrapper);
        this.gutted = gutted;
        this.baseEntropy = this.gutted.stream().mapToInt(x -> x.tier().getGutEntropy() * x.amount()).sum();
        this.entropy = this.baseEntropy;
        
        // TODO: Apply gut modifiers to the outcome
    }


    public @NotNull List<ProcessedFish> getGutted() {
        return gutted;
    }

    public int getBaseEntropy() {
        return baseEntropy;
    }

    public int getEntropy() {
        return entropy;
    }

    public void setEntropy(int entropy) {
        this.entropy = entropy;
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
