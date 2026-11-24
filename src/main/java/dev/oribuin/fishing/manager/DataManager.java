package dev.oribuin.fishing.manager;

import com.google.gson.Gson;
import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.config.impl.DatabaseSettings;
import dev.oribuin.fishing.database.connector.DatabaseConnector;
import dev.oribuin.fishing.database.connector.MySQLConnector;
import dev.oribuin.fishing.database.connector.SQLiteConnector;
import dev.oribuin.fishing.model.fisher.Fisher;
import dev.oribuin.fishing.model.totem.Totem;
import dev.oribuin.fishing.scheduler.PluginScheduler;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DataManager implements Manager {

    private static final String USERS_PREFIX = "fishingplugin_users";
    private static final String TOTEMS_PREFIX = "fishingplugin_totems";
    private static final Gson GSON = new Gson();

    private final FishingPlugin plugin;
    private final Map<UUID, Fisher> userData;
    private DatabaseConnector connector;

    public DataManager(FishingPlugin plugin) {
        this.plugin = plugin;
        this.userData = new HashMap<>();
    }

    /**
     * The task that runs when the plugin is loaded/reloaded
     *
     * @param plugin The plugin reloading
     */
    public void reload(FishingPlugin plugin) {
        this.disable(plugin);

        DatabaseSettings sqlConfig = DatabaseSettings.get();
        if (sqlConfig.isEnabled()) {
            String hostname = sqlConfig.getHostname();
            int port = sqlConfig.getPort();
            String database = sqlConfig.getDatabaseName();
            String username = sqlConfig.getUsername();
            String password = sqlConfig.getPassword();
            boolean useSSL = sqlConfig.useSSL();
            int poolSize = sqlConfig.getConnectionPoolSize();

            this.connector = new MySQLConnector(this.plugin, hostname, port, database, username, password, useSSL, poolSize);
            this.plugin.getLogger().info("Data manager connected using MySQL.");
        } else {
            this.connector = new SQLiteConnector(this.plugin);
            this.connector.cleanup();
            this.plugin.getLogger().info("Data manager connected using SQLite.");
        }

        // Create the initial table for the plugin
        this.connector.connect(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.addBatch(CREATE_TABLE_USERS);
                statement.addBatch(CREATE_TABLE_TOTEMS);
                statement.executeBatch();
            }
        });

        this.saveBatch(this.userData.values());
        this.userData.clear(); // Clear the map

        // Load all the users who are currently online
        Collection<UUID> uuids = Bukkit.getOnlinePlayers().stream().map(Player::getUniqueId).toList();
        this.loadBatch(uuids);

        // Load all the totems in the plugin 

    }

    /**
     * The task that runs when the plugin is disabled, usually takes priority over {@link Manager#reload(FishingPlugin)}
     *
     * @param plugin The plugin being disabled
     */
    public void disable(FishingPlugin plugin) {
        if (this.connector != null) {
            // Wait for all connections to finish
            long now = System.currentTimeMillis();
            long deadline = now + 5000;
            synchronized (this.connector.getLock()) {
                while (!this.connector.isFinished() && now < deadline) {
                    try {
                        this.connector.getLock().wait(deadline - now);
                        now = System.currentTimeMillis();
                    } catch (InterruptedException ex) {
                        this.plugin.getLogger().severe("Interrupted error occurred: " + ex.getMessage());
                    }
                }
            }

            this.connector.closeConnection();
        }
    }

    /**
     * Get a user's data from the cache or database if not found
     *
     * @param uuid The user's UUID
     *
     * @return The user's data
     */
    public Fisher get(UUID uuid) {
        return this.userData.get(uuid);
    }

    /**
     * Save a user's data to the database and cache
     *
     * @param fisher The user to save
     */
    public void saveUser(Fisher fisher) {
        this.userData.put(fisher.getUUID(), fisher);

        this.async(() -> this.connector.connect(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SAVE_USER)) {
                this.saveUser(fisher, statement);
            }
        }));
    }

    /**
     * Get a user's data from the cache
     *
     * @param uuid The user's UUID
     */
    public void loadUser(UUID uuid) {
        this.async(() -> this.connector.connect(x -> this.loadUser(uuid, x)));
    }

    /**
     * Save a large collection of users into the database.
     *
     * @param fishers The users to save
     */
    public void saveBatch(Collection<Fisher> fishers) {
        fishers.forEach(x -> this.userData.put(x.getUUID(), x));

        this.async(() -> this.connector.connect(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SAVE_USER)) {
                for (Fisher fisher : fishers) {
                    this.saveUser(fisher, statement);

                    // Add this statement as a batch
                    statement.addBatch();
                }

                // Save all the users after the loop
                statement.executeBatch();
            }
        }));
    }

    /**
     * Load a collection of uuids in a batch statement to avoid excessive connections
     *
     * @param uuids All the UUIDs to load
     */
    public void loadBatch(Collection<UUID> uuids) {
        this.async(() -> this.connector.connect(connection -> {
            for (UUID uuid : uuids) this.loadUser(uuid, connection);
        }));
    }

    /**
     * Implement all the required values to save a user into a PreparedStatement
     *
     * @param fisher    The user to save
     * @param statement The statement to save into
     *
     * @throws SQLException The exception which is going to be caught by the DatabaseConnector
     */
    private void saveUser(@NotNull Fisher fisher, @NotNull PreparedStatement statement) throws SQLException {
        statement.setString(1, fisher.getUUID().toString());
        statement.setString(2, fisher.getUsername());
        statement.setInt(3, fisher.getEntropy());
        statement.setInt(4, fisher.getLevel());
        statement.setDouble(5, fisher.getExperience());
        statement.setInt(6, fisher.getSkillPoints());
        statement.setString(7, GSON.toJson(new PlayerSkills(fisher.getSkills())));
        statement.executeUpdate();
    }

    /**
     * Load a user from the database using the pre-existing connection
     *
     * @param uuid       The user to load
     * @param connection The Connection to the database
     *
     * @throws SQLException The exception which is going to be caught by the DatabaseConnector
     */
    private void loadUser(@NotNull UUID uuid, @NotNull Connection connection) throws SQLException {
        Fisher fisher = new Fisher(uuid);
        String query = "SELECT * FROM " + USERS_PREFIX + " WHERE uuid = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, uuid.toString());
            ResultSet result = statement.executeQuery();
            if (result.next()) {
                fisher.setUsername(result.getString("username"));
                fisher.setEntropy(result.getInt("entropy"));
                fisher.setLevel(result.getInt("level"));
                fisher.setExperience(result.getInt("experience"));
                fisher.setSkillPoints(result.getInt("skill_points"));
                fisher.setSkills(GSON.fromJson(result.getString("skills"), PlayerSkills.class).skills());
            }
        }

        this.userData.put(uuid, fisher);
    }

    /**
     * Save a totem into the database
     *
     * @param totem The totem to save
     */
    public void saveTotem(Totem totem) {
        ArmorStand display = totem.getDisplay();
        if (display == null) return;

        this.async(() -> this.connector.connect(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SAVE_TOTEM)) {
                statement.setString(1, display.getUniqueId().toString());
                statement.setString(2, display.getWorld().getName());
                statement.executeUpdate();
            }
        }));
    }

    /**
     * Remove a totem from the database
     *
     * @param totem The totem to remove
     */
    public void removeTotem(UUID totem) {
        this.async(() -> this.connector.connect(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(REMOVE_TOTEM)) {
                statement.setString(1, totem.toString());
                statement.executeUpdate();
            }
        }));
    }

    /**
     * Load all the totems that are stored in the database
     *
     * @return The totem stored
     */
    public CompletableFuture<Map<UUID, Totem>> loadTotems() {
        return CompletableFuture.supplyAsync(() -> {
            Map<UUID, Totem> results = new HashMap<>();
            try (
                    Connection connection = this.connector.connect();
                    PreparedStatement statement = connection.prepareStatement(SELECT_TOTEMS)
            ) {
                ResultSet result = statement.executeQuery();
                while (result.next()) {
                    String world = result.getString("world");
                    String entityId = result.getString("entityId");
                    if (entityId == null || world == null) continue;

                    UUID entityUUID = UUID.fromString(entityId);
                    Entity entity = Bukkit.getEntity(entityUUID);
                    if (entity == null || entity.isDead() || !(entity instanceof ArmorStand stand)) continue;
                    if (!entity.getWorld().getName().equals(world)) continue;

                    results.put(entityUUID, new Totem(stand));
                }
            } catch (SQLException e) {
                this.plugin.getLogger().severe("An error occurred loading totems: " + e.getMessage());
            }

            return results;
        });
    }

    /**
     * Get all the current players from the cache
     *
     * @return The current players in the cache
     */
    public Map<UUID, Fisher> getAll() {
        return this.userData;
    }

    /**
     * Run a task asynchronously
     *
     * @param runnable The task to run
     */
    public void async(Runnable runnable) {
        PluginScheduler.get().runTaskAsync(runnable);
    }

    private record PlayerSkills(Map<String, Integer> skills) {
    }

    // SQL Queries
    private final String CREATE_TABLE_USERS = "CREATE TABLE IF NOT EXISTS `fishingplugin_users` (" +
                                              "`uuid` VARCHAR(36) NOT NULL PRIMARY KEY," +
                                              "`username` VARCHAR(24) NULL," +
                                              "`entropy` INT NOT NULL," +
                                              "`level` INT NOT NULL," +
                                              "`experience` DOUBLE NOT NULL," +
                                              "`skill_points` INT NOT NULL," +
                                              "`skills` TEXT NOT NULL" +
                                              ")";
    private final String SAVE_USER = "REPLACE INTO `fishingplugin_users` " +
                                     "(`uuid`, `username`, `entropy`, `level`, `experience`, `skill_points`, `skills`) " +
                                     "VALUES(?, ?, ?, ?, ?, ?, ?)";

    private final String CREATE_TABLE_TOTEMS = "CREATE TABLE IF NOT EXISTS `fishingplugin_totems`(" +
                                               "`entityId` VARCHAR(36) NOT NULL PRIMARY KEY, " +
                                               "`world` VARCHAR(100) NOT NULL" +
                                               ")";

    private final String SELECT_TOTEMS = "SELECT * FROM `fishingplugin_totems`";
    private final String SAVE_TOTEM = "REPLACE INTO `fishingplugin_totems` (`entityId`, `world`) VALUES (?, ?)";
    private final String REMOVE_TOTEM = "DELETE FROM `fishingplugin_totems` WHERE `entityId` = ?";
}
