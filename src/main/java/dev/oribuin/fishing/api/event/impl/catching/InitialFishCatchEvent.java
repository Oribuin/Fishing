package dev.oribuin.fishing.api.event.impl.catching;

import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.FishingEvent;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.totem.Totem;
import org.bukkit.Bukkit;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class InitialFishCatchEvent extends FishingEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled;
    private int catchAttempts;

    /**
     * The first event in the thread when catching a custom fish, use this to modify the amount of catch attempts will be made in a single use of the rod
     *
     * @param who     The {@link Player} who caught the fish
     * @param wrapper The {@link FishEventWrapper} which stores all potentially relevant fishing data
     *
     * @see dev.oribuin.fishing.listener.FishListener#onFish(PlayerFishEvent) Where the event is called
     */
    public InitialFishCatchEvent(@NotNull Player who, @NotNull FishEventWrapper wrapper) {
        super(who, !Bukkit.isPrimaryThread(), wrapper);
        this.catchAttempts = 1;
    }

    public int getCatchAttempts() {
        return catchAttempts;
    }

    public void setCatchAttempts(int catchAttempts) {
        this.catchAttempts = catchAttempts;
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
