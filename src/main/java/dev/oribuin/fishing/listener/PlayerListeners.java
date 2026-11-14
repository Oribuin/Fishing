package dev.oribuin.fishing.listener;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.manager.DataManager;
import dev.oribuin.fishing.model.fisher.Fisher;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public class PlayerListeners implements Listener {

    private final FishingPlugin plugin;

    public PlayerListeners(FishingPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Load the player's data when they join the server
     *
     * @param event The join event
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onJoin(@NotNull PlayerJoinEvent event) {
        DataManager manager = this.plugin.getDataManager();
        manager.loadUser(event.getPlayer().getUniqueId());
    }

    /**
     * Save a user's data when they leave the server.
     *
     * @param event The quit event
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(@NotNull PlayerQuitEvent event) {
        DataManager manager = this.plugin.getDataManager();
        Fisher fisher = manager.get(event.getPlayer().getUniqueId());
        if (fisher == null) return;

        manager.saveUser(fisher); // Clear the user's data.
        manager.getAll().remove(event.getPlayer().getUniqueId()); // Remove the player from the cache
    }


}
