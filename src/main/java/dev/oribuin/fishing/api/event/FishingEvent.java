package dev.oribuin.fishing.api.event;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.fisher.Fisher;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Creates a new event type to reduce boilerplate for all custom fishing events
 */
public abstract class FishingEvent extends PlayerEvent {

    protected final FishEventWrapper wrapper;

    /**
     * Creates a new fishing event for the plugin
     *
     * @param player  The player who is running the event
     * @param wrapper The wrapper for all important data
     */
    public FishingEvent(@NotNull Player player, @NotNull FishEventWrapper wrapper) {
        super(player);
        this.wrapper = wrapper;
    }

    /**
     * Creates a new fishing event for the plugin
     *
     * @param player  The player who is running the event
     * @param async   whether the event is run asynchronously
     * @param wrapper The wrapper for all important data
     */
    public FishingEvent(@NotNull Player player, boolean async, @NotNull FishEventWrapper wrapper) {
        super(player, async);
        this.wrapper = wrapper;
    }

    /**
     * Get the overarching fish event wrapper for all custom fish events
     *
     * @return The fish event wrapper
     */
    public FishEventWrapper getWrapper() {
        return wrapper;
    }

    /**
     * Get the player as a fishing representation
     *
     * @return The player who ran the event as a fisher
     */
    public @NotNull Fisher getFisher() {
        return FishingPlugin.get().getDataManager().get(this.player.getUniqueId());
    }

    /**
     * The list of every {@link Augment} used in the event if applicable
     *
     * @return The list of augments and the level of the augment
     */
    public @NotNull Map<String, Augment> getAugments() {
        return this.wrapper.getAugments();
    }

    /**
     * The fishing rod the player is using for the event if applicable
     *
     * @return The fishing rod {@link ItemStack}
     */
    public @Nullable ItemStack getRod() {
        return this.wrapper.getRod();
    }

    /**
     * The fishhook entity the player is using to catch the fish
     *
     * @return The {@link FishHook} entity
     */
    public @Nullable FishHook getHook() {
        return this.wrapper.getHook();
    }

}
