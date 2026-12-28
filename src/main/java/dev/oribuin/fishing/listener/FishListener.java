package dev.oribuin.fishing.listener;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.api.event.FishEventWrapper;
import dev.oribuin.fishing.api.event.impl.catching.FailCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishBiteEvent;
import dev.oribuin.fishing.api.event.impl.catching.FishGenerateEvent;
import dev.oribuin.fishing.api.event.impl.catching.RodCastEvent;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.totem.Totem;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Supplier;

public class FishListener implements Listener {

    private final FishingPlugin plugin;

    public FishListener(FishingPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        if (event.getHand() == null) return;

        ItemStack hand = event.getPlayer().getInventory().getItem(event.getHand());
        Map<String, Augment> augments = this.plugin.getAugmentManager().getAugments(hand);
        Totem nearby = this.plugin.getTotemManager().getClosestActive(event.getHook().getLocation());

        FishEventWrapper eventWrapper = new FishEventWrapper(
                event.getPlayer(),
                event.getHook(),
                hand,
                event.getHand(),
                augments,
                nearby
        );

        // TODO: Have rod rarity impact bites hm
        switch (event.getState()) {
            case FISHING -> this.handleCustomEvent(
                    () -> new RodCastEvent(event.getPlayer(), eventWrapper),
                    eventWrapper,
                    event
            );
            case BITE -> this.handleCustomEvent(
                    () -> new FishBiteEvent(event.getPlayer(), eventWrapper),
                    eventWrapper,
                    event
            );
            case FAILED_ATTEMPT,
                 REEL_IN -> // failed_attempt is so inconsistent, reel in means they didn't catch anything
                    this.handleCustomEvent(
                            () -> new FailCatchEvent(event.getPlayer(), eventWrapper),
                            eventWrapper,
                            event
                    );
            case CAUGHT_FISH -> this.catchNewFish(event, eventWrapper);
        }

    }

    /**
     * Handle a custom fishing event by passing it through the fish event wrapper & bukkit
     *
     * @param supplier  The supplier for the event
     * @param wrapper   The event wrapper
     * @param fishEvent The fishing event it probably stems from
     * @param <T>       THe type of event
     */
    private <T extends Event> void handleCustomEvent(@NotNull Supplier<@NotNull T> supplier, @NotNull FishEventWrapper wrapper, @NotNull PlayerFishEvent fishEvent) {
        T event = supplier.get();
        event.callEvent();
        wrapper.handleEvent(event);

        // If the called event is cancelled
        if (event instanceof Cancellable cancellable) {
            fishEvent.setCancelled(cancellable.isCancelled());
        }
    }



    /**
     * Fires the {@link FishGenerateEvent} and returns the fish
     * This generates its own fish that can be overridden by augments or other plugins.
     *
     * @param wrapper The fish event wrapper
     *
     * @return The fish the player caught
     */
    private Fish generateFish(FishEventWrapper wrapper) {
        FishGenerateEvent event = new FishGenerateEvent(wrapper.getPlayer(), wrapper);
        event.callEvent(); // Call the fish generation event

        wrapper.handleEvent(event);
        if (event.isCancelled()) return null;

        event.generate();
        return event.getFish();
    }

}
