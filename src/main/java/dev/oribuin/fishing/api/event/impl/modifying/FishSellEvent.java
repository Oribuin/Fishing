package dev.oribuin.fishing.api.event.impl.modifying;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.FishingEvent;
import dev.oribuin.fishing.model.fish.ProcessedFish;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class FishSellEvent extends FishingEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull List<ProcessedFish> sold;
    private final double baseMoney;
    private double money;
    private boolean cancelled;
    
    /**
     * Creates a fish selling event that listens for when a player has sold a collection of fish
     *
     * @param who     The {@link Player} who sold the fish
     * @param wrapper The {@link FishEventWrapper} which stores all potentially relevant fishing data
     * @param sold  The list of {@link ProcessedFish} fish which are being sold
     */
    public FishSellEvent(@NotNull Player who, @NotNull FishEventWrapper wrapper, @NotNull List<ProcessedFish> sold) {
        super(who, false, wrapper);
        this.sold = sold;
        this.baseMoney = this.sold.stream().mapToDouble(x -> x.tier().getSellMoney() * x.amount()).sum();
        this.money = baseMoney;

        // TODO: Apply sell modifiers to the outcome
    }

    public @NotNull List<ProcessedFish> getSold() {
        return sold;
    }

    public double getBaseMoney() {
        return baseMoney;
    }

    public double getMoney() {
        return money;
    }

    public void setMoney(double money) {
        this.money = money;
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
